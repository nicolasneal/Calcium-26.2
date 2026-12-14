package net.nicolas.calcium.worldgen.density;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public record ArchipelagoFunction(DensityFunction input, boolean mask) implements DensityFunction {

    private static final Identifier SALT_ID = Identifier.fromNamespaceAndPath("calcium", "archipelago");

    private static final Map<Key, WeakReference<Sites>> SHARED = new HashMap<>();

    public static final MapCodec<ArchipelagoFunction> CODEC = RecordCodecBuilder.<ArchipelagoFunction>mapCodec(instance -> instance.group(
        DensityFunction.CODEC.fieldOf("input").forGetter(ArchipelagoFunction::input),
        Codec.BOOL.optionalFieldOf("mask", false).forGetter(ArchipelagoFunction::mask)
    ).apply(instance, ArchipelagoFunction::new));

    private record Key(DensityFunction input, long salt) {
    }

    Sites sites(CompileContext context) {
        return share(new Key(this.input, context.createRandom(SALT_ID).nextLong()), this.input.compileSampler(context));
    }

    private static synchronized Sites share(Key key, DensitySampler input) {
        SHARED.values().removeIf(reference -> reference.get() == null);
        WeakReference<Sites> reference = SHARED.get(key);
        Sites sites = reference == null ? null : reference.get();
        if (sites == null) {
            sites = new Sites(input, key.salt);
            SHARED.put(key, new WeakReference<>(sites));
        }
        return sites;
    }

    @Override
    public DensitySampler compileSampler(CompileContext context) {
        return new Sampler(this.input.compileSampler(context), this.sites(context), this.mask);
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction rewritten = rule.rewrite(this.input);
        return rewritten == this.input ? this : new ArchipelagoFunction(rewritten, this.mask);
    }

    @Override
    public Interval range() {
        if (this.mask) {
            return Interval.of(0.0F, 1.0F);
        }
        Interval range = this.input.range();
        return Interval.of(range.min(), Math.max(range.max(), Sites.LAND));
    }

    @Override
    public int domainAxes() {
        return this.input.domainAxes() | AXIS_X | AXIS_Z;
    }

    @Override
    public MapCodec<? extends DensityFunction> codec() {
        return CODEC;
    }

    private record Sampler(DensitySampler input, Sites sites, boolean mask) implements DensitySampler {

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer buffer, DensityVolume volume) {
            if (!this.mask) {
                this.input.sampleVolume(context, buffer, volume);
            }
            for (int x = 0; x < volume.sizeX(); x++) {
                for (int z = 0; z < volume.sizeZ(); z++) {
                    int blockX = volume.blockX(x);
                    int blockZ = volume.blockZ(z);
                    Site site = this.sites.at(blockX, blockZ);
                    if (this.mask) {
                        float value = site != null && site.covers(blockX, blockZ) ? 1.0F : 0.0F;
                        for (int y = 0; y < volume.sizeY(); y++) {
                            buffer.set(volume.indexUnchecked(x, y, z), value);
                        }
                    } else if (site != null && site.covers(blockX, blockZ)) {
                        float land = this.sites.land(site, blockX, blockZ);
                        for (int y = 0; y < volume.sizeY(); y++) {
                            int index = volume.indexUnchecked(x, y, z);
                            buffer.set(index, Math.max(buffer.get(index), land));
                        }
                    }
                }
            }
        }

        @Override
        public float sampleValue(SamplerContext context, int x, int y, int z) {
            Site site = this.sites.at(x, z);
            boolean covered = site != null && site.covers(x, z);
            if (this.mask) {
                return covered ? 1.0F : 0.0F;
            }
            float value = this.input.sampleValue(context, x, y, z);
            return covered ? Math.max(value, this.sites.land(site, x, z)) : value;
        }

    }

    private record Island(float x, float z, float radius, double[] outline) {

        private boolean covers(int blockX, int blockZ) {
            float deltaX = blockX - this.x;
            float deltaZ = blockZ - this.z;
            float limit = this.radius * 1.6F + 100.0F;
            return deltaX * deltaX + deltaZ * deltaZ < limit * limit;
        }

        private double inside(double blockX, double blockZ) {
            double deltaX = blockX - this.x;
            double deltaZ = blockZ - this.z;
            double along = deltaX * this.outline[0] + deltaZ * this.outline[1];
            double across = deltaZ * this.outline[0] - deltaX * this.outline[1];
            double inside = (1.0 - Math.hypot(along / (this.radius * 0.85), across / (this.radius * 0.65))) * this.radius * 0.74;
            double blend = this.radius * 0.3;
            for (int i = 2; i < this.outline.length; i += 3) {
                double lobe = this.outline[i + 2] - Math.hypot(deltaX - this.outline[i], deltaZ - this.outline[i + 1]);
                double overlap = Math.max(blend - Math.abs(inside - lobe), 0.0) / blend;
                inside = Math.max(inside, lobe) + overlap * overlap * blend * 0.25;
            }
            return inside;
        }

    }

    private record Site(int x, int z, int reach, Island[] islands) {

        private static final Site NONE = new Site(0, 0, -1, new Island[0]);

        private boolean covers(int blockX, int blockZ) {
            for (Island island : this.islands) {
                if (island.covers(blockX, blockZ)) {
                    return true;
                }
            }
            return false;
        }

    }

    static final class Sites {

        private static final float LAND = -0.05F;
        private static final float EDGE_WIDTH = 40.0F;
        private static final int CELL = 3584;
        private static final int INFLUENCE = 700;
        private static final int CLEARANCE = 750;
        private static final int SEARCH_SPACING = 64;
        private static final int ATTEMPTS = 8;
        private static final int CHAIN_ATTEMPTS = 40;
        private static final float CHAIN_SHARE = 0.4F;
        private static final int CLUSTER_RADIUS = 400;
        private static final double MERGE_REACH = 60.0;
        private static final double MERGE_START = 8.0;
        private static final double MERGE_RAMP = 52.0;

        private final ConcurrentHashMap<Long, Site> cells = new ConcurrentHashMap<>();
        private final DensitySampler input;
        private final long salt;

        private Sites(DensitySampler input, long salt) {
            this.input = input;
            this.salt = salt;
        }

        float weight(int blockX, int blockZ, float shore) {
            Site site = this.at(blockX, blockZ);
            if (site == null) {
                return 0.0F;
            }
            double nearest = Double.MAX_VALUE;
            for (Island island : site.islands) {
                double deltaX = blockX - island.x;
                double deltaZ = blockZ - island.z;
                nearest = Math.min(nearest, Math.sqrt(deltaX * deltaX + deltaZ * deltaZ) - island.radius);
            }
            return nearest > INFLUENCE ? 0.0F : (float) Math.clamp((shore - nearest + 200.0) / 150.0, 0.0, 1.0);
        }

        float merge(int blockX, int blockZ, float shore) {
            Site site = this.at(blockX, blockZ);
            if (site == null) {
                return shore;
            }
            double sum = 0.0;
            for (Island island : site.islands) {
                sum += Math.exp(island.inside(blockX, blockZ) / MERGE_REACH);
            }
            double merged = -MERGE_REACH * Math.log(sum);
            return (float) (shore + (merged - shore) * Math.clamp((shore - MERGE_START) / MERGE_RAMP, 0.0, 1.0));
        }

        private Site at(int blockX, int blockZ) {
            int cellX = Math.floorDiv(blockX, CELL);
            int cellZ = Math.floorDiv(blockZ, CELL);
            long key = (long) cellX << 32 | cellZ & 0xFFFFFFFFL;
            Site site = this.cells.get(key);
            if (site == null) {
                site = this.find(cellX, cellZ);
                this.cells.putIfAbsent(key, site);
            }
            return Math.abs(blockX - site.x) > site.reach || Math.abs(blockZ - site.z) > site.reach ? null : site;
        }

        private double noise(int blockX, int blockZ, double scale, int stream) {
            return ValueNoise.sample(this.salt, blockX / scale, blockZ / scale, stream);
        }

        private float land(Site site, int blockX, int blockZ) {
            double x = blockX + 12.0 * this.noise(blockX, blockZ, 55.0, 1) + 4.5 * this.noise(blockX, blockZ, 22.0, 2);
            double z = blockZ + 12.0 * this.noise(blockX, blockZ, 55.0, 3) + 4.5 * this.noise(blockX, blockZ, 22.0, 4);
            float result = -Float.MAX_VALUE;
            for (Island island : site.islands) {
                double inside = island.inside(x, z);
                if (inside <= -EDGE_WIDTH) {
                    continue;
                }
                double value = inside <= 0.0 ? ShoreDistanceFunction.WATERLINE + inside / EDGE_WIDTH * 0.3 : ShoreDistanceFunction.WATERLINE + 0.004 + Math.min(1.0, inside / EDGE_WIDTH) * (LAND - ShoreDistanceFunction.WATERLINE);
                result = Math.max(result, (float) value);
            }
            return result;
        }

        private Site find(int cellX, int cellZ) {
            boolean chain = ValueNoise.unit(this.salt, cellX, cellZ, 9) < CHAIN_SHARE;
            int attempts = chain ? CHAIN_ATTEMPTS + ATTEMPTS : ATTEMPTS;
            for (int attempt = 0; attempt < attempts; attempt++) {
                Random random = new Random(this.salt, cellX * 61 + attempt, cellZ);
                List<Island> shape = chain && attempt < CHAIN_ATTEMPTS ? chain(random) : cluster(random);
                float extent = 0.0F;
                for (Island island : shape) {
                    extent = Math.max(extent, Math.max(Math.abs(island.x), Math.abs(island.z)) + island.radius);
                }
                int reach = (int) extent + INFLUENCE;
                if (shape.isEmpty() || reach * 2 >= CELL) {
                    continue;
                }
                int x = cellX * CELL + reach + (int) (ValueNoise.unit(this.salt, cellX, cellZ, 1000 + attempt) * (CELL - 2 * reach));
                int z = cellZ * CELL + reach + (int) (ValueNoise.unit(this.salt, cellX, cellZ, 2000 + attempt) * (CELL - 2 * reach));
                Island[] islands = new Island[shape.size()];
                for (int i = 0; i < islands.length; i++) {
                    Island island = shape.get(i);
                    islands[i] = new Island(island.x + x, island.z + z, island.radius, this.outline((int) (island.x + x), (int) (island.z + z), island.radius));
                }
                if (this.open(islands)) {
                    return new Site(x, z, reach, islands);
                }
            }
            return Site.NONE;
        }

        private double[] outline(int x, int z, float radius) {
            Random random = new Random(this.salt, x, z);
            double turn = random.next() * Math.PI * 2.0;
            double[] outline = new double[11];
            outline[0] = Math.cos(turn);
            outline[1] = Math.sin(turn);
            for (int i = 0; i < 3; i++) {
                double angle = turn + (i + 0.6 * random.next()) * Math.PI * 2.0 / 3.0;
                double away = radius * (0.55 + 0.3 * random.next());
                outline[2 + i * 3] = Math.cos(angle) * away;
                outline[3 + i * 3] = Math.sin(angle) * away;
                outline[4 + i * 3] = radius * (0.36 + 0.22 * random.next());
            }
            return outline;
        }

        private static double clearance(Island island) {
            return CLEARANCE + island.radius * 1.3 + 70.0;
        }

        private boolean open(Island[] islands) {
            SamplerContext context = SamplerContext.builder().build();
            for (Island island : islands) {
                if (this.input.sampleValue(context, (int) island.x, 0, (int) island.z) >= ShoreDistanceFunction.WATERLINE) {
                    return false;
                }
            }
            double minX = Double.MAX_VALUE;
            double minZ = Double.MAX_VALUE;
            double maxX = -Double.MAX_VALUE;
            double maxZ = -Double.MAX_VALUE;
            for (Island island : islands) {
                minX = Math.min(minX, island.x - clearance(island));
                minZ = Math.min(minZ, island.z - clearance(island));
                maxX = Math.max(maxX, island.x + clearance(island));
                maxZ = Math.max(maxZ, island.z + clearance(island));
            }
            DensityVolume volume = new DensityVolume((int) (maxX - minX) / SEARCH_SPACING + 2, 1, (int) (maxZ - minZ) / SEARCH_SPACING + 2, (int) minX, 0, (int) minZ, SEARCH_SPACING, 1, SEARCH_SPACING);
            try (ScopedDensityBuffer buffer = context.acquireBuffer(volume)) {
                this.input.sampleVolume(context, buffer, volume);
                for (int i = 0; i < volume.sizeX(); i++) {
                    for (int j = 0; j < volume.sizeZ(); j++) {
                        if (buffer.get(volume.indexUnchecked(i, 0, j)) < ShoreDistanceFunction.WATERLINE) {
                            continue;
                        }
                        for (Island island : islands) {
                            double deltaX = volume.blockX(i) - island.x;
                            double deltaZ = volume.blockZ(j) - island.z;
                            double needed = clearance(island);
                            if (deltaX * deltaX + deltaZ * deltaZ < needed * needed) {
                                return false;
                            }
                        }
                    }
                }
            }
            return true;
        }

        private static List<Island> cluster(Random random) {
            List<Island> islands = new ArrayList<>();
            double heading = random.next() * Math.PI * 2.0;
            double bend = (random.next() - 0.5) * 1.6;
            int majors = 3 + (int) (random.next() * 4.0);
            for (int i = 0; i < majors; i++) {
                float radius = (float) (45.0 + 55.0 * random.next());
                for (int attempt = 0; attempt < 8; attempt++) {
                    double along = (i + 0.2 + 0.6 * random.next()) / majors * 2.0 - 1.0;
                    double side = (random.next() - 0.5) * 220.0;
                    double angle = heading + bend * along;
                    double x = Math.cos(angle) * along * 330.0 - Math.sin(angle) * side;
                    double z = Math.sin(angle) * along * 330.0 + Math.cos(angle) * side;
                    boolean clear = Math.hypot(x, z) + radius <= CLUSTER_RADIUS;
                    for (Island other : islands) {
                        clear &= Math.hypot(x - other.x, z - other.z) > (radius + other.radius) * 1.2 + 22.0;
                    }
                    if (clear) {
                        islands.add(new Island((float) x, (float) z, radius, null));
                        break;
                    }
                }
            }
            return islands;
        }

        private static List<Island> chain(Random random) {
            double heading = random.next() * Math.PI * 2.0;
            double curve = (random.next() < 0.5 ? -1.0 : 1.0) * (1.6 + 0.8 * random.next());
            int majors = 3 + (int) (random.next() * 2.0);
            float[] radii = new float[majors];
            double[] places = new double[majors];
            double length = 0.0;
            for (int i = 0; i < radii.length; i++) {
                if (i == 0) {
                    radii[i] = (float) (115.0 + 30.0 * random.next());
                } else {
                    radii[i] = (float) Math.max(45.0, radii[i - 1] * (0.64 + 0.2 * random.next()));
                }
                if (i > 0) {
                    double gap = 150.0 + 70.0 * random.next();
                    length += radii[i - 1] + radii[i] + gap;
                }
                places[i] = length;
            }
            double middle = Math.sin(curve / 2.0) / (curve / 2.0);
            List<Island> islands = new ArrayList<>();
            for (int i = 0; i < radii.length; i++) {
                double angle = curve * (places[i] / length - 0.5);
                double out = (random.next() - 0.5) * 60.0;
                double along = Math.sin(angle) * length / curve - Math.sin(angle) * out;
                double side = (middle - Math.cos(angle)) * length / curve + Math.cos(angle) * out;
                double x = Math.cos(heading) * along - Math.sin(heading) * side;
                double z = Math.sin(heading) * along + Math.cos(heading) * side;
                islands.add(new Island((float) x, (float) z, radii[i], null));
            }
            return islands;
        }

    }

    private static final class Random {

        private final long salt;
        private final int x;
        private final int z;
        private int roll = 100;

        private Random(long salt, int x, int z) {
            this.salt = salt;
            this.x = x;
            this.z = z;
        }

        private double next() {
            return ValueNoise.unit(this.salt, this.x, this.z, this.roll++);
        }

    }

}