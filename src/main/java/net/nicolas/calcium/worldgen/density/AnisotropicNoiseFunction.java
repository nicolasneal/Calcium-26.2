package net.nicolas.calcium.worldgen.density;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public record AnisotropicNoiseFunction(Holder<NormalNoise> noise, double xzScale, double stretch, DensityFunction shiftX, DensityFunction shiftZ) implements DensityFunction {

    public static final MapCodec<AnisotropicNoiseFunction> CODEC = RecordCodecBuilder.<AnisotropicNoiseFunction>mapCodec(instance -> instance.group(
        NormalNoise.CODEC.fieldOf("noise").forGetter(AnisotropicNoiseFunction::noise),
        Codec.DOUBLE.fieldOf("xz_scale").forGetter(AnisotropicNoiseFunction::xzScale),
        Codec.doubleRange(0.1, 10.0).fieldOf("stretch").forGetter(AnisotropicNoiseFunction::stretch),
        DensityFunction.CODEC.fieldOf("shift_x").forGetter(AnisotropicNoiseFunction::shiftX),
        DensityFunction.CODEC.fieldOf("shift_z").forGetter(AnisotropicNoiseFunction::shiftZ)
    ).apply(instance, AnisotropicNoiseFunction::new));

    @Override
    public DensitySampler compileSampler(CompileContext context) {
        double root = Math.sqrt(this.stretch);
        return new Sampler(context.createNoiseSampler(this.noise), this.xzScale * root, this.xzScale / root, this.shiftX.compileSampler(context), this.shiftZ.compileSampler(context));
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction rewrittenShiftX = rule.rewrite(this.shiftX);
        DensityFunction rewrittenShiftZ = rule.rewrite(this.shiftZ);
        return rewrittenShiftX == this.shiftX && rewrittenShiftZ == this.shiftZ ? this : new AnisotropicNoiseFunction(this.noise, this.xzScale, this.stretch, rewrittenShiftX, rewrittenShiftZ);
    }

    @Override
    public Interval range() {
        return this.noise.value().range();
    }

    @Override
    public int domainAxes() {
        return this.shiftX.domainAxes() | this.shiftZ.domainAxes() | AXIS_X | AXIS_Z;
    }

    @Override
    public MapCodec<? extends DensityFunction> codec() {
        return CODEC;
    }

    private record Sampler(Noise noise, double scaleX, double scaleZ, DensitySampler shiftX, DensitySampler shiftZ) implements DensitySampler {

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer buffer, DensityVolume volume) {
            try (ScopedDensityBuffer shiftsZ = context.acquireBuffer(volume)) {
                this.shiftX.sampleVolume(context, buffer, volume);
                this.shiftZ.sampleVolume(context, shiftsZ, volume);
                for (int x = 0; x < volume.sizeX(); x++) {
                    double scaledX = volume.blockX(x) * this.scaleX;
                    for (int z = 0; z < volume.sizeZ(); z++) {
                        double scaledZ = volume.blockZ(z) * this.scaleZ;
                        for (int y = 0; y < volume.sizeY(); y++) {
                            int index = volume.indexUnchecked(x, y, z);
                            buffer.set(index, this.noise.get(scaledX + buffer.get(index), 0.0, scaledZ + shiftsZ.get(index)));
                        }
                    }
                }
            }
        }

        @Override
        public float sampleValue(SamplerContext context, int x, int y, int z) {
            double sampleX = x * this.scaleX + this.shiftX.sampleValue(context, x, y, z);
            double sampleZ = z * this.scaleZ + this.shiftZ.sampleValue(context, x, y, z);
            return this.noise.get(sampleX, 0.0, sampleZ);
        }

    }

}