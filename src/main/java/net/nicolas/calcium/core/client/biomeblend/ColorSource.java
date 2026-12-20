package net.nicolas.calcium.core.client.biomeblend;

import net.nicolas.calcium.core.client.biomeblend.cache.Slice;
import net.nicolas.calcium.core.client.biomeblend.cache.SliceCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ColorResolver;

public final class ColorSource {
    private final ColorConfig config;
    private final ClientLevel parent;
    private final SliceCache resultCache;
    private final SliceCache sourceCache;

    public ColorSource(ColorConfig config, ClientLevel parent) {
        this.config = config;
        this.parent = parent;
        this.resultCache = new SliceCache(config, config.getResultConfig(), 512, 1024);
        this.sourceCache = new SliceCache(config, config.getSourceConfig(), 512, 0);
    }

    public Slice getSlice(int sliceX, int sliceY, int sliceZ, int colorType) {
        return this.resultCache.getSlice(sliceX, sliceY, sliceZ, colorType, false, false);
    }

    public Slice genSlice(int chunkX, int chunkY, int chunkZ, int colorType, ColorResolver colorResolver) {
        long ticket = this.resultCache.getGenTick();
        ColorGenContext context = ColorGen.gatherColors(this.parent, colorResolver, colorType, this.config, this.sourceCache, chunkX, chunkY, chunkZ);
        boolean isSolid = context.isSolid();
        Slice result = this.resultCache.newSlice(chunkX, chunkY, chunkZ, colorType, isSolid);
        if (isSolid) {
            result.solidColor = context.getSingleColor();
        } else {
            ColorGen.blendColors(context, result.blockColors, 0, 0, 0, 16, 16);
        }

        result = this.resultCache.putSlice(result, ticket);
        ColorGen.endChunkGen(context);
        return result;
    }

    public void releaseSlice(Slice slice) {
        if (slice != null && this.resultCache.ownsSlice(slice)) {
            this.resultCache.releaseSlice(slice);
        }
    }

    public void invalidateChunk(int chunkX, int chunkZ) {
        this.sourceCache.invalidateChunk(chunkX, chunkZ, true, false);
        this.resultCache.invalidateChunk(chunkX, chunkZ, true, true);
    }

    public void destroy() {
        this.sourceCache.destroy();
        this.resultCache.destroy();
    }

}
