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
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public record ShoreDistanceFunction(DensityFunction input, Width coastWidth, Width shallowsWidth, Width shelfWidth, float variationScale, Roughness edgeRoughness) implements DensityFunction {

    private static final Identifier SALT_ID = Identifier.fromNamespaceAndPath("calcium", "shore_distance");

    public static final float WATERLINE = -0.155F;
    public static final float SHORE_EDGE = -0.183F;
    public static final float COAST_EDGE = -0.1F;
    public static final float SHELF_EDGE = -0.37F;
    public static final float DEPTHS_EDGE = -0.625F;

    private static final float LOWLANDS_FLOOR = -0.06F;
    private static final float DEPTHS_FLOOR = -0.66F;
    private static final float INLAND_BLEND = 96.0F;
    private static final float RAMP_EXTENT = 2.5F;
    private static final float DEPTHS_RUN = 80.0F;
    private static final float ROUGHNESS_RAMP = 100.0F;
    private static final float ROUGHNESS_START = 50.0F;
    private static final float ISLAND_SHALLOWS = 100.0F;
    private static final float ISLAND_SHELF = 150.0F;
    private static final float ISLAND_COAST = 5.0F;
    private static final float ISLAND_DROP = 9.0F;
    private static final float POCKET_REACH = 12.0F;

    private static final Map<Key, WeakReference<Shoreline>> SHARED = new HashMap<>();

    public static final MapCodec<ShoreDistanceFunction> CODEC = RecordCodecBuilder.<ShoreDistanceFunction>mapCodec(instance -> instance.group(
        DensityFunction.CODEC.fieldOf("input").forGetter(ShoreDistanceFunction::input),
        Width.CODEC.fieldOf("coast_width").forGetter(ShoreDistanceFunction::coastWidth),
        Width.CODEC.fieldOf("shallows_width").forGetter(ShoreDistanceFunction::shallowsWidth),
        Width.CODEC.fieldOf("shelf_width").forGetter(ShoreDistanceFunction::shelfWidth),
        Codec.floatRange(16.0F, 100000.0F).fieldOf("variation_scale").forGetter(ShoreDistanceFunction::variationScale),
        Roughness.CODEC.fieldOf("edge_roughness").forGetter(ShoreDistanceFunction::edgeRoughness)
    ).apply(instance, ShoreDistanceFunction::new));

    private record Key(ShoreDistanceFunction function, long salt) {
    }

    public record Roughness(float scale, float strength) {

        public static final Codec<Roughness> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(8.0F, 100000.0F).fieldOf("scale").forGetter(Roughness::scale),
            Codec.floatRange(0.0F, 2000.0F).fieldOf("strength").forGetter(Roughness::strength)
        ).apply(instance, Roughness::new));

        private float offset(long salt, int blockX, int blockZ) {
            double x = blockX / (double) this.scale;
            double z = blockZ / (double) this.scale;
            double noise = ValueNoise.sample(salt, x, z, 4) + ValueNoise.sample(salt, x * 2.0, z * 2.0, 5) * 0.5 + ValueNoise.sample(salt, x * 4.0, z * 4.0, 6) * 0.25;
            return this.strength * (float) (noise / 1.75);
        }

    }

    public record Width(float base, float variation) {

        public static final Codec<Width> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(1.0F, 2000.0F).fieldOf("base").forGetter(Width::base),
            Codec.floatRange(0.0F, 2000.0F).fieldOf("variation").forGetter(Width::variation)
        ).apply(instance, Width::new));

        private float most() {
            return this.base + this.variation;
        }

        private float at(double noise) {
            return Math.max(1.0F, this.base + this.variation * (float) noise);
        }

    }

    @Override
    public DensitySampler compileSampler(CompileContext context) {
        long salt = context.createRandom(SALT_ID).nextLong();
        DensitySampler compiled = this.input.compileSampler(context);
        ArchipelagoFunction.Sites islands = this.input instanceof ArchipelagoFunction archipelago ? archipelago.sites(context) : null;
        return new Sampler(this, compiled, salt, share(new Key(this, salt), compiled), islands);
    }

    private static synchronized Shoreline share(Key key, DensitySampler input) {
        SHARED.values().removeIf(reference -> reference.get() == null);
        WeakReference<Shoreline> reference = SHARED.get(key);
        Shoreline shoreline = reference == null ? null : reference.get();
        if (shoreline == null) {
            ShoreDistanceFunction function = key.function;
            float oceanReach = function.shallowsWidth.most() + function.shelfWidth.most() + DEPTHS_RUN + function.edgeRoughness.strength;
            float landReach = (function.coastWidth.most() - 17.5F) * (1.0F + RAMP_EXTENT) + INLAND_BLEND;
            shoreline = new Shoreline(input, Math.max(oceanReach, landReach));
            SHARED.put(key, new WeakReference<>(shoreline));
        }
        return shoreline;
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction rewritten = rule.rewrite(this.input);
        return rewritten == this.input ? this : new ShoreDistanceFunction(rewritten, this.coastWidth, this.shallowsWidth, this.shelfWidth, this.variationScale, this.edgeRoughness);
    }

    @Override
    public Interval range() {
        Interval range = this.input.range();
        return Interval.of(Math.min(range.min(), DEPTHS_FLOOR), Math.max(range.max(), LOWLANDS_FLOOR));
    }

    @Override
    public int domainAxes() {
        return this.input.domainAxes() | AXIS_X | AXIS_Z;
    }

    @Override
    public MapCodec<? extends DensityFunction> codec() {
        return CODEC;
    }

    record Sampler(ShoreDistanceFunction function, DensitySampler input, long salt, Shoreline shoreline, ArchipelagoFunction.Sites islands) implements DensitySampler {

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer buffer, DensityVolume volume) {
            this.input.sampleVolume(context, buffer, volume);
            for (int x = 0; x < volume.sizeX(); x++) {
                for (int z = 0; z < volume.sizeZ(); z++) {
                    float value = this.shape(buffer.get(volume.indexUnchecked(x, 0, z)), volume.blockX(x), volume.blockZ(z));
                    for (int y = 0; y < volume.sizeY(); y++) {
                        buffer.set(volume.indexUnchecked(x, y, z), value);
                    }
                }
            }
        }

        float distance(int blockX, int blockZ) {
            return this.shoreline.distance(blockX, blockZ);
        }

        @Override
        public float sampleValue(SamplerContext context, int x, int y, int z) {
            return this.shape(this.input.sampleValue(context, x, y, z), x, z);
        }

        private float shape(float raw, int blockX, int blockZ) {
            float distance = this.shoreline.distance(blockX, blockZ);
            float island = this.islands == null ? 0.0F : this.islands.weight(blockX, blockZ, distance);
            double scaledX = blockX / (double) this.function.variationScale;
            double scaledZ = blockZ / (double) this.function.variationScale;

            if (raw >= WATERLINE || distance > POCKET_REACH && this.shoreline.dry(blockX, blockZ)) {
                if (island == 0.0F && distance >= (this.function.coastWidth.most() - 17.5F) * (1.0F + RAMP_EXTENT) + INLAND_BLEND) {
                    return lerp(1.0F, LOWLANDS_FLOOR, Math.max(raw, LOWLANDS_FLOOR));
                }
                float coast = Math.max(1.0F, this.function.coastWidth.at(ValueNoise.sample(this.salt, scaledX, scaledZ, 1)) - 17.5F);
                coast += (ISLAND_COAST - coast) * island;
                if (distance <= coast) {
                    return lerp(distance / coast, WATERLINE, COAST_EDGE);
                }
                float rise = coast * RAMP_EXTENT;
                if (distance <= coast + rise) {
                    return lerp((distance - coast) / rise, COAST_EDGE, LOWLANDS_FLOOR);
                }
                float blend = Math.min(1.0F, (distance - coast - rise) / (INLAND_BLEND - 56.0F * island));
                return lerp(blend * blend * (3.0F - 2.0F * blend), LOWLANDS_FLOOR, Math.max(raw, LOWLANDS_FLOOR));
            }

            if (distance >= this.function.shallowsWidth.most() + this.function.shelfWidth.most() + DEPTHS_RUN + this.function.edgeRoughness.strength) {
                return lerp(1.0F, DEPTHS_EDGE, DEPTHS_FLOOR);
            }

            if (island > 0.0F) {
                distance += (this.islands.merge(blockX, blockZ, distance) - distance) * island;
            }
            distance += this.function.edgeRoughness.offset(this.salt, blockX, blockZ) * Math.clamp((distance - ROUGHNESS_START) / ROUGHNESS_RAMP, 0.0F, 1.0F);
            distance += ISLAND_DROP * island;

            float shallows = this.function.shallowsWidth.at(ValueNoise.sample(this.salt, scaledX, scaledZ, 2));
            shallows += (ISLAND_SHALLOWS - this.function.shallowsWidth.base) * island;
            if (distance <= shallows) {
                return lerp(distance / shallows, WATERLINE, SHELF_EDGE);
            }
            float shelf = this.function.shelfWidth.at(ValueNoise.sample(this.salt, scaledX, scaledZ, 3));
            shelf += (ISLAND_SHELF - this.function.shelfWidth.base) * island;
            if (distance <= shallows + shelf) {
                return lerp((distance - shallows) / shelf, SHELF_EDGE, DEPTHS_EDGE);
            }
            return lerp(Math.min(1.0F, (distance - shallows - shelf) / DEPTHS_RUN), DEPTHS_EDGE, DEPTHS_FLOOR);
        }

        private static float lerp(float amount, float from, float to) {
            return from + (to - from) * amount;
        }

    }

    private record Field(float[] segments, boolean[] dry) {
    }

    private static final class Tile {

        private volatile Field field;

    }

    private static final class Shoreline {

        private static final int SPACING = 8;
        private static final int CELLS = 32;
        private static final int SPAN = SPACING * CELLS;
        private static final int TILE_LIMIT = 1024;
        private static final int SAMPLE_LIMIT = 4096;
        private static final int NEAR_MARGIN = 31;
        private static final int POCKET_NODES = 64;
        private static final int POCKET_SPAN = 24;

        private final ConcurrentHashMap<Long, Tile> tiles = new ConcurrentHashMap<>();
        private final ConcurrentHashMap<Long, Tile> nearTiles = new ConcurrentHashMap<>();
        private final ConcurrentHashMap<Long, float[]> samples = new ConcurrentHashMap<>();
        private final DensitySampler input;
        private final float reach;
        private final int margin;

        private Shoreline(DensitySampler input, float reach) {
            this.input = input;
            this.reach = reach;
            this.margin = (int) Math.ceil(reach / SPACING);
        }

        private float distance(int blockX, int blockZ) {
            if (this.margin > NEAR_MARGIN) {
                float nearby = this.distance(this.nearTiles, NEAR_MARGIN, NEAR_MARGIN * SPACING, blockX, blockZ);
                if (nearby < NEAR_MARGIN * SPACING) {
                    return nearby;
                }
            }
            return this.distance(this.tiles, this.margin, this.reach, blockX, blockZ);
        }

        private float distance(ConcurrentHashMap<Long, Tile> cache, int margin, float limit, int blockX, int blockZ) {
            int tileX = Math.floorDiv(blockX, SPAN);
            int tileZ = Math.floorDiv(blockZ, SPAN);
            float[] tile = this.tile(cache, margin, tileX, tileZ).segments;
            float x = blockX - tileX * SPAN;
            float z = blockZ - tileZ * SPAN;
            int cellX = (int) x / SPACING;
            int cellZ = (int) z / SPACING;
            float best = limit * limit;
            for (int corner = 0; corner < 4; corner++) {
                int offset = ((cellZ + (corner >> 1)) * (CELLS + 1) + cellX + (corner & 1)) * 4;
                if (!Float.isNaN(tile[offset])) {
                    best = Math.min(best, squaredDistance(x, z, tile, offset));
                }
            }
            return (float) Math.sqrt(best);
        }

        private boolean dry(int blockX, int blockZ) {
            int tileX = Math.floorDiv(blockX, SPAN);
            int tileZ = Math.floorDiv(blockZ, SPAN);
            boolean[] dry = (this.margin > NEAR_MARGIN ? this.tile(this.nearTiles, NEAR_MARGIN, tileX, tileZ) : this.tile(this.tiles, this.margin, tileX, tileZ)).dry;
            int node = (blockZ - tileZ * SPAN) / SPACING * (CELLS + 1) + (blockX - tileX * SPAN) / SPACING;
            return dry[node] && dry[node + 1] && dry[node + CELLS + 1] && dry[node + CELLS + 2];
        }

        private Field tile(ConcurrentHashMap<Long, Tile> cache, int margin, int tileX, int tileZ) {
            long key = key(tileX, tileZ);
            Tile tile = cache.get(key);
            if (tile == null) {
                if (cache.size() >= TILE_LIMIT) {
                    cache.clear();
                }
                tile = cache.computeIfAbsent(key, ignored -> new Tile());
            }
            Field field = tile.field;
            if (field == null) {
                synchronized (tile) {
                    field = tile.field;
                    if (field == null) {
                        field = this.build(margin, tileX, tileZ);
                        tile.field = field;
                    }
                }
            }
            return field;
        }

        private Field build(int margin, int tileX, int tileZ) {
            int size = CELLS + margin * 2 + 1;
            float[] values = this.window(tileX * CELLS - margin, tileZ * CELLS - margin, size);
            fillPockets(values, size);
            float[] segments = new float[size * 16];
            int count = 0;
            int[] nearest = new int[size * size];
            float[] best = new float[size * size];
            Arrays.fill(nearest, -1);
            Arrays.fill(best, Float.MAX_VALUE);
            float[] points = new float[8];

            for (int z = 0; z < size - 1; z++) {
                for (int x = 0; x < size - 1; x++) {
                    int node = z * size + x;
                    float a = values[node] - WATERLINE;
                    float b = values[node + 1] - WATERLINE;
                    float c = values[node + size + 1] - WATERLINE;
                    float d = values[node + size] - WATERLINE;
                    float left = (x - margin) * SPACING;
                    float top = (z - margin) * SPACING;
                    int found = 0;
                    found = cross(points, found, a, b, left, top, SPACING, 0);
                    found = cross(points, found, b, c, left + SPACING, top, 0, SPACING);
                    found = cross(points, found, d, c, left, top + SPACING, SPACING, 0);
                    found = cross(points, found, a, d, left, top, 0, SPACING);
                    for (int first = 0; first + 1 < found; first += 2) {
                        if ((count + 1) * 4 > segments.length) {
                            segments = Arrays.copyOf(segments, segments.length * 2);
                        }
                        System.arraycopy(points, first * 2, segments, count * 4, 4);
                        for (int corner = 0; corner < 4; corner++) {
                            int cornerX = x + (corner & 1);
                            int cornerZ = z + (corner >> 1);
                            offer(margin, nearest, best, cornerZ * size + cornerX, cornerX, cornerZ, segments, count);
                        }
                        count++;
                    }
                }
            }

            for (int pass = 0; pass < 2; pass++) {
                for (int z = 0; z < size; z++) {
                    for (int x = 0; x < size; x++) {
                        spread(margin, nearest, best, size, x, z, -1, segments);
                    }
                }
                for (int z = size - 1; z >= 0; z--) {
                    for (int x = size - 1; x >= 0; x--) {
                        spread(margin, nearest, best, size, x, z, 1, segments);
                    }
                }
            }

            float[] tile = new float[(CELLS + 1) * (CELLS + 1) * 4];
            boolean[] dry = new boolean[(CELLS + 1) * (CELLS + 1)];
            for (int z = 0; z <= CELLS; z++) {
                for (int x = 0; x <= CELLS; x++) {
                    int segment = nearest[(z + margin) * size + x + margin];
                    int offset = (z * (CELLS + 1) + x) * 4;
                    dry[z * (CELLS + 1) + x] = values[(z + margin) * size + x + margin] >= WATERLINE;
                    if (segment < 0) {
                        tile[offset] = Float.NaN;
                    }
                    else {
                        System.arraycopy(segments, segment * 4, tile, offset, 4);
                    }
                }
            }
    return new Field(tile, dry);
}

private static void fillPockets(float[] values, int size) {
    boolean[] seen = new boolean[values.length];
    int[] pool = new int[values.length];
    for (int start = 0; start < values.length; start++) {
        if (seen[start] || values[start] >= WATERLINE) {
            continue;
        }
        seen[start] = true;
        pool[0] = start;
        int count = 1;
        int minX = size;
        int maxX = 0;
        int minZ = size;
        int maxZ = 0;
        for (int next = 0; next < count; next++) {
            int x = pool[next] % size;
            int z = pool[next] / size;
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
            for (int otherZ = Math.max(0, z - 1); otherZ <= Math.min(size - 1, z + 1); otherZ++) {
                for (int otherX = Math.max(0, x - 1); otherX <= Math.min(size - 1, x + 1); otherX++) {
                    int other = otherZ * size + otherX;
                    if (!seen[other] && values[other] < WATERLINE) {
                        seen[other] = true;
                        pool[count++] = other;
                    }
                }
            }
        }
        if (count <= POCKET_NODES && minX > 0 && minZ > 0 && maxX < size - 1 && maxZ < size - 1 && maxX - minX <= POCKET_SPAN && maxZ - minZ <= POCKET_SPAN) {
            for (int i = 0; i < count; i++) {
                values[pool[i]] = WATERLINE;
            }
        }
    }
}

private static void spread(int margin, int[] nearest, float[] best, int size, int x, int z, int direction, float[] segments) {
            int node = z * size + x;
            int previousZ = z + direction;
            if (previousZ >= 0 && previousZ < size) {
                for (int previousX = Math.max(0, x - 1); previousX <= Math.min(size - 1, x + 1); previousX++) {
                    int segment = nearest[previousZ * size + previousX];
                    if (segment >= 0 && segment != nearest[node]) {
                        offer(margin, nearest, best, node, x, z, segments, segment);
                    }
                }
            }
            int previousX = x + direction;
            if (previousX >= 0 && previousX < size) {
                int segment = nearest[z * size + previousX];
                if (segment >= 0 && segment != nearest[node]) {
                    offer(margin, nearest, best, node, x, z, segments, segment);
                }
            }
        }

        private static void offer(int margin, int[] nearest, float[] best, int node, int x, int z, float[] segments, int segment) {
            float distance = squaredDistance((x - margin) * SPACING, (z - margin) * SPACING, segments, segment * 4);
            if (distance < best[node]) {
                best[node] = distance;
                nearest[node] = segment;
            }
        }

        private float[] window(int nodeX, int nodeZ, int size) {
            float[] values = new float[size * size];
            for (int blockZ = Math.floorDiv(nodeZ, CELLS); blockZ <= Math.floorDiv(nodeZ + size - 1, CELLS); blockZ++) {
                for (int blockX = Math.floorDiv(nodeX, CELLS); blockX <= Math.floorDiv(nodeX + size - 1, CELLS); blockX++) {
                    float[] block = this.sampleBlock(blockX, blockZ);
                    for (int z = Math.max(nodeZ, blockZ * CELLS); z < Math.min(nodeZ + size, (blockZ + 1) * CELLS); z++) {
                        for (int x = Math.max(nodeX, blockX * CELLS); x < Math.min(nodeX + size, (blockX + 1) * CELLS); x++) {
                            values[(z - nodeZ) * size + x - nodeX] = block[(z - blockZ * CELLS) * CELLS + x - blockX * CELLS];
                        }
                    }
                }
            }
            return values;
        }

        private float[] sampleBlock(int blockX, int blockZ) {
            long key = key(blockX, blockZ);
            float[] block = this.samples.get(key);
            if (block != null) {
                return block;
            }
            block = new float[CELLS * CELLS];
            DensityVolume volume = new DensityVolume(CELLS, 1, CELLS, blockX * SPAN, 0, blockZ * SPAN, SPACING, 1, SPACING);
            SamplerContext context = SamplerContext.builder().build();
            try (ScopedDensityBuffer buffer = context.acquireBuffer(volume)) {
                this.input.sampleVolume(context, buffer, volume);
                for (int z = 0; z < CELLS; z++) {
                    for (int x = 0; x < CELLS; x++) {
                        block[z * CELLS + x] = buffer.get(volume.indexUnchecked(x, 0, z));
                    }
                }
            }
            if (this.samples.size() >= SAMPLE_LIMIT) {
                this.samples.clear();
            }
            this.samples.put(key, block);
            return block;
        }

        private static int cross(float[] points, int found, float from, float to, float x, float z, float stepX, float stepZ) {
            if (from >= 0.0F == to >= 0.0F) {
                return found;
            }
            float amount = from / (from - to);
            points[found * 2] = x + stepX * amount;
            points[found * 2 + 1] = z + stepZ * amount;
            return found + 1;
        }

        private static float squaredDistance(float x, float z, float[] segments, int offset) {
            float startX = segments[offset];
            float startZ = segments[offset + 1];
            float alongX = segments[offset + 2] - startX;
            float alongZ = segments[offset + 3] - startZ;
            float length = alongX * alongX + alongZ * alongZ;
            float amount = length == 0.0F ? 0.0F : Math.clamp(((x - startX) * alongX + (z - startZ) * alongZ) / length, 0.0F, 1.0F);
            float differenceX = x - startX - alongX * amount;
            float differenceZ = z - startZ - alongZ * amount;
            return differenceX * differenceX + differenceZ * differenceZ;
        }

        private static long key(int x, int z) {
            return (long) x << 32 | z & 0xFFFFFFFFL;
        }

    }

}