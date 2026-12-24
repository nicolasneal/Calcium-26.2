package net.nicolas.calcium.core.client.performance;

import net.minecraft.client.renderer.texture.UvMapping;

public interface EntityVertexWriter {

    int VERTEX_SIZE = 36;

    long calcium$reserveEntityVertices(int count);

    default UvMapping calcium$getUvMapping() {
        return null;
    }

}