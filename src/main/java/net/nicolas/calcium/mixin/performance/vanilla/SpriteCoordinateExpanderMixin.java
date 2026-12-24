package net.nicolas.calcium.mixin.performance.vanilla;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SpriteCoordinateExpander;
import net.minecraft.client.renderer.texture.UvMapping;
import net.nicolas.calcium.core.client.performance.EntityVertexWriter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SpriteCoordinateExpander.class)
public abstract class SpriteCoordinateExpanderMixin implements EntityVertexWriter {

    @Shadow @Final private VertexConsumer delegate;
    @Shadow @Final private UvMapping mapping;

    @Override public long calcium$reserveEntityVertices(int count) {
        return this.delegate instanceof EntityVertexWriter writer && writer.calcium$getUvMapping() == null ? writer.calcium$reserveEntityVertices(count) : 0L;
    }

    @Override public UvMapping calcium$getUvMapping() {
        return this.mapping;
    }

}