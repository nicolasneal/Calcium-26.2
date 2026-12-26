package net.nicolas.calcium.mixin.client.biomeblend;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.caffeinemc.mods.sodium.client.world.biome.LevelBiomeSlice;
import net.caffeinemc.mods.sodium.client.world.biome.LevelColorCache;
import net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext;
import net.minecraft.world.level.ColorResolver;
import net.nicolas.calcium.core.client.biomeblend.ColorConfig;
import net.nicolas.calcium.core.client.biomeblend.sodium.SodiumColorGen;
import net.nicolas.calcium.core.client.biomeblend.sodium.SodiumConfig;
import net.nicolas.calcium.core.client.biomeblend.util.Array3i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(LevelColorCache.class)
public abstract class SodiumLevelColorCacheMixin {

    @Unique private static final int MARGIN = 2;
    @Unique private static final int SLICE_SIZE = 16 + 2 * MARGIN;
    @Shadow(remap = false) private LevelBiomeSlice biomeData;
    @Unique private int calcium$baseX;
    @Unique private int calcium$baseY;
    @Unique private int calcium$baseZ;
    @Unique private Reference2ReferenceOpenHashMap<ColorResolver, int[]> calcium$colors;
    @Unique private ColorResolver calcium$lastResolver;
    @Unique private int[] calcium$lastColors;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void calcium$onInit(CallbackInfo ci) {
        this.calcium$colors = new Reference2ReferenceOpenHashMap<>(3);
    }

    @Inject(method = "update", at = @At("TAIL"), remap = false)
    private void calcium$onUpdate(ChunkRenderContext context, CallbackInfo ci) {
        this.calcium$baseX = context.getOrigin().minBlockX();
        this.calcium$baseY = context.getOrigin().minBlockY();
        this.calcium$baseZ = context.getOrigin().minBlockZ();
        for (int[] colors : this.calcium$colors.values()) {
            calcium$invalidate(colors);
        }
    }

    @Overwrite(remap = false)
    public int getColor(ColorResolver resolver, int blockX, int blockY, int blockZ) {
        int minX = this.calcium$baseX - MARGIN;
        int minY = this.calcium$baseY - MARGIN;
        int minZ = this.calcium$baseZ - MARGIN;
        int maxX = minX + SLICE_SIZE;
        int maxY = minY + SLICE_SIZE;
        int maxZ = minZ + SLICE_SIZE;
        int clampedX = Math.clamp(blockX, minX, maxX - 1);
        int clampedY = Math.clamp(blockY, minY, maxY - 1);
        int clampedZ = Math.clamp(blockZ, minZ, maxZ - 1);
        int relX = clampedX - minX;
        int relY = clampedY - minY;
        int relZ = clampedZ - minZ;
        if (resolver != this.calcium$lastResolver) {
            this.calcium$lastColors = this.calcium$colors.computeIfAbsent(resolver, key -> new int[SLICE_SIZE * SLICE_SIZE * SLICE_SIZE]);
            this.calcium$lastResolver = resolver;
        }

        int[] colors = this.calcium$lastColors;

        if (!calcium$isValid(colors)) {
            ColorConfig config = SodiumConfig.getCurrentConfig();
            SodiumColorGen.genColors(this.biomeData, resolver, config, minX, minY, minZ, SLICE_SIZE, SLICE_SIZE, SLICE_SIZE, colors, 0, 0, 0, SLICE_SIZE, SLICE_SIZE);
        }

        int index = Array3i.getArrayIndex(SLICE_SIZE, SLICE_SIZE, relX, relY, relZ);
        return colors[index];
    }

    @Unique private static boolean calcium$isValid(int[] colors) {
        return colors[0] != 0;
    }

    @Unique private static void calcium$invalidate(int[] colors) {
        colors[0] = 0;
    }

}