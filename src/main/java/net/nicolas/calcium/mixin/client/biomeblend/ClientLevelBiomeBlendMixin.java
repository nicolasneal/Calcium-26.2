package net.nicolas.calcium.mixin.client.biomeblend;

import net.nicolas.calcium.core.client.biomeblend.ColorConfig;
import net.nicolas.calcium.core.client.biomeblend.ColorSource;
import net.nicolas.calcium.core.client.biomeblend.cache.LocalCache;
import net.nicolas.calcium.core.client.biomeblend.cache.Slice;
import net.nicolas.calcium.core.client.biomeblend.util.Util;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.client.color.block.BlockTintCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientLevel.class, priority = 500)
public abstract class ClientLevelBiomeBlendMixin {
    @Shadow private Object2ObjectArrayMap<ColorResolver, BlockTintCache> tintCaches;

    @Unique
    private ThreadLocal<LocalCache> calcium$threadLocalCache;
    @Unique
    private ReentrantLock calcium$initLock;
    @Unique
    private volatile ColorSource calcium$colorSource;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void calcium$onInit(CallbackInfo ci) {
        this.calcium$initLock = new ReentrantLock();
        this.calcium$threadLocalCache = ThreadLocal.withInitial(LocalCache::new);
    }

    @Inject(method = "clearTintCaches", at = @At("HEAD"))
    public void calcium$onClearTintCaches(CallbackInfo ci) {
        ColorSource colorSource = this.calcium$colorSource;
        if (colorSource != null) {
            colorSource.destroy();
        }

        this.calcium$colorSource = null;
    }

    @Inject(method = "onChunkLoaded", at = @At("HEAD"))
    public void calcium$onOnChunkLoaded(ChunkPos chunkPos, CallbackInfo ci) {
        ColorSource colorSource = this.calcium$colorSource;
        if (colorSource != null) {
            int chunkX = chunkPos.x();
            int chunkZ = chunkPos.z();
            colorSource.invalidateChunk(chunkX, chunkZ);
        }
    }

    @Unique
    private ColorSource calcium$getColorSource() {
        ColorSource result = this.calcium$colorSource;
        if (result == null) {
            this.calcium$initLock.lock();
            result = this.calcium$colorSource;
            if (result == null) {
                ColorConfig config = ColorConfig.getCurrentConfig();
                result = new ColorSource(config, (ClientLevel) (Object) this);
                this.calcium$colorSource = result;
            }

            this.calcium$initLock.unlock();
        }

        return result;
    }

    @Overwrite
    public int getBlockTint(BlockPos colorPos, ColorResolver colorResolver) {
        int blockX = colorPos.getX();
        int blockY = colorPos.getY();
        int blockZ = colorPos.getZ();
        int chunkX = Util.blockToChunk(blockX);
        int chunkY = Util.blockToChunk(blockY);
        int chunkZ = Util.blockToChunk(blockZ);
        int localX = Util.getBlockInChunk(blockX);
        int localY = Util.getBlockInChunk(blockY);
        int localZ = Util.getBlockInChunk(blockZ);
        LocalCache localCache = this.calcium$threadLocalCache.get();
        int colorType = localCache.getColorType(colorResolver);
        Slice slice = localCache.getSlice(chunkX, chunkY, chunkZ, colorType);
        if (slice == null) {
            ColorSource colorSource = this.calcium$getColorSource();
            slice = colorSource.getSlice(chunkX, chunkY, chunkZ, colorType);
            if (slice == null) {
                slice = colorSource.genSlice(chunkX, chunkY, chunkZ, colorType, colorResolver);
                if (Util.RUNTIME_FALSE) {
                    BlockTintCache unused = this.tintCaches.get(colorResolver);
                }
            }

            localCache.putSlice(colorSource, slice, colorType, colorResolver);
        }

        return slice.getColor(localX, localY, localZ);
    }

}
