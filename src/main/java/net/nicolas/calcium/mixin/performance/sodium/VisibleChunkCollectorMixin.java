package net.nicolas.calcium.mixin.performance.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.VisibleChunkCollector;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = VisibleChunkCollector.class, remap = false)
public abstract class VisibleChunkCollectorMixin {

    @Unique private RenderRegion calcium$region;
    @Unique private int calcium$regionX;
    @Unique private int calcium$regionY;
    @Unique private int calcium$regionZ;

    @WrapOperation(method = "visit", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/region/RenderRegionManager;getForChunk(III)Lnet/caffeinemc/mods/sodium/client/render/chunk/region/RenderRegion;"))
    private RenderRegion calcium$reuseRegion(RenderRegionManager regions, int x, int y, int z, Operation<RenderRegion> original) {
        int regionX = x >> RenderRegion.REGION_WIDTH_SH;
        int regionY = y >> RenderRegion.REGION_HEIGHT_SH;
        int regionZ = z >> RenderRegion.REGION_LENGTH_SH;

        if (this.calcium$region == null || regionX != this.calcium$regionX || regionY != this.calcium$regionY || regionZ != this.calcium$regionZ) {
            this.calcium$region = original.call(regions, x, y, z);
            this.calcium$regionX = regionX;
            this.calcium$regionY = regionY;
            this.calcium$regionZ = regionZ;
        }

        return this.calcium$region;
    }

}