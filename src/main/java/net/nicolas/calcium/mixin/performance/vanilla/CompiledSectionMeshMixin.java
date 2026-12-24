package net.nicolas.calcium.mixin.performance.vanilla;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.CompiledSectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.nicolas.calcium.core.client.performance.SectionSliceHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CompiledSectionMesh.class)
public abstract class CompiledSectionMeshMixin implements SectionSliceHolder {

    @Unique private final SectionRenderDispatcher.RenderSectionBufferSlice[] calcium$slices = new SectionRenderDispatcher.RenderSectionBufferSlice[ChunkSectionLayer.values().length];

    @Override public SectionRenderDispatcher.RenderSectionBufferSlice[] calcium$getSlices() {
        return this.calcium$slices;
    }

}