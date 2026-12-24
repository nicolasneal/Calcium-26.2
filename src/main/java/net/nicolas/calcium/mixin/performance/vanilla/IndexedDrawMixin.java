package net.nicolas.calcium.mixin.performance.vanilla;

import net.minecraft.client.renderer.DynamicGpuData;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;

@Mixin(DynamicGpuData.IndexedDraw.class)
public abstract class IndexedDrawMixin {

    @Unique private static final int SIZE = 20;

    @Shadow @Final private int indexCount;
    @Shadow @Final private int instanceCount;
    @Shadow @Final private int firstIndex;
    @Shadow @Final private int baseVertex;
    @Shadow @Final private int baseInstance;

    @Overwrite
    public void write(ByteBuffer buffer) {
        if (buffer.remaining() < SIZE) {
            throw new BufferOverflowException();
        }

        long pointer = MemoryUtil.memAddress(buffer);
        MemoryUtil.memPutInt(pointer, this.indexCount);
        MemoryUtil.memPutInt(pointer + 4L, this.instanceCount);
        MemoryUtil.memPutInt(pointer + 8L, this.firstIndex);
        MemoryUtil.memPutInt(pointer + 12L, this.baseVertex);
        MemoryUtil.memPutInt(pointer + 16L, this.baseInstance);
        buffer.position(buffer.position() + SIZE);
    }

}