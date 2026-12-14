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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public record NoiseChance(double noiseFactor, float minChance, float maxChance, double noiseLow, double noiseHigh, long seed, boolean emptyBelow, double exponent) implements PlacementModifier {

    public static final MapCodec<NoiseChance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.DOUBLE.fieldOf("noise_factor").forGetter(NoiseChance::noiseFactor),
        Codec.floatRange(0.0F, 1.0F).fieldOf("min_chance").forGetter(NoiseChance::minChance),
        Codec.floatRange(0.0F, 1.0F).fieldOf("max_chance").forGetter(NoiseChance::maxChance),
        Codec.DOUBLE.optionalFieldOf("noise_low", -0.8).forGetter(NoiseChance::noiseLow),
        Codec.DOUBLE.optionalFieldOf("noise_high", 0.8).forGetter(NoiseChance::noiseHigh),
        Codec.LONG.optionalFieldOf("seed", 2345L).forGetter(NoiseChance::seed),
        Codec.BOOL.optionalFieldOf("empty_below", false).forGetter(NoiseChance::emptyBelow),
        Codec.DOUBLE.optionalFieldOf("exponent", 1.0).forGetter(NoiseChance::exponent)
    ).apply(instance, NoiseChance::new));

    private static final Map<Long, SimplexNoise> NOISES = new ConcurrentHashMap<>();

    @Override public void modify(PlacementContext context, RandomSource random, BlockPos pos, Consumer<BlockPos> output) {
        SimplexNoise noise = NOISES.computeIfAbsent(this.seed, seed -> new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(seed)), false));
        double value = noise.get(pos.getX() / this.noiseFactor, pos.getZ() / this.noiseFactor);
        if (this.emptyBelow && value < this.noiseLow) {
            return;
        }
        double progress = Math.pow(Math.clamp((value - this.noiseLow) / (this.noiseHigh - this.noiseLow), 0.0, 1.0), this.exponent);
        float chance = Mth.lerp((float)progress, this.minChance, this.maxChance);
        if (random.nextFloat() < chance) {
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