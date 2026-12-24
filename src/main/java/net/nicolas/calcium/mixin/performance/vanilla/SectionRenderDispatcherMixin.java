package net.nicolas.calcium.mixin.performance.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.nicolas.calcium.core.client.performance.SectionSliceHolder;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SectionRenderDispatcher.class)
public abstract class SectionRenderDispatcherMixin {

    @WrapMethod(method = "getRenderSectionSlice")
    private SectionRenderDispatcher.RenderSectionBufferSlice calcium$cacheSlice(SectionMesh mesh, ChunkSectionLayer layer, Operation<SectionRenderDispatcher.RenderSectionBufferSlice> original) {
        if (mesh.isEmpty(layer)) {
            return null;
        }

        if (!(mesh instanceof SectionSliceHolder holder)) {
            return original.call(mesh, layer);
        }

        SectionRenderDispatcher.RenderSectionBufferSlice[] slices = holder.calcium$getSlices();
        SectionRenderDispatcher.RenderSectionBufferSlice slice = slices[layer.ordinal()];

        if (slice == null) {
            slice = original.call(mesh, layer);
            slices[layer.ordinal()] = slice;
        }

        return slice;
    }

}