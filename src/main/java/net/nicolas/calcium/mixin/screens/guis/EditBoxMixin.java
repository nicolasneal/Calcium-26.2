package net.nicolas.calcium.mixin.screens.guis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.nicolas.calcium.screen.SignLineAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {

    @Unique private static final float HANGING_SIGN_TEXT_SCALE = 1.33F;

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void calcium$enlargeHangingSignText(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (calcium$isHangingSignLine()) {
            float centerX = graphics.guiWidth() / 2.0F;
            float centerY = graphics.guiHeight() / 2.0F;
            graphics.pose().pushMatrix();
            graphics.pose().translate(centerX, centerY);
            graphics.pose().scale(HANGING_SIGN_TEXT_SCALE, HANGING_SIGN_TEXT_SCALE);
            graphics.pose().translate(-centerX, -centerY);
        }
    }

    @Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
    private void calcium$restoreHangingSignText(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (calcium$isHangingSignLine()) {
            graphics.pose().popMatrix();
        }
    }

    @Unique
    private boolean calcium$isHangingSignLine() {
        return (Object) this instanceof SignLineAccess && Minecraft.getInstance().gui.screen() instanceof HangingSignEditScreen;
    }

}