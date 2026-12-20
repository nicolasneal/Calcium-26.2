package net.nicolas.calcium.mixin.client.renderers;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.object.boat.RaftModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RaftRenderer;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.block.Block;
import net.nicolas.calcium.event.BoatChestConversion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoatRenderer.class)
public abstract class AbstractBoatRendererMixin {

    @Unique private static final RenderStateDataKey<BlockModelRenderState> CHEST_MODEL = RenderStateDataKey.create(() -> "calcium:boat_chest");
    @Unique private static final BlockDisplayContext CHEST_DISPLAY_CONTEXT = BlockDisplayContext.create();

    @Unique private BlockModelResolver calcium$blockModelResolver;
    @Unique private EntityModel<BoatRenderState> calcium$plainModel;
    @Unique private Identifier calcium$plainTexture;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void calcium$bakePlainBoat(EntityRendererProvider.Context context, Identifier texture, CallbackInfo ci) {
        this.calcium$blockModelResolver = context.getBlockModelResolver();
        if (!texture.getPath().contains("/chest_boat/")) {
            return;
        }
        this.calcium$plainTexture = texture.withPath(path -> path.replace("/chest_boat/", "/boat/"));
        ModelLayerLocation layer = new ModelLayerLocation(this.calcium$plainTexture.withPath(path -> path.replace("textures/entity/", "").replace(".png", "")), "main");
        this.calcium$plainModel = (Object) this instanceof RaftRenderer ? new RaftModel(context.bakeLayer(layer)) : new BoatModel(context.bakeLayer(layer));
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;Lnet/minecraft/client/renderer/entity/state/BoatRenderState;F)V", at = @At("TAIL"))
    private void calcium$extractChest(AbstractBoat entity, BoatRenderState state, float partialTicks, CallbackInfo ci) {
        Block chest = this.calcium$plainModel == null ? null : entity.getAttached(BoatChestConversion.BOAT_CHEST);
        if (chest == null) {
            state.setData(CHEST_MODEL, null);
            return;
        }
        BlockModelRenderState model = new BlockModelRenderState();
        this.calcium$blockModelResolver.update(model, chest.defaultBlockState(), CHEST_DISPLAY_CONTEXT);
        state.setData(CHEST_MODEL, model);
    }

    @ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/AbstractBoatRenderer;model()Lnet/minecraft/client/model/EntityModel;"))
    private EntityModel<BoatRenderState> calcium$usePlainModel(EntityModel<BoatRenderState> original, BoatRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        return state.getData(CHEST_MODEL) == null ? original : this.calcium$plainModel;
    }

    @ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/AbstractBoatRenderer;texture:Lnet/minecraft/resources/Identifier;"))
    private Identifier calcium$usePlainTexture(Identifier original, BoatRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        return state.getData(CHEST_MODEL) == null ? original : this.calcium$plainTexture;
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/AbstractBoatRenderer;submitTypeAdditions(Lnet/minecraft/client/renderer/entity/state/BoatRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V", shift = At.Shift.AFTER))
    private void calcium$submitChest(BoatRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
        BlockModelRenderState chest = state.getData(CHEST_MODEL);
        if (chest == null) {
            return;
        }
        float floor = (Object) this instanceof RaftRenderer ? -2.1F : 3.0F;
        poseStack.pushPose();
        poseStack.translate(-0.5F, floor / 16.0F, 0.0F);
        poseStack.scale(12.0F / 14.0F, 12.0F / 14.0F, 12.0F / 14.0F);
        poseStack.rotateDegrees(Axis.ZP, 180.0F);
        poseStack.rotateDegrees(Axis.YP, 90.0F);
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        chest.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }

}