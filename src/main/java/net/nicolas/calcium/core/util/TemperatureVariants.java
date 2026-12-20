package net.nicolas.calcium.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

public final class TemperatureVariants {

    private static final float COLD_LIMIT = -0.5F;
    private static final float WARM_LIMIT = 0.5F;

    private TemperatureVariants() {}

    public static boolean isCold(ServerLevelAccessor accessor, BlockPos pos) {
        ServerLevel level = accessor.getLevel();
        return level.dimension() == Level.OVERWORLD && temperature(level, pos) <= COLD_LIMIT;
    }

    public static boolean isWarm(ServerLevelAccessor accessor, BlockPos pos) {
        ServerLevel level = accessor.getLevel();
        return level.dimension() == Level.OVERWORLD && temperature(level, pos) >= WARM_LIMIT;
    }

    private static float temperature(ServerLevel level, BlockPos pos) {
        Climate.Sampler sampler = level.getChunkSource().randomState().createClimateSampler(SamplerContext.EMPTY_UNCACHED);
        return Climate.unquantizeCoord(sampler.sample(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ())).temperature());
    }

}