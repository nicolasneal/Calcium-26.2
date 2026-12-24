package net.nicolas.calcium.mixin.accessors;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemFrameRenderState.class)
public interface ItemFrameRenderStateAccessor {

    @Accessor("frameModel")
    @Mutable void calcium$setFrameModel(BlockModelRenderState frameModel);

}