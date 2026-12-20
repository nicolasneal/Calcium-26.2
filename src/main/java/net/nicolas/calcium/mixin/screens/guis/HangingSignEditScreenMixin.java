package net.nicolas.calcium.mixin.screens.guis;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HangingSignEditScreen.class)
public abstract class HangingSignEditScreenMixin {

    @Inject(method = "extractSignBackground", at = @At("HEAD"))
    private void calcium$lowerHangingSign(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        graphics.pose().translate(0.0F, 30.0F);
    }

    @ModifyConstant(method = "extractSignBackground", constant = @Constant(floatValue = 4.5F))
    private float calcium$fixHangingSignScale(float constant) {
        return 6.0F;
    }

}