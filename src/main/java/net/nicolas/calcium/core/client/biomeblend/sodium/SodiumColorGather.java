package net.nicolas.calcium.core.client.biomeblend.sodium;

import net.caffeinemc.mods.sodium.client.world.biome.LevelBiomeSlice;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.Biome;
import net.nicolas.calcium.core.client.biomeblend.ColorConfig;
import net.nicolas.calcium.core.client.biomeblend.ColorGather;
import net.nicolas.calcium.core.client.biomeblend.ColorGenContext;
import net.nicolas.calcium.core.client.biomeblend.util.Array3i;

public final class SodiumColorGather {

    private SodiumColorGather() {}

    private static int getColor(LevelBiomeSlice source, ColorResolver resolver, int x, int y, int z) {
        Biome biome = source.getBiome(x, y, z).value();
        return resolver.getColor(biome, x, z);
    }

    public static void gatherColors(LevelBiomeSlice source, ColorResolver resolver, ColorGenContext context) {
        ColorConfig blendConfig = context.blendConfig;
        int sampleMinX = context.sampleMinX;
        int sampleMinY = context.sampleMinY;
        int sampleMinZ = context.sampleMinZ;
        int sampleCountX = context.sampleCountX;
        int sampleCountY = context.sampleCountY;
        int sampleCountZ = context.sampleCountZ;

        for (int z = 0; z < sampleCountZ; z++) {
            for (int y = 0; y < sampleCountY; y++) {
                for (int x = 0; x < sampleCountX; x++) {
                    int srcX = x + sampleMinX;
                    int srcY = y + sampleMinY;
                    int srcZ = z + sampleMinZ;
                    int srcBlockX = blendConfig.getBlockFromSample(srcX);
                    int srcBlockY = blendConfig.getBlockFromSample(srcY);
                    int srcBlockZ = blendConfig.getBlockFromSample(srcZ);
                    int blockX = ColorGather.getRandomSamplePosition(srcBlockX, blendConfig.sampleSizeLog2, 1664525);
                    int blockY = ColorGather.getRandomSamplePosition(srcBlockY, blendConfig.sampleSizeLog2, 214013);
                    int blockZ = ColorGather.getRandomSamplePosition(srcBlockZ, blendConfig.sampleSizeLog2, 16807);
                    int color = getColor(source, resolver, blockX, blockY, blockZ);
                    int dstIndex = Array3i.getArrayIndex(sampleCountX, sampleCountY, x, y, z);
                    context.setColorSample(color, dstIndex);
                }
            }
        }
    }

}