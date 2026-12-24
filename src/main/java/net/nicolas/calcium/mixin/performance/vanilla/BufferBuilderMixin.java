package net.nicolas.calcium.mixin.performance.vanilla;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.nicolas.calcium.core.client.performance.EntityVertexWriter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BufferBuilder.class)
public abstract class BufferBuilderMixin implements EntityVertexWriter {

    @Shadow @Final private static int MAX_VERTEX_COUNT;
    @Shadow @Final private static boolean IS_LITTLE_ENDIAN;

    @Shadow @Final private ByteBufferBuilder buffer;
    @Shadow @Final private PrimitiveTopology primitiveTopology;
    @Shadow @Final private boolean entityFormat;
    @Shadow @Final private int vertexSize;
    @Shadow private long vertexPointer;
    @Shadow private int vertices;

    @Shadow protected abstract void ensureBuilding();

    @Shadow protected abstract void endLastVertex();

    @Override public long calcium$reserveEntityVertices(int count) {
        if (!this.entityFormat || !IS_LITTLE_ENDIAN || this.vertexSize != VERTEX_SIZE || this.primitiveTopology == PrimitiveTopology.LINES || this.vertices + count > MAX_VERTEX_COUNT) {
            return 0L;
        }

        this.ensureBuilding();
        this.endLastVertex();
        long pointer = this.buffer.reserve(VERTEX_SIZE * count);
        this.vertices += count;
        this.vertexPointer = pointer + (long) VERTEX_SIZE * (count - 1);
        return pointer;
    }

}