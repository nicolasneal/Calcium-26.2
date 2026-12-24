package net.nicolas.calcium.mixin.performance;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.nicolas.calcium.mixin.accessors.ItemFrameRenderStateAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemFrameRenderer.class)
public abstract class ItemFrameRendererMixin {

    @Unique private final BlockModelRenderState[] calcium$frameModels = new BlockModelRenderState[4];

    @WrapOperation(method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockModelResolver;updateForItemFrame(Lnet/minecraft/client/renderer/block/BlockModelRenderState;ZZ)V"))
    private void calcium$shareFrameModel(BlockModelResolver resolver, BlockModelRenderState frameModel, boolean glowing, boolean map, Operation<Void> original, @Local(argsOnly = true) ItemFrameRenderState state) {
        int index = (glowing ? 1 : 0) | (map ? 2 : 0);

        if (this.calcium$frameModels[index] == null) {
            original.call(resolver, frameModel, glowing, map);
            this.calcium$frameModels[index] = frameModel;
            return;
        }

        ((ItemFrameRenderStateAccessor) state).calcium$setFrameModel(this.calcium$frameModels[index]);
    }

}