package net.nicolas.calcium.worldgen.density;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.LongHeapPriorityQueue;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.op.CacheFunction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntPredicate;

public record RiverNetworkFunction(DensityFunction input, DensityFunction continents, DensityFunction height, DensityFunction rainfall, DensityFunction temperature, Shape shape) implements DensityFunction {

    public static final float WATER = -1000.0F;
    public static final float CARVED_AIR = -3000.0F;
    public static final float RIVERBED = 1000.0F;

    private static final Identifier SALT_ID = Identifier.fromNamespaceAndPath("calcium", "river");
    private static final int SEA = 63;

    public static final MapCodec<RiverNetworkFunction> CODEC = RecordCodecBuilder.<RiverNetworkFunction>mapCodec(instance -> instance.group(
        DensityFunction.CODEC.fieldOf("input").forGetter(RiverNetworkFunction::input),
        DensityFunction.CODEC.fieldOf("continents").forGetter(RiverNetworkFunction::continents),
        DensityFunction.CODEC.fieldOf("height").forGetter(RiverNetworkFunction::height),
        DensityFunction.CODEC.fieldOf("rainfall").forGetter(RiverNetworkFunction::rainfall),
        DensityFunction.CODEC.fieldOf("temperature").forGetter(RiverNetworkFunction::temperature),
        Shape.CODEC.fieldOf("shape").forGetter(RiverNetworkFunction::shape)
    ).apply(instance, RiverNetworkFunction::new));

    public record Shape(float minWidth, float maxWidth, float sourceFlow, float greatFlow, float meander, float lakeChance, float maxGround) {

