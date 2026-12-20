package net.nicolas.calcium.mixin.client.biomeblend;

import net.nicolas.calcium.core.client.biomeblend.ColorConfig;
import net.nicolas.calcium.core.client.biomeblend.util.Array3i;
import net.nicolas.calcium.core.client.biomeblend.sodium.SodiumColorGen;
import net.nicolas.calcium.core.client.biomeblend.sodium.SodiumConfig;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.caffeinemc.mods.sodium.client.world.biome.LevelBiomeSlice;
import net.caffeinemc.mods.sodium.client.world.biome.LevelColorCache;
import net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext;
import net.minecraft.world.level.ColorResolver;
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
public class SodiumLevelColorCacheMixin {
    private static final int MARGIN = 2;
    private static final int SLICE_SIZE = 20;
    @Shadow(remap = false)
    private LevelBiomeSlice biomeData;
    @Unique
    private int calcium$baseX;
    @Unique
    private int calcium$baseY;
    @Unique
    private int calcium$baseZ;
    @Unique
    private Reference2ReferenceOpenHashMap<ColorResolver, int[]> calcium$colors;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void calcium$onInit(CallbackInfo ci) {
        this.calcium$colors = new Reference2ReferenceOpenHashMap(3);
    }

    @Inject(method = "update", at = @At("TAIL"), remap = false)
    private void calcium$onUpdate(ChunkRenderContext context, CallbackInfo ci) {
        this.calcium$baseX = context.getOrigin().minBlockX();
        this.calcium$baseY = context.getOrigin().minBlockY();
        this.calcium$baseZ = context.getOrigin().minBlockZ();
        ObjectIterator var3 = this.calcium$colors.values().iterator();

        while (var3.hasNext()) {
            int[] colors = (int[])var3.next();
            calcium$invalidate(colors);
        }
    }

    @Overwrite(remap = false)
    public int getColor(ColorResolver resolver, int blockX, int blockY, int blockZ) {
        int minX = this.calcium$baseX - 2;
        int minY = this.calcium$baseY - 2;
        int minZ = this.calcium$baseZ - 2;
        int maxX = this.calcium$baseX + 16 + 2;
        int maxY = this.calcium$baseY + 16 + 2;
        int maxZ = this.calcium$baseZ + 16 + 2;
        int clampedX = Math.clamp(blockX, minX, maxX - 1);
        int clampedY = Math.clamp(blockY, minY, maxY - 1);
        int clampedZ = Math.clamp(blockZ, minZ, maxZ - 1);
        int relX = clampedX - minX;
        int relY = clampedY - minY;
        int relZ = clampedZ - minZ;
        int[] colors = (int[])this.calcium$colors.get(resolver);
        if (colors == null) {
            colors = new int[8000];
            this.calcium$colors.put(resolver, colors);
        }

        if (!calcium$isValid(colors)) {
            ColorConfig config = SodiumConfig.getCurrentConfig();
            SodiumColorGen.genColors(this.biomeData, resolver, config, minX, minY, minZ, 20, 20, 20, colors, 0, 0, 0, 20, 20);
        }

        int index = Array3i.getArrayIndex(20, 20, relX, relY, relZ);
        return colors[index];
    }

    @Unique
    private static boolean calcium$isValid(int[] colors) {
        return colors[0] != 0;
    }

    @Unique
    private static void calcium$invalidate(int[] colors) {
        colors[0] = 0;
    }

}
