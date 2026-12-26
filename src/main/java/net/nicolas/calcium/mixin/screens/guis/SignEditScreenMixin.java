package net.nicolas.calcium.mixin.screens.guis;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SignEditScreen.class)
public abstract class SignEditScreenMixin extends AbstractSignEditScreen {

    @Shadow @Final private Identifier texture;

    protected SignEditScreenMixin(SignBlockEntity blockEntity, SignTextSlot slot, boolean filtered) {
        super(blockEntity, slot, filtered);
    }

    @Inject(method = "extractSignBackground", at = @At("HEAD"), cancellable = true)
    private void calcium$replaceSignBackground(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(-48.0F, -24.0F);
        graphics.pose().scale(6.0F, 6.0F);
        graphics.blit(GuiPipeline.TEXTURED, this.texture, 0, 0, 0.0F, 0.0F, 16, 8, 16, 8);
        graphics.pose().popMatrix();
        ci.cancel();
    }

}