package net.nicolas.calcium.worldgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.nicolas.calcium.core.util.TemperatureVariants;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public record NoiseChance(double scale, float minChance, float maxChance, double lowThreshold, double highThreshold, double exponent, long seed, boolean cutoff, boolean positional, double coldTemperature, double warmTemperature, double temperatureShift, double temperatureExponent) implements PlacementModifier {

    public static final MapCodec<NoiseChance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.DOUBLE.fieldOf("scale").forGetter(NoiseChance::scale),
        Codec.floatRange(0.0F, 1.0F).fieldOf("min_chance").forGetter(NoiseChance::minChance),
        Codec.floatRange(0.0F, 1.0F).fieldOf("max_chance").forGetter(NoiseChance::maxChance),
        Codec.DOUBLE.optionalFieldOf("low_threshold", -0.8).forGetter(NoiseChance::lowThreshold),
        Codec.DOUBLE.optionalFieldOf("high_threshold", 0.8).forGetter(NoiseChance::highThreshold),
        Codec.DOUBLE.optionalFieldOf("exponent", 1.0).forGetter(NoiseChance::exponent),
        Codec.LONG.optionalFieldOf("seed", 2345L).forGetter(NoiseChance::seed),
        Codec.BOOL.optionalFieldOf("cutoff", false).forGetter(NoiseChance::cutoff),
        Codec.BOOL.optionalFieldOf("positional", false).forGetter(NoiseChance::positional),
        Codec.DOUBLE.optionalFieldOf("cold_temperature", -1.0).forGetter(NoiseChance::coldTemperature),
        Codec.DOUBLE.optionalFieldOf("warm_temperature", 1.0).forGetter(NoiseChance::warmTemperature),
        Codec.DOUBLE.optionalFieldOf("temperature_shift", 0.0).forGetter(NoiseChance::temperatureShift),
        Codec.DOUBLE.optionalFieldOf("temperature_exponent", 1.0).forGetter(NoiseChance::temperatureExponent)
    ).apply(instance, NoiseChance::new));

    private static final Map<Long, SimplexNoise> NOISES = new ConcurrentHashMap<>();

    @Override public void modify(PlacementContext context, RandomSource random, BlockPos pos, Consumer<BlockPos> output) {
        SimplexNoise noise = NOISES.computeIfAbsent(this.seed, seed -> new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(seed)), false));
        double value = noise.get(pos.getX() / this.scale, pos.getZ() / this.scale);
        double shift = 0.0;
        if (this.temperatureShift != 0.0) {
            double temperature = TemperatureVariants.temperature(context.level().getLevel(), pos);
            double middle = (this.coldTemperature + this.warmTemperature) / 2.0;
            double offset = Math.clamp((temperature - middle) / (this.warmTemperature - middle), -1.0, 1.0);
            shift = Math.copySign(Math.pow(Math.abs(offset), this.temperatureExponent), offset) * this.temperatureShift;
        }
        double low = this.lowThreshold + shift;
        double high = this.highThreshold + shift;
        if (this.cutoff && value < low) {
            return;
        }
        double progress = Math.pow(Math.clamp((value - low) / (high - low), 0.0, 1.0), this.exponent);
        float chance = Mth.lerp((float) progress, this.minChance, this.maxChance);
        if (this.positional && chance <= 0.0F) {
            return;
        }
        RandomSource roll = this.positional ? RandomSource.create(Mth.getSeed(pos.getX(), 0, pos.getZ()) ^ this.seed) : random;
        if (roll.nextFloat() < chance) {
            output.accept(pos);
        }
    }

    @Override public InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain) {
        return inputDomain;
    }

    @Override public MapCodec<NoiseChance> codec() {
        return CODEC;
    }

}