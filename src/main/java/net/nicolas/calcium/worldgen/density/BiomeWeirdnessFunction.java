package net.nicolas.calcium.worldgen.density;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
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

import java.util.List;
import java.util.Optional;

public record BiomeWeirdnessFunction(DensityFunction input, DensityFunction selector, float oceanBelow, Layout land, Layout ocean, Optional<DensityFunction> islands) implements DensityFunction {

    public static final int MAX_VARIANTS = 3;
    public static final float STRIDE = 2.0F;
    public static final float ISLAND_OFFSET = STRIDE * MAX_VARIANTS;

    private static final Identifier SALT_ID = Identifier.fromNamespaceAndPath("calcium", "biome_weirdness");
    private static final long OCEAN_SALT = 0x5DEECE66DL;

    public static final MapCodec<BiomeWeirdnessFunction> CODEC = RecordCodecBuilder.<BiomeWeirdnessFunction>mapCodec(instance -> instance.group(
        DensityFunction.CODEC.fieldOf("input").forGetter(BiomeWeirdnessFunction::input),
        DensityFunction.CODEC.fieldOf("selector").forGetter(BiomeWeirdnessFunction::selector),
        Codec.FLOAT.fieldOf("ocean_below").forGetter(BiomeWeirdnessFunction::oceanBelow),
        Layout.CODEC.fieldOf("land").forGetter(BiomeWeirdnessFunction::land),
        Layout.CODEC.fieldOf("ocean").forGetter(BiomeWeirdnessFunction::ocean),
        DensityFunction.CODEC.optionalFieldOf("islands").forGetter(BiomeWeirdnessFunction::islands)
    ).apply(instance, BiomeWeirdnessFunction::new));

    public record Layout(float cellSize, float jitter, float reach, float edgeWarpScale, float edgeWarpStrength, List<Float> shares) {

        public static final Codec<Layout> CODEC = RecordCodecBuilder.<Layout>create(instance -> instance.group(
            Codec.floatRange(1.0F, 100000.0F).fieldOf("cell_size").forGetter(Layout::cellSize),
            Codec.floatRange(0.0F, 1.0F).fieldOf("jitter").forGetter(Layout::jitter),
            Codec.floatRange(0.5F, 4.0F).fieldOf("reach").forGetter(Layout::reach),
            Codec.floatRange(1.0F, 100000.0F).fieldOf("edge_warp_scale").forGetter(Layout::edgeWarpScale),
            Codec.floatRange(0.0F, 100000.0F).fieldOf("edge_warp_strength").forGetter(Layout::edgeWarpStrength),
            Codec.floatRange(0.0F, 1.0F).listOf().fieldOf("shares").forGetter(Layout::shares)
        ).apply(instance, Layout::new)).validate(Layout::validate);

        private static DataResult<Layout> validate(Layout layout) {
            float total = 0.0F;
            for (float share : layout.shares) {
                total += share;
            }
            if (layout.shares.isEmpty() || layout.shares.size() > MAX_VARIANTS || total <= 0.0F) {
                return DataResult.error(() -> "shares must list between 1 and " + MAX_VARIANTS + " values that add up to more than 0");
            }
            return DataResult.success(layout);
        }

        private Patches compile(long salt) {
            double[] cumulative = new double[this.shares.size()];
            double total = 0.0;
            for (float share : this.shares) {
                total += share;
            }
            double running = 0.0;
            for (int i = 0; i < cumulative.length; i++) {
                running += this.shares.get(i);
                cumulative[i] = running / total;
            }
            int span = (int) Math.ceil(this.reach + 0.5 + this.jitter * 0.5) - 1;
            return new Patches(salt, this.cellSize, this.jitter, this.reach, this.edgeWarpScale, this.edgeWarpStrength, span, cumulative);
        }

    }

    @Override
    public DensitySampler compileSampler(CompileContext context) {
        long salt = context.createRandom(SALT_ID).nextLong();
        return new Sampler(this.input.compileSampler(context), this.selector.compileSampler(context), this.oceanBelow, this.land.compile(salt), this.ocean.compile(salt ^ OCEAN_SALT), this.islands.map(function -> function.compileSampler(context)).orElse(null));
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction rewrittenInput = rule.rewrite(this.input);
        DensityFunction rewrittenSelector = rule.rewrite(this.selector);
        Optional<DensityFunction> rewrittenIslands = this.islands.map(rule::rewrite);
        return rewrittenInput == this.input && rewrittenSelector == this.selector && rewrittenIslands.orElse(null) == this.islands.orElse(null) ? this : new BiomeWeirdnessFunction(rewrittenInput, rewrittenSelector, this.oceanBelow, this.land, this.ocean, rewrittenIslands);
    }

    @Override
    public Interval range() {
        Interval range = this.input.range();
        float high = Math.max(Math.abs(range.min()), Math.abs(range.max()));
        float low = range.min() <= 0.0F && range.max() >= 0.0F ? 0.0F : Math.min(Math.abs(range.min()), Math.abs(range.max()));
        int variants = Math.max(this.land.shares.size(), this.ocean.shares.size());
        return Interval.of(low, high + (this.islands.isPresent() ? ISLAND_OFFSET : STRIDE * (variants - 1)));
    }

