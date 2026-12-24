package net.nicolas.calcium.core.client.performance;

import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;

public interface SectionSliceHolder {

    SectionRenderDispatcher.RenderSectionBufferSlice[] calcium$getSlices();

}