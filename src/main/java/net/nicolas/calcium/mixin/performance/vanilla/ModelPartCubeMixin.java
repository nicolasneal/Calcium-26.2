package net.nicolas.calcium.mixin.performance.vanilla;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.util.ARGB;
import net.nicolas.calcium.core.client.performance.EntityVertexWriter;
import org.joml.Math;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.Cube.class)
public abstract class ModelPartCubeMixin {

    @Shadow @Final public ModelPart.Polygon[] polygons;

    @Inject(method = "compile", at = @At("HEAD"), cancellable = true)
    private void calcium$writeDirectly(PoseStack.Pose pose, VertexConsumer consumer, int lightCoords, int overlayCoords, int color, CallbackInfo ci) {
        if (!(consumer instanceof EntityVertexWriter writer)) {
            return;
        }

        int count = 0;

        for (ModelPart.Polygon polygon : this.polygons) {
            count += polygon.vertices().length;
        }

        long pointer = count == 0 ? 0L : writer.calcium$reserveEntityVertices(count);

        if (pointer == 0L) {
            return;
        }

        UvMapping mapping = writer.calcium$getUvMapping();
        Vector3f normal = new Vector3f();
        Matrix4f matrix = pose.pose();
        float m00 = matrix.m00();
        float m01 = matrix.m01();
        float m02 = matrix.m02();
        float m10 = matrix.m10();
        float m11 = matrix.m11();
        float m12 = matrix.m12();
        float m20 = matrix.m20();
        float m21 = matrix.m21();
        float m22 = matrix.m22();
        float m30 = matrix.m30();
        float m31 = matrix.m31();
        float m32 = matrix.m32();
        int abgr = ARGB.toABGR(color);

        for (ModelPart.Polygon polygon : this.polygons) {
            pose.transformNormal(polygon.normal(), normal);
            int packedNormal = calcium$pack(normal.x()) | calcium$pack(normal.y()) << 8 | calcium$pack(normal.z()) << 16;

            for (ModelPart.Vertex vertex : polygon.vertices()) {
                float x = vertex.worldX();
                float y = vertex.worldY();
                float z = vertex.worldZ();
                MemoryUtil.memPutFloat(pointer, Math.fma(m00, x, Math.fma(m10, y, Math.fma(m20, z, m30))));
                MemoryUtil.memPutFloat(pointer + 4L, Math.fma(m01, x, Math.fma(m11, y, Math.fma(m21, z, m31))));
                MemoryUtil.memPutFloat(pointer + 8L, Math.fma(m02, x, Math.fma(m12, y, Math.fma(m22, z, m32))));
                MemoryUtil.memPutInt(pointer + 12L, abgr);
                MemoryUtil.memPutFloat(pointer + 16L, mapping == null ? vertex.u() : mapping.getU(vertex.u()));
                MemoryUtil.memPutFloat(pointer + 20L, mapping == null ? vertex.v() : mapping.getV(vertex.v()));
                MemoryUtil.memPutInt(pointer + 24L, overlayCoords);
                MemoryUtil.memPutInt(pointer + 28L, lightCoords);
                MemoryUtil.memPutInt(pointer + 32L, packedNormal);
                pointer += EntityVertexWriter.VERTEX_SIZE;
            }
        }

        ci.cancel();
    }

    @Unique private static int calcium$pack(float component) {
        return (int) (java.lang.Math.clamp(component, -1.0F, 1.0F) * 127.0F) & 0xFF;
    }

}