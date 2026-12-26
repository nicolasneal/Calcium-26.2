package net.nicolas.calcium.core.client.biomeblend.sodium;

import net.caffeinemc.mods.sodium.client.world.biome.LevelBiomeSlice;
import net.minecraft.world.level.ColorResolver;
import net.nicolas.calcium.core.client.biomeblend.ColorConfig;
import net.nicolas.calcium.core.client.biomeblend.ColorGen;
import net.nicolas.calcium.core.client.biomeblend.ColorGenContext;

public final class SodiumColorGen {

    private static final ThreadLocal<ColorGenContext> THREAD_LOCAL_CONTEXT = new ThreadLocal<>();

    private SodiumColorGen() {}

    private static ColorGenContext acquireContext(ColorConfig config) {
        ColorGenContext result = THREAD_LOCAL_CONTEXT.get();
        if (result == null || result.blendConfig != config) {
            result = new ColorGenContext(config);
        }

        return result;
    }

    public static void endChunkGen(ColorGenContext context) {
        THREAD_LOCAL_CONTEXT.set(context);
    }

    public static ColorGenContext gatherColors(
        LevelBiomeSlice source,
        ColorResolver resolver,
        ColorConfig config,
        int blockMinX,
        int blockMinY,
        int blockMinZ,
        int blockDimX,
        int blockDimY,
        int blockDimZ
    ) {
        ColorGenContext context = acquireContext(config);
        context.initSource(blockMinX, blockMinY, blockMinZ, blockDimX, blockDimY, blockDimZ);
        SodiumColorGather.gatherColors(source, resolver, context);
        return context;
    }

    public static void genColors(
        LevelBiomeSlice source,
        ColorResolver resolver,
        ColorConfig config,
        int blockMinX,
        int blockMinY,
        int blockMinZ,
        int blockDimX,
        int blockDimY,
        int blockDimZ,
        int[] output,
        int outputMinX,
        int outputMinY,
        int outputMinZ,
        int outputArrayDimX,
        int outputArrayDimY
    ) {
        ColorGenContext context = gatherColors(source, resolver, config, blockMinX, blockMinY, blockMinZ, blockDimX, blockDimY, blockDimZ);
        ColorGen.blendColors(context, output, outputMinX, outputMinY, outputMinZ, outputArrayDimX, outputArrayDimY);
        endChunkGen(context);
    }

}