    @Override
    public int domainAxes() {
        return this.input.domainAxes() | this.selector.domainAxes() | this.islands.map(DensityFunction::domainAxes).orElse(0) | AXIS_X | AXIS_Z;
    }

    @Override
    public MapCodec<? extends DensityFunction> codec() {
        return CODEC;
    }

    private record Sampler(DensitySampler input, DensitySampler selector, float oceanBelow, Patches land, Patches ocean, DensitySampler islands) implements DensitySampler {

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer buffer, DensityVolume volume) {
            this.input.sampleVolume(context, buffer, volume);
            try (ScopedDensityBuffer selected = context.acquireBuffer(volume); ScopedDensityBuffer masked = context.acquireBuffer(volume)) {
                this.selector.sampleVolume(context, selected, volume);
                if (this.islands != null) {
                    this.islands.sampleVolume(context, masked, volume);
                }
                for (int x = 0; x < volume.sizeX(); x++) {
                    for (int z = 0; z < volume.sizeZ(); z++) {
                        float mask = this.islands == null ? 0.0F : masked.get(volume.indexUnchecked(x, 0, z));
                        float offset = this.offset(selected.get(volume.indexUnchecked(x, 0, z)), mask, volume.blockX(x), volume.blockZ(z));
                        for (int y = 0; y < volume.sizeY(); y++) {
                            int index = volume.indexUnchecked(x, y, z);
                            buffer.set(index, Math.min(Math.abs(buffer.get(index)), 1.0F) + offset);
                        }
                    }
                }
            }
        }

        @Override
        public float sampleValue(SamplerContext context, int x, int y, int z) {
            float mask = this.islands == null ? 0.0F : this.islands.sampleValue(context, x, 0, z);
            return Math.min(Math.abs(this.input.sampleValue(context, x, y, z)), 1.0F) + this.offset(this.selector.sampleValue(context, x, 0, z), mask, x, z);
        }

        private float offset(float selected, float mask, int blockX, int blockZ) {
            if (mask > 0.5F && selected >= this.oceanBelow - 0.02F) {
                return ISLAND_OFFSET;
            }
            return STRIDE * (selected < this.oceanBelow ? this.ocean : this.land).variant(blockX, blockZ);
        }

    }

    private record Patches(long salt, float cellSize, float jitter, float reach, float edgeWarpScale, float edgeWarpStrength, int span, double[] cumulative) {

        private int variant(int blockX, int blockZ) {
            double warpedX = blockX + this.edgeWarpStrength * ValueNoise.sample(this.salt, blockX / (double) this.edgeWarpScale, blockZ / (double) this.edgeWarpScale, 101);
            double warpedZ = blockZ + this.edgeWarpStrength * ValueNoise.sample(this.salt, blockX / (double) this.edgeWarpScale, blockZ / (double) this.edgeWarpScale, 202);
            int cellX = (int) Math.floor(warpedX / this.cellSize);
            int cellZ = (int) Math.floor(warpedZ / this.cellSize);
            double radius = this.reach * this.cellSize;
            double radiusSquared = radius * radius;
            double[] strength = new double[this.cumulative.length];
            double nearest = Double.MAX_VALUE;
            int nearestIndex = 0;
            for (int offsetZ = -this.span; offsetZ <= this.span; offsetZ++) {
                for (int offsetX = -this.span; offsetX <= this.span; offsetX++) {
                    int candidateX = cellX + offsetX;
                    int candidateZ = cellZ + offsetZ;
                    double pointX = (candidateX + 0.5 + (ValueNoise.unit(this.salt, candidateX, candidateZ, 1) - 0.5) * this.jitter) * this.cellSize;
                    double pointZ = (candidateZ + 0.5 + (ValueNoise.unit(this.salt, candidateX, candidateZ, 2) - 0.5) * this.jitter) * this.cellSize;
                    double distance = (pointX - warpedX) * (pointX - warpedX) + (pointZ - warpedZ) * (pointZ - warpedZ);
                    int index = this.index(ValueNoise.unit(this.salt, candidateX, candidateZ, 3));
                    if (distance < nearest) {
                        nearest = distance;
                        nearestIndex = index;
                    }
                    if (distance < radiusSquared) {
                        double falloff = 1.0 - distance / radiusSquared;
                        strength[index] += falloff * falloff;
                    }
                }
            }
            int best = nearestIndex;
            double bestStrength = strength[nearestIndex];
            for (int i = 0; i < strength.length; i++) {
                if (strength[i] > bestStrength) {
                    best = i;
                    bestStrength = strength[i];
                }
            }
            return best;
        }

        private int index(double roll) {
            for (int i = 0; i < this.cumulative.length - 1; i++) {
                if (roll < this.cumulative[i]) {
                    return i;
                }
            }
            return this.cumulative.length - 1;
        }

    }

}