        public static final Codec<Shape> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(2.0F, 64.0F).fieldOf("min_width").forGetter(Shape::minWidth),
            Codec.floatRange(2.0F, 64.0F).fieldOf("max_width").forGetter(Shape::maxWidth),
            Codec.floatRange(1.0F, 100000.0F).fieldOf("source_flow").forGetter(Shape::sourceFlow),
            Codec.floatRange(1.0F, 100000.0F).fieldOf("great_flow").forGetter(Shape::greatFlow),
            Codec.floatRange(0.0F, 64.0F).fieldOf("meander").forGetter(Shape::meander),
            Codec.floatRange(0.0F, 1.0F).fieldOf("lake_chance").forGetter(Shape::lakeChance),
            Codec.floatRange(63.0F, 320.0F).fieldOf("max_ground").forGetter(Shape::maxGround)
        ).apply(instance, Shape::new));

    }

    @Override public DensitySampler compileSampler(CompileContext context) {
        long salt = context.createRandom(SALT_ID).nextLong();
        DfRewriteRule coarse = uncached(false);
        DensityFunction shore = uncached(true).rewrite(this.continents);
        ShoreDistanceFunction.Sampler coast = shore instanceof ShoreDistanceFunction function && function.compileSampler(context) instanceof ShoreDistanceFunction.Sampler sampler ? sampler : null;
        DensitySampler terrain = this.input.compileSampler(context);
        Network network = new Network(salt, this.shape, coast, coarse.rewrite(this.continents).compileSampler(context), coarse.rewrite(this.height).compileSampler(context), uncached(true).rewrite(this.height).compileSampler(context), coarse.rewrite(this.rainfall).compileSampler(context), coarse.rewrite(this.temperature).compileSampler(context), terrain);
        return new Sampler(terrain, network);
    }

    private static DfRewriteRule uncached(boolean keepShore) {
        return new DfRewriteRule() {

            @Override public DensityFunction rewrite(DensityFunction function) {
                DensityFunction inlined = DfRewriteRule.INLINE_REFERENCE.rewrite(function);
                if (!keepShore && inlined instanceof ShoreDistanceFunction shore) {
                    return this.rewrite(shore.input());
                }
                if (inlined instanceof CacheFunction cache) {
                    return this.rewrite(cache.input());
                }
                return inlined.rewriteChildren(this);
            }

        };
    }

    @Override public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction rewritten = rule.rewrite(this.input);
        return rewritten == this.input ? this : new RiverNetworkFunction(rewritten, this.continents, this.height, this.rainfall, this.temperature, this.shape);
    }

    @Override public Interval range() {
        Interval range = this.input.range();
        return Interval.of(Math.min(range.min(), CARVED_AIR), Math.max(range.max(), RIVERBED));
    }

    @Override public int domainAxes() {
        return this.input.domainAxes() | AXIS_X | AXIS_Y | AXIS_Z;
    }

    @Override public MapCodec<? extends DensityFunction> codec() {
        return CODEC;
    }

    private record Sampler(DensitySampler input, Network network) implements DensitySampler {

        @Override public void sampleVolume(SamplerContext context, DensityBuffer buffer, DensityVolume volume) {
            this.input.sampleVolume(context, buffer, volume);
            int sizeX = volume.sizeX();
            int sizeY = volume.sizeY();
            int sizeZ = volume.sizeZ();
            if (!this.network.shapes(volume.blockX(0), volume.blockZ(0), volume.blockX(sizeX - 1), volume.blockZ(sizeZ - 1))) {
                return;
            }

            int bottom = volume.blockY(0);
            int step = sizeY > 1 ? volume.blockY(1) - bottom : 1;
            Lattice lattice = new Lattice(this.network, context);
            Column column = new Column();
            for (int x = 0; x < sizeX; x++) {
                for (int z = 0; z < sizeZ; z++) {
                    if (!this.network.column(column, lattice, volume.blockX(x), volume.blockZ(z))) {
                        continue;
                    }
                    int blockX = volume.blockX(x);
                    int blockZ = volume.blockZ(z);
                    keepPool(column, y -> this.input.sampleValue(context, blockX, y, blockZ) > 0.0F);
                    for (int y = Math.max(0, Math.floorDiv(column.lowest() - bottom, step)); y < sizeY; y++) {
                        int index = volume.indexUnchecked(x, y, z);
                        float density = buffer.get(index);
                        float shaped = column.apply(density, volume.blockY(y));
                        if (shaped != density) {
                            buffer.set(index, shaped);
                        }
                    }
                    if (column.top > column.base) {
                        fill(buffer, volume, x, z, column, bottom, step);
                    }
                }
            }
        }

        private static void keepPool(Column column, IntPredicate solid) {
            if (column.floor == Integer.MIN_VALUE || solid.test(SEA) || solid.test(SEA - 1)) {
                return;
            }
            for (int y = SEA - 2; y >= SEA - Column.BANK_DEPTH; y--) {
                if (solid.test(y)) {
                    column.floor = Math.min(column.floor, y + 1);
                    return;
                }
            }
        }

        private static void fill(DensityBuffer buffer, DensityVolume volume, int x, int z, Column column, int bottom, int step) {
            int upper = Math.min(volume.sizeY() - 1, Math.floorDiv(column.top - 1 - bottom, step));
            int lower = Math.max(0, Math.floorDiv(column.base - 1 - bottom, step));
            int support = upper;
            while (support >= lower && buffer.get(volume.indexUnchecked(x, support, z)) <= 0.0F) {
                support--;
            }
            if (support < lower) {
                return;
            }
            int reached = support + Math.round((upper - support) * column.hold);
            for (int y = support + 1; y <= reached; y++) {
                buffer.set(volume.indexUnchecked(x, y, z), Column.FILL);
            }
        }

        @Override public float sampleValue(SamplerContext context, int x, int y, int z) {
            float density = this.input.sampleValue(context, x, y, z);
            if (!this.network.shapes(x, z, x, z)) {
                return density;
            }
            Column column = new Column();
            if (!this.network.column(column, new Lattice(this.network, context), x, z)) {
                return density;
            }
            keepPool(column, level -> this.input.sampleValue(context, x, level, z) > 0.0F);
            float shaped = column.apply(density, y);
            if (shaped <= 0.0F && y >= column.base && y < column.top) {
                for (int below = y - 1; below >= column.base - 1; below--) {
                    if (this.input.sampleValue(context, x, below, z) > 0.0F) {
                        return y - below <= Math.round((column.top - 1 - below) * column.hold) ? Column.FILL : shaped;
                    }
                }
            }
            return shaped;
        }

    }

    private static final class Column {

        private static final int BED_DEPTH = 4;
        private static final int BANK_DEPTH = 8;
        private static final float FILL = 1.0F;

        private boolean wet;
        private boolean land;
        private int bed;
        private int floor;
        private int ceiling;
        private int base;
        private int top;
        private float hold;

        private int lowest() {
            if (this.wet) {
                return this.bed - BED_DEPTH;
            }
            return Math.min(this.base, this.floor == Integer.MIN_VALUE ? this.ceiling : this.floor - BANK_DEPTH);
        }

        private float apply(float density, int y) {
            if (this.wet) {
                if (y >= SEA) {
                    return density > 0.0F ? CARVED_AIR : density;
                }
                if (y >= this.bed) {
                    return WATER;
                }
                return this.land && y >= this.bed - BED_DEPTH ? RIVERBED : density;
            }
            if (y < this.floor) {
                return y >= this.floor - BANK_DEPTH ? RIVERBED : density;
            }
            return y >= this.ceiling && density > 0.0F ? CARVED_AIR : density;
        }

    }

    private static final class Lattice {

        private static final int SPACING = 4;
        private static final int POINTS = 16 / SPACING + 1;
        private static final int RIVER_OUTLINE = 0;
        private static final int LAKE_OUTLINE = 1;
        private static final int BED = 2;
        private static final int SPAN = 3;
        private static final int ROUGHNESS = 4;
        private static final int HEIGHT = 5;
        private static final int CONTINENTS = 6;
        private static final int SHORE = 7;
        private static final int HILL = 8;
        private static final int INLAND = 9;
        private static final int COAST = 10;
        private static final int SLOPE = 11;
        private static final int FOOT = 12;
        private static final int CHANNELS = 13;

        private final Network network;
        private final SamplerContext context;
        private final float[] values = new float[POINTS * POINTS * CHANNELS];
        private int originX = Integer.MIN_VALUE;
        private int originZ;
        private int shaped;
        private int grounded;
        private int corner;
        private float alongX;
        private float alongZ;

        private Lattice(Network network, SamplerContext context) {
            this.network = network;
            this.context = context;
        }

        private void move(int blockX, int blockZ) {
            int chunkX = blockX & ~15;
            int chunkZ = blockZ & ~15;
            if (chunkX != this.originX || chunkZ != this.originZ) {
                this.originX = chunkX;
                this.originZ = chunkZ;
                this.shaped = 0;
                this.grounded = 0;
            }
            int localX = blockX - chunkX;
            int localZ = blockZ - chunkZ;
            this.corner = localZ / SPACING * POINTS + localX / SPACING;
            this.alongX = (localX % SPACING) / (float) SPACING;
            this.alongZ = (localZ % SPACING) / (float) SPACING;
        }

        private void loadShape() {
            this.shaped = this.fill(this.shaped, RIVER_OUTLINE);
        }

        private void loadTerrain() {
            this.grounded = this.fill(this.grounded, HEIGHT);
        }

        private int fill(int filled, int group) {
            for (int i = 0; i < 4; i++) {
                int point = this.corner + (i & 1) + (i >> 1) * POINTS;
                if ((filled & 1 << point) != 0) {
                    continue;
                }
                filled |= 1 << point;
                int blockX = this.originX + point % POINTS * SPACING;
                int blockZ = this.originZ + point / POINTS * SPACING;
                int base = point * CHANNELS;
                if (group == HEIGHT) {
                    this.network.terrain(this.values, base, this.context, blockX, blockZ);
                } else {
                    this.network.shape(this.values, base, blockX, blockZ);
                }
            }
            return filled;
        }

        private float get(int channel) {
            int base = this.corner * CHANNELS + channel;
            float[] values = this.values;
            float near = values[base] + (values[base + CHANNELS] - values[base]) * this.alongX;
            float far = values[base + POINTS * CHANNELS] + (values[base + (POINTS + 1) * CHANNELS] - values[base + POINTS * CHANNELS]) * this.alongX;
            return near + (far - near) * this.alongZ;
        }

    }

    private record Piece(float x, float z, float alongX, float alongZ, float inverseLength, float half, float growth, float depth, float fade, boolean lake, boolean mouth, float limit, float soft, float softening, boolean head) {

        private static Piece river(float startX, float startZ, float endX, float endZ, float startWidth, float endWidth, float startDepth, float endDepth, boolean mouth, float startSoft, float endSoft) {
            float alongX = endX - startX;
            float alongZ = endZ - startZ;
            float reach = Math.max(startWidth, endWidth) / 2.0F * Network.WIDEST + Network.VALLEY + (mouth ? Network.FLARE_MOST / 2.0F : 0.0F);
            return new Piece(startX, startZ, alongX, alongZ, 1.0F / Math.max(1.0E-4F, alongX * alongX + alongZ * alongZ), startWidth / 2.0F, (endWidth - startWidth) / 2.0F, startDepth, endDepth - startDepth, false, mouth, reach * reach, startSoft, endSoft - startSoft, false);
        }

        private static Piece lake(float x, float z, float diameter) {
            float reach = diameter / 2.0F * Network.WIDEST + Network.VALLEY;
            return new Piece(x, z, 0.0F, 0.0F, 0.0F, diameter / 2.0F, 0.0F, 1.0F, 0.0F, true, false, reach * reach, 0.0F, 0.0F, false);
        }

        private static Piece head(float startX, float startZ, float endX, float endZ) {
            float alongX = endX - startX;
            float alongZ = endZ - startZ;
            return new Piece(startX, startZ, alongX, alongZ, 1.0F / Math.max(1.0E-4F, alongX * alongX + alongZ * alongZ), 0.0F, 0.0F, 0.0F, 0.0F, false, false, Network.VALLEY * Network.VALLEY, 0.0F, 0.0F, true);
        }

    }

    private record Plan(Piece[][] buckets, boolean[] near, float[] far) {

        private float distance(float localX, float localZ) {
            if (this.far == null) {
                return Network.FAR;
            }
            float gridX = localX / Network.GRID;
            float gridZ = localZ / Network.GRID;
            int x = Math.clamp((int) gridX, 0, Network.FAR_POINTS - 2);
            int z = Math.clamp((int) gridZ, 0, Network.FAR_POINTS - 2);
            int index = z * Network.FAR_POINTS + x;
            float top = this.far[index] + (this.far[index + 1] - this.far[index]) * (gridX - x);
            float bottom = this.far[index + Network.FAR_POINTS] + (this.far[index + Network.FAR_POINTS + 1] - this.far[index + Network.FAR_POINTS]) * (gridX - x);
            return top + (bottom - top) * (gridZ - z);
        }

    }

    private static final class Tile {

        private volatile Plan plan;

    }

    private static final class Network {

        private static final int CELL = 64;
        private static final int BLOCK = 16;
        private static final int SPAN = CELL * BLOCK;
        private static final int BUCKET = 32;
        private static final int BUCKETS = SPAN / BUCKET;
        private static final int PAD = 4;
        private static final int REACH = 68;
        private static final int PIECES = 10;
        private static final int BEND_STEPS = 8;
        private static final float STEP = 0.4F;
        private static final float HEADWARD = 0.15F;
        private static final float SHOULDER = 5.0F;
        private static final float TIP_WIDTH = 0.5F;
        private static final float HEAD_LENGTH = 64.0F;
        private static final float HEAD_SPAN = 40.0F;
        private static final float SOFT_FROM = 20.0F;
        private static final float SOFT_RUN = 24.0F;
        private static final float CALM = 32.0F;
        private static final float COAST_FOOT = 16.0F;
        private static final float COAST_CLEAR = 48.0F;
        private static final float COAST_SPAN = 64.0F;
        private static final float INLAND_REACH = 64.0F;
        private static final float SHARPEST = 0.6428F;
        private static final int BEND_PASSES = 4;
        private static final int TAPER = 4;
        private static final float SHORTEST_RIVER = 400.0F;
        private static final float SHORTEST_TRIBUTARY = 200.0F;
        private static final float FLARE_LEAST = 10.0F;
        private static final float FLARE_MOST = 32.0F;
        private static final float FLARE_RUN = 4.0F;
        private static final float FLARE_SHORTEST = 64.0F;
        private static final float FLARE_LONGEST = 160.0F;
        private static final int MOUTH_CELLS = 4;
        private static final float MOUTH_RUN = 160.0F;
        private static final float MOUTH_DEPTH = 3.0F;
        private static final float WIDE_FROM = 6.0F;
        private static final float WIDE_RATE = 0.25F;
        private static final float WIDE_DEPTH = 3.0F;
        private static final float ESTUARY = 88.0F;
        private static final int SQUARE_PROBE = 48;
        private static final float ESTUARY_OPEN = 20.0F;
        private static final float ESTUARY_CLOSE = 12.0F;
        private static final float WIDEST = 1.8F;
        private static final float STEADY_FROM = 2.0F;
        private static final float STEADY_TO = 5.0F;
        private static final float STEADYING = 0.8F;
        private static final float VALLEY = 48.0F;
        private static final float BANK = 10.0F;
        private static final float FLUSH = 1.0F;
        private static final float RELEASE = 0.6F;
        private static final float BLEND = 16.0F;
        private static final float REJOIN = 24.0F;
        private static final float REJOIN_RATE = 4.0F;
        private static final float LEAST_SPAN = 24.0F;
        private static final float MOST_SPAN = 112.0F;
        private static final int HILL_SPACING = 32;
        private static final float HILL_FULL = 48.0F;
        private static final float HILL_REACH = 96.0F;
        private static final float MOST_HILL = 40.0F;
        private static final float GENTLE_HILL = 24.0F;
        private static final float STEEP_RUN = 8.0F;
        private static final float FOOT_FLOOR = 10.0F;
        private static final float FOOT_SLOPE = 0.4F;
        private static final int FILL_DEPTH = 12;
        private static final int PEAK_STEP = 4;
        private static final int HILL_LIMIT = 65536;
        private static final float STEEPEN = 130.0F;
        private static final float FAR = 144.0F;
        private static final int GRID = 8;
        private static final int FAR_POINTS = SPAN / GRID + 1;
        private static final Piece[] NONE = new Piece[0];
        private static final int TILE_LIMIT = 256;

        private final ConcurrentHashMap<Long, Tile> tiles = new ConcurrentHashMap<>();
        private final ConcurrentHashMap<Long, Float> hills = new ConcurrentHashMap<>();
        private final long salt;
        private final Shape shape;
        private final ShoreDistanceFunction.Sampler coast;
        private final DensitySampler continents;
        private final DensitySampler height;
        private final DensitySampler ground;
        private final Terrain terrain;
        private final DensitySampler solid;

        private Network(long salt, Shape shape, ShoreDistanceFunction.Sampler coast, DensitySampler continents, DensitySampler height, DensitySampler ground, DensitySampler rainfall, DensitySampler temperature, DensitySampler solid) {
            this.salt = salt;
            this.shape = shape;
            this.coast = coast;
            this.continents = continents;
            this.height = height;
            this.ground = ground;
            this.terrain = new Terrain(this, rainfall, temperature);
            this.solid = solid;
        }

        private double noise(double blockX, double blockZ, double scale, int stream) {
            return ValueNoise.sample(this.salt, blockX / scale, blockZ / scale, stream);
        }

        private double shiftX(double x, double z) {
            return this.shape.meander * this.noise(x, z, 150.0, 1) + 9.2 * this.noise(x, z, 55.0, 2) + 4.6 * this.noise(x, z, 19.0, 3);
        }

        private double shiftZ(double x, double z) {
            return this.shape.meander * this.noise(x, z, 150.0, 4) + 9.2 * this.noise(x, z, 55.0, 5) + 4.6 * this.noise(x, z, 19.0, 6);
        }

        private float surface(SamplerContext context, DensitySampler sampler, int x, int z) {
            return 128.0F * (1.0F + sampler.sampleValue(context, x, 0, z));
        }

        private void shape(float[] values, int base, int blockX, int blockZ) {
            values[base + Lattice.RIVER_OUTLINE] = (float) (1.0 + 0.25 * this.noise(blockX, blockZ, 31.0, 7) + 0.18 * this.noise(blockX, blockZ, 11.0, 8));
            values[base + Lattice.LAKE_OUTLINE] = (float) (1.0 + 0.45 * this.noise(blockX, blockZ, 27.0, 9) + 0.28 * this.noise(blockX, blockZ, 11.0, 10));
            values[base + Lattice.BED] = (float) (0.6 * this.noise(blockX, blockZ, 9.0, 11));
            values[base + Lattice.SPAN] = (float) (1.0 + 0.25 * this.noise(blockX, blockZ, 90.0, 12));
            values[base + Lattice.ROUGHNESS] = (float) (1.6 * this.noise(blockX, blockZ, 23.0, 13) + 0.8 * this.noise(blockX, blockZ, 9.0, 14));
        }

        private void terrain(float[] values, int base, SamplerContext context, int blockX, int blockZ) {
            values[base + Lattice.HEIGHT] = this.surface(context, this.ground, blockX, blockZ);
            values[base + Lattice.CONTINENTS] = this.continents.sampleValue(context, blockX, 0, blockZ);
            if (this.coast != null && values[base + Lattice.CONTINENTS] >= ShoreDistanceFunction.WATERLINE && this.coast.speck(blockX, blockZ)) {
                values[base + Lattice.CONTINENTS] = Math.nextDown(ShoreDistanceFunction.WATERLINE);
            }
            values[base + Lattice.SHORE] = this.coast == null || values[base + Lattice.CONTINENTS] < ShoreDistanceFunction.WATERLINE ? 0.0F : this.coast.distance(blockX, blockZ);
            boolean land = values[base + Lattice.CONTINENTS] >= ShoreDistanceFunction.WATERLINE;
            float away = this.coast == null ? FAR : land ? values[base + Lattice.SHORE] : this.coast.distance(blockX, blockZ);
            values[base + Lattice.COAST] = land ? away : -away;
            if (land || away < COAST_FOOT + BLEND) {
                this.hill(values, base, blockX, blockZ);
            } else {
                values[base + Lattice.HILL] = 0.0F;
                values[base + Lattice.SLOPE] = 0.0F;
                values[base + Lattice.INLAND] = 0.0F;
                values[base + Lattice.FOOT] = 0.0F;
            }
        }

        private float peak(int blockX, int blockZ) {
            SamplerContext context = SamplerContext.builder().build();
            float above = 0.0F;
            int highest = SEA + (int) MOST_HILL + PEAK_STEP;
            for (int y = highest; y >= SEA; y -= PEAK_STEP) {
                float density = this.solid.sampleValue(context, blockX, y, blockZ);
                if (density > 0.0F) {
                    return y == highest ? y - SEA : y + PEAK_STEP * density / (density - above) - SEA;
                }
                above = density;
            }
            return 0.0F;
        }

        private void hill(float[] values, int base, int blockX, int blockZ) {
            float highest = 0.0F;
            float gentlest = 0.0F;
            float foot = 0.0F;
            float total = 0.0F;
            float weights = 0.0F;
            int reach = (int) HILL_REACH;
            for (int z = Math.floorDiv(blockZ - reach, HILL_SPACING); z <= Math.floorDiv(blockZ + reach, HILL_SPACING) + 1; z++) {
                for (int x = Math.floorDiv(blockX - reach, HILL_SPACING); x <= Math.floorDiv(blockX + reach, HILL_SPACING) + 1; x++) {
                    float fromX = x * HILL_SPACING - blockX;
                    float fromZ = z * HILL_SPACING - blockZ;
                    float squared = fromX * fromX + fromZ * fromZ;
                    if (squared >= HILL_REACH * HILL_REACH) {
                        continue;
                    }
                    long key = key(x, z);
                    Float height = this.hills.get(key);
                    if (height == null) {
                        height = this.peak(x * HILL_SPACING, z * HILL_SPACING);
                        if (this.hills.size() >= HILL_LIMIT) {
                            this.hills.clear();
                        }
                        this.hills.put(key, height);
                    }
                    float near = 1.0F - squared / (INLAND_REACH * INLAND_REACH);
                    if (near > 0.0F && height > 0.0F) {
                        total += height * near * near;
                        weights += near * near;
                    }
                    foot = Math.max(foot, height - FOOT_FLOOR - FOOT_SLOPE * (float) Math.sqrt(squared));
                    float kept = 1.0F - smooth(((float) Math.sqrt(squared) - HILL_FULL) / (HILL_REACH - HILL_FULL));
                    highest = Math.max(highest, height * kept);
                    gentlest = Math.max(gentlest, height * (1.0F - smooth((height - GENTLE_HILL) / STEEP_RUN)) * kept);
                }
            }
            values[base + Lattice.HILL] = highest;
            values[base + Lattice.SLOPE] = gentlest;
            values[base + Lattice.INLAND] = total / Math.max(1.0F, weights);
            values[base + Lattice.FOOT] = foot;
        }

        private boolean near(int minX, int minZ, int maxX, int maxZ) {
            for (int z = Math.floorDiv(minZ, BUCKET); z <= Math.floorDiv(maxZ, BUCKET); z++) {
                for (int x = Math.floorDiv(minX, BUCKET); x <= Math.floorDiv(maxX, BUCKET); x++) {
                    if (this.tile(Math.floorDiv(x, BUCKETS), Math.floorDiv(z, BUCKETS)).near[Math.floorMod(z, BUCKETS) * BUCKETS + Math.floorMod(x, BUCKETS)]) {
                        return true;
                    }
                }
            }
            return false;
        }

        private boolean column(Column column, Lattice lattice, int blockX, int blockZ) {
            boolean river = this.near(blockX, blockZ, blockX, blockZ);
            if (!river && !this.coastal(blockX, blockZ, blockX, blockZ)) {
                return false;
            }
            lattice.move(blockX, blockZ);
            int tileX = Math.floorDiv(blockX, SPAN);
            int tileZ = Math.floorDiv(blockZ, SPAN);
            float localX = blockX - tileX * SPAN;
            float localZ = blockZ - tileZ * SPAN;
            Plan plan = this.tile(tileX, tileZ);
            Piece[] pieces = river ? plan.buckets[Math.min(BUCKETS - 1, (int) localZ / BUCKET) * BUCKETS + Math.min(BUCKETS - 1, (int) localX / BUCKET)] : null;
            if (pieces == null) {
                pieces = NONE;
            }

            float nearest = VALLEY;
            float bowl = 0.0F;
            boolean shaped = false;
            float soft = 0.0F;
            float headShare = 1.0F;
            float riverOutline = 1.0F;
            float lakeOutline = 1.0F;
            for (Piece piece : pieces) {
                float fromX = localX - piece.x;
                float fromZ = localZ - piece.z;
                float position = (fromX * piece.alongX + fromZ * piece.alongZ) * piece.inverseLength;
                float amount = Math.clamp(position, 0.0F, 1.0F);
                fromX -= piece.alongX * amount;
                fromZ -= piece.alongZ * amount;
                float squared = fromX * fromX + fromZ * fromZ;
                if (squared >= piece.limit) {
                    continue;
                }
                if (piece.head) {
                    if (position >= 0.0F) {
                        headShare = Math.min(headShare, smooth(((float) Math.sqrt(squared) - FLUSH) / HEAD_SPAN) + smooth(amount));
                    }
                    continue;
                }
                if (!shaped) {
                    lattice.loadShape();
                    riverOutline = lattice.get(Lattice.RIVER_OUTLINE);
                    lakeOutline = lattice.get(Lattice.LAKE_OUTLINE);
                    shaped = true;
                }
                float base = piece.half + piece.growth * amount;
                float steadiness = STEADYING * Math.clamp((base - STEADY_FROM) / (STEADY_TO - STEADY_FROM), 0.0F, 1.0F);
                float half = base * (piece.lake ? lakeOutline : riverOutline + (1.0F - riverOutline) * steadiness);
                float inland = Float.MAX_VALUE;
                if (piece.mouth) {
                    lattice.loadTerrain();
                    inland = lattice.get(Lattice.SHORE);
                    half += flare(base, inland);
                }
                float reach = half + Math.max(nearest, 0.0F);
                if (squared >= reach * reach) {
                    continue;
                }
                float edge = (float) Math.sqrt(squared) - half;
                if (edge < nearest) {
                    nearest = edge;
                    soft = piece.soft + piece.softening * amount;
                }
                if (squared < half * half) {
                    float deep = piece.lake
                        ? 0.6F + Math.min(half, 16.0F) / 6.0F + Math.clamp((half - 24.0F) * 0.15F, 0.0F, 4.0F)
                        : 0.6F + Math.min(base, 16.0F) / 6.0F + Math.clamp((base - WIDE_FROM) * WIDE_RATE, 0.0F, WIDE_DEPTH) + MOUTH_DEPTH * smooth(1.0F - inland / MOUTH_RUN);
                    bowl = Math.max(bowl, deep * (1.0F - squared / (half * half)) * (piece.depth + piece.fade * amount));
                }
            }
            float reach = nearest;
            if (nearest > VALLEY - BLEND) {
                float coarse = river ? plan.distance(localX, localZ) : FAR;
                reach = coarse + (nearest - coarse) * Math.clamp((VALLEY - nearest) / BLEND, 0.0F, 1.0F);
            }
            lattice.loadTerrain();
            column.land = lattice.get(Lattice.CONTINENTS) >= ShoreDistanceFunction.WATERLINE;
            float coastward = this.coast == null ? FAR : lattice.get(Lattice.COAST);
            float past = coastward + COAST_FOOT;
            boolean beach = coastward > -COAST_CLEAR && coastward < FAR;
            boolean sea = coastward > -80.0F && coastward < FAR;
            float offshore = Math.max(0.0F, -past);
            float sunk = Math.max(0.0F, 1.0F - past);
            float depth = 22.0F * (1.0F - (float) Math.exp(-sunk * sunk / (22.0F * (sunk + 14.0F))));
            int shelf = SEA - Math.round(depth);
            column.hold = 1.0F - smooth((offshore - 24.0F) / 40.0F);
            if (reach >= FAR && !beach) {
                if (!sea || column.land) {
                    return false;
                }
                column.wet = false;
                column.floor = Integer.MIN_VALUE;
                column.ceiling = Integer.MAX_VALUE;
                column.top = shelf;
                column.base = SEA - 56;
                return true;
            }
            if (!shaped) {
                lattice.loadShape();
            }

            column.wet = nearest < 0.0F;
            column.floor = Integer.MIN_VALUE;
            column.ceiling = Integer.MAX_VALUE;
            column.base = Integer.MAX_VALUE;
            column.top = Integer.MIN_VALUE;
            if (column.wet) {
                column.bed = SEA - Math.max(1, Math.round(0.8F + bowl + lattice.get(Lattice.BED)));
                if (sea && !column.land) {
                    column.top = Math.min(shelf, column.bed);
                    column.base = SEA - 56;
                }
                return true;
            }
            float variation = lattice.get(Lattice.SPAN);
            float ground = lattice.get(Lattice.HEIGHT) - SEA;
            float hill = Math.min(lattice.get(Lattice.HILL), MOST_HILL);
            float lift = Math.max(Math.max(3.0F, ground), hill);
            float span = Math.clamp((16.0F + 2.6F * lift) * variation, LEAST_SPAN, MOST_SPAN);
            float roughness = lattice.get(Lattice.ROUGHNESS) * Math.min(1.0F, lift / CALM);
            float rise = Float.MAX_VALUE;
            float raised = 0.0F;
            if (reach < FAR) {
                float outward = Math.max(0.0F, reach - FLUSH);
                float along = Math.min(1.0F, outward / span);
                float rounded = soft * (1.0F - smooth((nearest - SOFT_FROM) / SOFT_RUN));
                float curve = along * (2.0F - along);
                curve += rounded * (smooth(along) - curve);
                float rough = rough(roughness, along, outward - span);
                rise = bank(lift * curve, outward - span, variation, reach) + rough;
                if (headShare < 1.0F) {
                    rise = Math.min(rise, lift * headShare + rough);
                }
            }
            if (beach) {
                float inland = Math.min(Math.max(lattice.get(Lattice.INLAND), lattice.get(Lattice.SLOPE)), MOST_HILL);
                float run = Math.clamp(16.0F + 3.0F * inland, LEAST_SPAN, COAST_SPAN);
                float along = Math.clamp(past / run, 0.0F, 1.0F);
                float curve = along * (2.0F - along);
                float height = Math.max(Math.max(3.0F, ground), inland);
                rise = Math.min(rise, bank(height * curve, past - run, variation, coastward));
                float amount = inland * (1.0F - smooth((past - run) / run));
                if (amount > 0.0F) {
                    raised = Math.min(amount * curve, 6.0F + Math.max(0.0F, lattice.get(Lattice.FOOT)));
                }
            }
            column.ceiling = SEA + Math.max(0, Math.round(rise));
            if (raised > 0.0F) {
                column.top = Math.min(column.ceiling, SEA + Math.round(raised));
                int deepest = column.land ? SEA - (beach ? 2 * FILL_DEPTH : 2) : SEA - 2;
                column.base = Math.max(deepest, Math.min(SEA + Math.round(ground), column.top) - (beach ? 2 * FILL_DEPTH : FILL_DEPTH));
            }
            if (sea && (past <= 0.0F || !column.land)) {
                column.top = Math.max(column.top, shelf);
                column.base = Math.min(column.base, SEA - 56);
            }
            if (column.land && nearest < BANK) {
                column.floor = (int) (SEA - Math.max(0.0F, nearest - 3.0F) * 0.7F);
            }
            return true;
        }

        private static float rough(float roughness, float along, float beyond) {
            return roughness * (4.0F * along * (1.0F - along) + Math.min(1.5F, Math.max(0.0F, beyond) / 24.0F));
        }

        private static float bank(float curved, float beyond, float variation, float distance) {
            float past = Math.max(0.0F, beyond) * (0.5F + 0.5F * variation);
            return curved + past * (RELEASE + past / STEEPEN) + Math.max(0.0F, distance - FAR + REJOIN) * REJOIN_RATE;
        }

        private boolean shapes(int minX, int minZ, int maxX, int maxZ) {
            return this.near(minX, minZ, maxX, maxZ) || this.coastal(minX, minZ, maxX, maxZ);
        }

        private boolean coastal(int minX, int minZ, int maxX, int maxZ) {
            return this.coast != null && this.coast.distance((minX + maxX) / 2, (minZ + maxZ) / 2) < FAR + 0.75F * Math.max(maxX - minX, maxZ - minZ);
        }

        private static float flare(float half, float inland) {
            float spread = Math.clamp(half * 2.0F, FLARE_LEAST, FLARE_MOST);
            float near = 1.0F - inland / Math.clamp(spread * FLARE_RUN, FLARE_SHORTEST, FLARE_LONGEST);
            return near <= 0.0F ? 0.0F : spread * (0.3F * near * near + 0.2F * (1.0F - (float) Math.sqrt(Math.max(0.0F, 1.0F - near * near))));
        }

        private static float smooth(float amount) {
            float clamped = Math.clamp(amount, 0.0F, 1.0F);
            return clamped * clamped * (3.0F - 2.0F * clamped);
        }

        private Plan tile(int tileX, int tileZ) {
            long key = key(tileX, tileZ);
            Tile tile = this.tiles.get(key);
            if (tile == null) {
                if (this.tiles.size() >= TILE_LIMIT) {
                    this.tiles.clear();
                }
                tile = this.tiles.computeIfAbsent(key, ignored -> new Tile());
            }
            Plan plan = tile.plan;
            if (plan == null) {
                synchronized (tile) {
                    plan = tile.plan;
                    if (plan == null) {
                        plan = this.plan(tileX, tileZ);
                        tile.plan = plan;
                    }
                }
            }
            return plan;
        }

        private Plan plan(int tileX, int tileZ) {
            int border = PAD + REACH * 2 + 1;
            int size = BLOCK + border * 2;
            int nodes = size * size;
            int originX = tileX * BLOCK - border;
            int originZ = tileZ * BLOCK - border;
            float[] ground = new float[nodes];
            float[] rain = new float[nodes];
            boolean[] ocean = new boolean[nodes];
            this.terrain.window(originX, originZ, size, ground, rain, ocean);

            float[] distance = new float[nodes];
            int[] order = new int[nodes];
            int count = this.flood(originX, originZ, size, ground, ocean, distance, order);

            int[] parent = new int[nodes];
            Arrays.fill(parent, -1);
            float[] flow = new float[nodes];
            for (int i = 0; i < count; i++) {
                int node = order[i];
                int x = node % size;
                int z = node / size;
                float own = distance[node];
                if (own <= 0.0F || x == 0 || z == 0 || x == size - 1 || z == size - 1) {
                    continue;
                }
                double best = Double.MAX_VALUE;
                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    for (int offsetX = -1; offsetX <= 1; offsetX++) {
                        int next = node + offsetZ * size + offsetX;
                        if (distance[next] > own - STEP || this.blocked(originX + x, originZ + z, offsetX, offsetZ)) {
                            continue;
                        }
                        double middleX = originX + x + offsetX * 0.5;
                        double middleZ = originZ + z + offsetZ * 0.5;
                        double roughness = this.noise(middleX, middleZ, 9.5, 15) + 0.5 * this.noise(middleX, middleZ, 3.6, 16);
                        double score = ground[next] + 22.0 * roughness + 4.0 * (distance[next] - own);
                        if (score < best) {
                            best = score;
                            parent[node] = next;
                        }
                    }
                }
                if (parent[node] >= 0 && x >= REACH && z >= REACH && x < size - REACH && z < size - REACH) {
                    flow[node] = 0.35F + 1.3F * Math.clamp(rain[node] + 0.5F, 0.0F, 1.0F);
                }
            }

            int[] biggest = new int[nodes];
            Arrays.fill(biggest, -1);
            for (int i = count - 1; i >= 0; i--) {
                int node = order[i];
                int next = parent[node];
                if (next >= 0) {
                    flow[next] += flow[node];
                    if (biggest[next] < 0 || flow[biggest[next]] < flow[node]) {
                        biggest[next] = node;
                    }
                }
            }

            boolean[] river = new boolean[nodes];
            for (int i = 0; i < count; i++) {
                int node = order[i];
                int next = parent[node];
                if (next >= 0) {
                    river[node] = flow[node] >= this.shape.sourceFlow || river[next] && biggest[next] == node && flow[node] >= HEADWARD * this.shape.sourceFlow && this.noise(originX + node % size, originZ + node / size, 20.0, 22) > -0.4;
                }
            }

            int[] main = new int[nodes];
            Arrays.fill(main, -1);
            int[] upstream = new int[nodes];
            float[] lake = new float[nodes];
            for (int i = count - 1; i >= 0; i--) {
                int node = order[i];
                int next = parent[node];
                if (next < 0 || !river[node]) {
                    continue;
                }
                lake[node] = this.lake(main[node] < 0, ground, size, node, originX + node % size, originZ + node / size);
                if (main[node] < 0 && lake[node] > 0.0F) {
                    upstream[node] = TAPER;
                }
                upstream[next] = Math.max(upstream[next], upstream[node] + 1);
                if (main[next] < 0 || flow[main[next]] < flow[node]) {
                    main[next] = node;
                }
            }

            @SuppressWarnings("unchecked")
            List<Piece>[] buckets = new List[BUCKETS * BUCKETS];
            boolean[] near = new boolean[BUCKETS * BUCKETS];
            float[] far = new float[FAR_POINTS * FAR_POINTS];
            Arrays.fill(far, FAR);
            float baseX = tileX * (float) SPAN;
            float baseZ = tileZ * (float) SPAN;
            float[] placeX = new float[nodes];
            float[] placeZ = new float[nodes];
            for (int node = 0; node < nodes; node++) {
                if (!river[node]) {
                    continue;
                }
                for (int point : new int[]{node, parent[node]}) {
                    int cellX = originX + point % size;
                    int cellZ = originZ + point / size;
                    placeX[point] = (float) ((cellX + 0.5 + 0.5 * (ValueNoise.unit(this.salt, cellX, cellZ, 17) - 0.5)) * CELL) - baseX;
                    placeZ[point] = (float) ((cellZ + 0.5 + 0.5 * (ValueNoise.unit(this.salt, cellX, cellZ, 18) - 0.5)) * CELL) - baseZ;
                }
            }
            straighten(placeX, placeZ, river, main, parent);
            prune(placeX, placeZ, river, main, parent, lake, flow, distance, order, count);
            float[] pointsX = new float[4];
            float[] pointsZ = new float[4];
            int[] through = new int[4];
            int first = border - PAD;
            int last = size - first;
            for (int z = first; z < last; z++) {
                for (int x = first; x < last; x++) {
                    int node = z * size + x;
                    int next = parent[node];
                    if (next < 0 || !river[node]) {
                        continue;
                    }
                    through[0] = main[node] >= 0 ? main[node] : node;
                    through[1] = node;
                    through[2] = next;
                    through[3] = parent[next] >= 0 ? parent[next] : next;
                    for (int i = 0; i < 4; i++) {
                        pointsX[i] = placeX[through[i]];
                        pointsZ[i] = placeZ[through[i]];
                    }
                    if (parent[next] < 0) {
                        this.square(baseX, baseZ, pointsX, pointsZ);
                    }
                    float fromWidth = this.width(flow[node]);
                    float toWidth = river[next] && main[next] != node ? fromWidth : this.width(flow[next]);
                    float[] start = this.bend(baseX, baseZ, pointsX[1], pointsZ[1]);
                    float previousX = start[0];
                    float previousZ = start[1];
                    float previousWidth = this.shaped(fromWidth, upstream[node]);
                    boolean mouth = distance[next] <= MOUTH_CELLS;
                    boolean source = main[node] < 0 && lake[node] <= 0.0F;
                    for (int i = 1; i <= PIECES; i++) {
                        float along = i / (float) PIECES;
                        float[] point = this.bend(baseX, baseZ, spline(pointsX, along), spline(pointsZ, along));
                        float nextX = point[0];
                        float nextZ = point[1];
                        float nextWidth = this.shaped(fromWidth + (toWidth - fromWidth) * along, upstream[node] + along);
                        this.add(buckets, near, far, Piece.river(previousX, previousZ, nextX, nextZ, previousWidth, nextWidth, 1.0F, 1.0F, mouth, source ? 1.0F - (i - 1) / (float) PIECES : 0.0F, source ? 1.0F - along : 0.0F));
                        previousX = nextX;
                        previousZ = nextZ;
                        previousWidth = nextWidth;
                    }
                    if (parent[next] < 0) {
                        float runX = pointsX[2] - pointsX[1];
                        float runZ = pointsZ[2] - pointsZ[1];
                        float scale = ESTUARY / (float) Math.max(1.0, Math.hypot(runX, runZ));
                        float offshore = 0.0F;
                        for (int i = 1; i <= PIECES; i++) {
                            float[] point = this.bend(baseX, baseZ, pointsX[2] + runX * scale * i / PIECES, pointsZ[2] + runZ * scale * i / PIECES);
                            if (this.coast != null) {
                                int worldX = (int) Math.floor(baseX + point[0]);
                                int worldZ = (int) Math.floor(baseZ + point[1]);
                                boolean land = this.continents.sampleValue(SamplerContext.builder().build(), worldX, 0, worldZ) >= ShoreDistanceFunction.WATERLINE;
                                float away = land ? 0.0F : this.coast.distance(worldX, worldZ);
                                if (offshore >= ESTUARY_OPEN && away < offshore - ESTUARY_CLOSE) {
                                    break;
                                }
                                offshore = Math.max(offshore, away);
                            }
                            this.add(buckets, near, far, Piece.river(previousX, previousZ, point[0], point[1], previousWidth, previousWidth, 1.0F - (i - 1) / (float) PIECES, 1.0F - i / (float) PIECES, true, 0.0F, 0.0F));
                            previousX = point[0];
                            previousZ = point[1];
                        }
                    }
                    if (lake[node] > 0.0F) {
                        this.add(buckets, near, far, Piece.lake(start[0], start[1], lake[node]));
                    } else if (main[node] < 0) {
                        float backX = pointsX[1] - pointsX[2];
                        float backZ = pointsZ[1] - pointsZ[2];
                        float scale = HEAD_LENGTH / (float) Math.max(1.0, Math.hypot(backX, backZ));
                        float[] end = this.bend(baseX, baseZ, pointsX[1] + backX * scale, pointsZ[1] + backZ * scale);
                        this.add(buckets, near, far, Piece.head(start[0], start[1], end[0], end[1]));
                    }
                }
            }

            Piece[][] packed = new Piece[buckets.length][];
            for (int i = 0; i < buckets.length; i++) {
                if (buckets[i] != null) {
                    packed[i] = buckets[i].toArray(new Piece[0]);
                }
            }
            boolean reached = false;
            for (float distanceToRiver : far) {
                if (distanceToRiver < FAR) {
                    reached = true;
                    break;
                }
            }
            return new Plan(packed, near, reached ? far : null);
        }

        private void square(float baseX, float baseZ, float[] pointsX, float[] pointsZ) {
            float[] mouth = this.bend(baseX, baseZ, pointsX[2], pointsZ[2]);
            int worldX = (int) Math.floor(baseX + mouth[0]);
            int worldZ = (int) Math.floor(baseZ + mouth[1]);
            SamplerContext context = SamplerContext.builder().build();
            float seaX = this.continents.sampleValue(context, worldX - SQUARE_PROBE, 0, worldZ) - this.continents.sampleValue(context, worldX + SQUARE_PROBE, 0, worldZ);
            float seaZ = this.continents.sampleValue(context, worldX, 0, worldZ - SQUARE_PROBE) - this.continents.sampleValue(context, worldX, 0, worldZ + SQUARE_PROBE);
            float steep = (float) Math.hypot(seaX, seaZ);
            float runX = pointsX[2] - pointsX[1];
            float runZ = pointsZ[2] - pointsZ[1];
            float length = (float) Math.hypot(runX, runZ);
            if (steep <= 0.0F || seaX * runX + seaZ * runZ <= 0.0F) {
                return;
            }
            float stepX = seaX / steep * length;
            float stepZ = seaZ / steep * length;
            pointsX[2] = pointsX[1] + stepX;
            pointsZ[2] = pointsZ[1] + stepZ;
            pointsX[3] = pointsX[2] + stepX;
            pointsZ[3] = pointsZ[2] + stepZ;
        }

        private float[] bend(float baseX, float baseZ, float x, float z) {
            double targetX = baseX + (double) x;
            double targetZ = baseZ + (double) z;
            double sourceX = targetX;
            double sourceZ = targetZ;
            for (int i = 0; i < BEND_STEPS; i++) {
                double movedX = 0.5 * (targetX - this.shiftX(sourceX, sourceZ) - sourceX);
                sourceZ += 0.5 * (targetZ - this.shiftZ(sourceX, sourceZ) - sourceZ);
                sourceX += movedX;
            }
            return new float[]{(float) (sourceX - baseX), (float) (sourceZ - baseZ)};
        }

        private static void prune(float[] placeX, float[] placeZ, boolean[] river, int[] main, int[] parent, float[] lake, float[] flow, float[] distance, int[] order, int count) {
            float[] length = new float[river.length];
            int[] longest = new int[river.length];
            Arrays.fill(longest, -1);
            for (int i = count - 1; i >= 0; i--) {
                int node = order[i];
                if (river[node]) {
                    int next = parent[node];
                    if (lake[node] > 0.0F) {
                        length[node] = Math.max(length[node], SHORTEST_RIVER);
                    }
                    length[node] += (float) Math.hypot(placeX[next] - placeX[node], placeZ[next] - placeZ[node]);
                    length[next] = Math.max(length[next], length[node]);
                    if (longest[next] < 0 || length[longest[next]] < length[node]) {
                        longest[next] = node;
                    }
                }
            }
            float[] course = new float[river.length];
            for (int i = 0; i < count; i++) {
                int node = order[i];
                if (river[node]) {
                    int next = parent[node];
                    course[node] = river[next] ? course[next] : length[node] - 0.5F * (float) Math.hypot(placeX[next] - placeX[node], placeZ[next] - placeZ[node]);
                }
            }
            List<Integer> mouths = new ArrayList<>();
            for (int node = 0; node < river.length; node++) {
                if (river[node] && distance[parent[node]] <= 0.0F && course[node] >= SHORTEST_RIVER) {
                    mouths.add(node);
                }
            }
            mouths.sort((first, second) -> Float.compare(flow[second], flow[first]));
            boolean[] dropped = new boolean[river.length];
            List<Integer> open = new ArrayList<>();
            for (int node : mouths) {
                int end = parent[node];
                for (int other : open) {
                    dropped[node] |= Math.hypot(placeX[end] - placeX[other], placeZ[end] - placeZ[other]) < 130.0;
                }
                if (!dropped[node]) {
                    open.add(end);
                }
            }
            for (int i = 0; i < count; i++) {
                int node = order[i];
                if (river[node]) {
                    int next = parent[node];
                    dropped[node] |= course[node] < SHORTEST_RIVER || dropped[next] || river[next] && longest[next] != node && length[node] < SHORTEST_TRIBUTARY;
                    if (river[next] && distance[next] <= 1.5625F) {
                        int kept = longest[next] != main[next] && length[main[next]] < SHORTEST_TRIBUTARY ? longest[next] : main[next];
                        dropped[node] |= node != kept;
                    }
                }
            }
            for (int node = 0; node < river.length; node++) {
                if (dropped[node]) {
                    river[node] = false;
                } else if (river[node]) {
                    int next = parent[node];
                    if (main[next] >= 0 && dropped[main[next]]) {
                        main[next] = longest[next];
                    }
                }
            }
        }

        private static void straighten(float[] placeX, float[] placeZ, boolean[] river, int[] main, int[] parent) {
            for (int pass = 0; pass < BEND_PASSES; pass++) {
                float[] fromX = placeX.clone();
                float[] fromZ = placeZ.clone();
                for (int node = 0; node < river.length; node++) {
                    if (!river[node] || main[node] < 0) {
                        continue;
                    }
                    int before = main[node];
                    int after = parent[node];
                    float inX = fromX[node] - fromX[before];
                    float inZ = fromZ[node] - fromZ[before];
                    float outX = fromX[after] - fromX[node];
                    float outZ = fromZ[after] - fromZ[node];
                    float lengths = (float) Math.sqrt((inX * inX + inZ * inZ) * (outX * outX + outZ * outZ));
                    if (inX * outX + inZ * outZ < SHARPEST * lengths) {
                        placeX[node] += 0.25F * (outX - inX);
                        placeZ[node] += 0.25F * (outZ - inZ);
                    }
                }
            }
        }

        private int flood(int originX, int originZ, int size, float[] ground, boolean[] ocean, float[] distance, int[] order) {
            float maxGround = this.shape.maxGround;
            boolean[] open = new boolean[size * size];
            for (int z = 1; z < size - 1; z++) {
                for (int x = 1; x < size - 1; x++) {
                    int node = z * size + x;
                    if (ocean[node] || ground[node] > maxGround) {
                        continue;
                    }
                    float highest = 0.0F;
                    for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                        for (int offsetX = -1; offsetX <= 1; offsetX++) {
                            highest = Math.max(highest, ground[node + offsetZ * size + offsetX]);
                        }
                    }
                    open[node] = highest <= maxGround + SHOULDER;
                }
            }

            LongHeapPriorityQueue queue = new LongHeapPriorityQueue();
            for (int node = 0; node < distance.length; node++) {
                distance[node] = ocean[node] ? 0.0F : Float.MAX_VALUE;
                int x = node % size;
                if (ocean[node] && (x > 0 && !ocean[node - 1] || x < size - 1 && !ocean[node + 1] || node >= size && !ocean[node - size] || node < distance.length - size && !ocean[node + size])) {
                    queue.enqueue(node);
                }
            }
            boolean[] visited = new boolean[size * size];
            int count = 0;
            while (!queue.isEmpty()) {
                int node = (int) (queue.dequeueLong() & 0xFFFFF);
                if (visited[node]) {
                    continue;
                }
                visited[node] = true;
                order[count++] = node;
                int x = node % size;
                int z = node / size;
                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    for (int offsetX = -1; offsetX <= 1; offsetX++) {
                        if (x + offsetX < 0 || x + offsetX >= size || z + offsetZ < 0 || z + offsetZ >= size) {
                            continue;
                        }
                        int next = node + offsetZ * size + offsetX;
                        float travelled = distance[node] + (offsetX != 0 && offsetZ != 0 ? 1.4142F : 1.0F);
                        if (travelled < distance[next] && travelled <= REACH && open[next] && !this.blocked(originX + x, originZ + z, offsetX, offsetZ)) {
                            distance[next] = travelled;
                            queue.enqueue((long) (travelled * 1024.0F) << 20 | next);
                        }
                    }
                }
            }
            return count;
        }

        private boolean blocked(int cellX, int cellZ, int offsetX, int offsetZ) {
            if (offsetX == 0 || offsetZ == 0) {
                return false;
            }
            return (offsetX == offsetZ) != ValueNoise.unit(this.salt, cellX + Math.min(0, offsetX), cellZ + Math.min(0, offsetZ), 19) < 0.5;
        }

        private float lake(boolean headwater, float[] ground, int size, int node, int cellX, int cellZ) {
            if (ValueNoise.unit(this.salt, cellX, cellZ, 20) >= (headwater ? this.shape.lakeChance : this.shape.lakeChance * 0.12F)) {
                return 0.0F;
            }
            float low = Float.MAX_VALUE;
            float high = -Float.MAX_VALUE;
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                for (int offsetX = -1; offsetX <= 1; offsetX++) {
                    float near = ground[node + offsetZ * size + offsetX];
                    low = Math.min(low, near);
                    high = Math.max(high, near);
                }
            }
            if (high - low > 12.0F || high > this.shape.maxGround + SHOULDER / 2.0F) {
                return 0.0F;
            }
            return 40.0F + 70.0F * (float) ValueNoise.unit(this.salt, cellX, cellZ, 21);
        }

        private float width(float flow) {
            float share = Math.clamp((flow - this.shape.sourceFlow) / Math.max(1.0F, this.shape.greatFlow - this.shape.sourceFlow), 0.0F, 2.25F);
            return this.shape.minWidth + (this.shape.maxWidth - this.shape.minWidth) * (float) Math.sqrt(share);
        }

        private float shaped(float width, float upstream) {
            float grown = Math.min(1.0F, upstream / TAPER);
            return TIP_WIDTH + (width - TIP_WIDTH) * grown * (2.0F - grown);
        }

        private void add(List<Piece>[] buckets, boolean[] near, float[] far, Piece piece) {
            float low = Math.min(piece.x, piece.x + piece.alongX);
            float high = Math.max(piece.x, piece.x + piece.alongX);
            float top = Math.min(piece.z, piece.z + piece.alongZ);
            float bottom = Math.max(piece.z, piece.z + piece.alongZ);
            float reach = (float) Math.sqrt(piece.limit);
            float half = piece.half + Math.max(0.0F, piece.growth);
            float wide = Math.max(reach, half + FAR);
            if (high + wide < 0.0F || low - wide >= SPAN || bottom + wide < 0.0F || top - wide >= SPAN) {
                return;
            }
            for (int z = bucket(top - wide); z <= bucket(bottom + wide); z++) {
                for (int x = bucket(low - wide); x <= bucket(high + wide); x++) {
                    near[z * BUCKETS + x] = true;
                }
            }
            if (!piece.head) {
                stamp(far, piece, low - half - FAR, high + half + FAR, top - half - FAR, bottom + half + FAR);
            }
            if (high + reach < 0.0F || low - reach >= SPAN || bottom + reach < 0.0F || top - reach >= SPAN) {
                return;
            }
            for (int z = bucket(top - reach); z <= bucket(bottom + reach); z++) {
                for (int x = bucket(low - reach); x <= bucket(high + reach); x++) {
                    int index = z * BUCKETS + x;
                    if (buckets[index] == null) {
                        buckets[index] = new ArrayList<>();
                    }
                    buckets[index].add(piece);
                }
            }
        }

        private static void stamp(float[] far, Piece piece, float low, float high, float top, float bottom) {
            int lastX = Math.min(FAR_POINTS - 1, (int) Math.floor(high / GRID));
            int lastZ = Math.min(FAR_POINTS - 1, (int) Math.floor(bottom / GRID));
            for (int z = Math.max(0, (int) Math.ceil(top / GRID)); z <= lastZ; z++) {
                for (int x = Math.max(0, (int) Math.ceil(low / GRID)); x <= lastX; x++) {
                    float fromX = x * GRID - piece.x;
                    float fromZ = z * GRID - piece.z;
                    float amount = Math.clamp((fromX * piece.alongX + fromZ * piece.alongZ) * piece.inverseLength, 0.0F, 1.0F);
                    fromX -= piece.alongX * amount;
                    fromZ -= piece.alongZ * amount;
                    float half = piece.half + piece.growth * amount;
                    float squared = fromX * fromX + fromZ * fromZ;
                    float limit = far[z * FAR_POINTS + x] + half;
                    if (limit > 0.0F && squared < limit * limit) {
                        far[z * FAR_POINTS + x] = (float) Math.sqrt(squared) - half;
                    }
                }
            }
        }

        private static int bucket(float local) {
            return Math.clamp((int) local / BUCKET, 0, BUCKETS - 1);
        }

        private static float spline(float[] points, float along) {
            float a = points[0];
            float b = points[1];
            float c = points[2];
            float d = points[3];
            return 0.5F * (2.0F * b + (c - a) * along + (2.0F * a - 5.0F * b + 4.0F * c - d) * along * along + (3.0F * b - a - 3.0F * c + d) * along * along * along);
        }

        private static long key(int x, int z) {
            return (long) x << 32 | z & 0xFFFFFFFFL;
        }

    }

    private static final class Terrain {

        private static final int BLOCK = Network.BLOCK;
        private static final int LIMIT = 4096;
        private static final float EXTREME = 0.9995F;
        private static final float IMPASSABLE = 10000.0F;

        private final ConcurrentHashMap<Long, float[]> blocks = new ConcurrentHashMap<>();
        private final Network network;
        private final DensitySampler rainfall;
        private final DensitySampler temperature;

        private Terrain(Network network, DensitySampler rainfall, DensitySampler temperature) {
            this.temperature = temperature;
            this.network = network;
            this.rainfall = rainfall;
        }

        private void window(int nodeX, int nodeZ, int size, float[] ground, float[] rain, boolean[] ocean) {
            for (int blockZ = Math.floorDiv(nodeZ, BLOCK); blockZ <= Math.floorDiv(nodeZ + size - 1, BLOCK); blockZ++) {
                for (int blockX = Math.floorDiv(nodeX, BLOCK); blockX <= Math.floorDiv(nodeX + size - 1, BLOCK); blockX++) {
                    float[] block = this.block(blockX, blockZ);
                    for (int z = Math.max(nodeZ, blockZ * BLOCK); z < Math.min(nodeZ + size, (blockZ + 1) * BLOCK); z++) {
                        for (int x = Math.max(nodeX, blockX * BLOCK); x < Math.min(nodeX + size, (blockX + 1) * BLOCK); x++) {
                            int from = ((z - blockZ * BLOCK) * BLOCK + x - blockX * BLOCK) * 2;
                            int to = (z - nodeZ) * size + x - nodeX;
                            ground[to] = block[from];
                            rain[to] = block[from + 1];
                            ocean[to] = block[from] == 0.0F;
                        }
                    }
                }
            }
        }

        private float[] block(int blockX, int blockZ) {
            long key = Network.key(blockX, blockZ);
            float[] block = this.blocks.get(key);
            if (block != null) {
                return block;
            }
            block = new float[BLOCK * BLOCK * 2];
            SamplerContext context = SamplerContext.builder().build();
            for (int z = 0; z < BLOCK; z++) {
                for (int x = 0; x < BLOCK; x++) {
                    int targetX = (blockX * BLOCK + x) * Network.CELL + Network.CELL / 2;
                    int targetZ = (blockZ * BLOCK + z) * Network.CELL + Network.CELL / 2;
                    double sourceX = targetX;
                    double sourceZ = targetZ;
                    for (int i = 0; i < 2; i++) {
                        double movedX = targetX - this.network.shiftX(sourceX, sourceZ);
                        sourceZ = targetZ - this.network.shiftZ(sourceX, sourceZ);
                        sourceX = movedX;
                    }
                    int sampleX = (int) Math.floor(sourceX);
                    int sampleZ = (int) Math.floor(sourceZ);
                    if (this.network.continents.sampleValue(context, sampleX, 0, sampleZ) < ShoreDistanceFunction.WATERLINE) {
                        continue;
                    }
                    int index = (z * BLOCK + x) * 2;
                    boolean extreme = Math.abs(this.temperature.sampleValue(context, sampleX, 0, sampleZ)) > EXTREME;
                    block[index] = extreme ? IMPASSABLE : this.network.surface(context, this.network.height, sampleX, sampleZ);
                    block[index + 1] = this.rainfall.sampleValue(context, sampleX, 0, sampleZ);
                }
            }
            if (this.blocks.size() >= LIMIT) {
                this.blocks.clear();
            }
            this.blocks.put(key, block);
            return block;
        }

    }

}