package net.nicolas.calcium.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {

    @ModifyExpressionValue(method = "keyPress", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;isSelection()Z"))
    private boolean calcium$keepMouseModeOnSpace(boolean isSelection, long handle, int action, KeyEvent event) {
        return isSelection && !(event.key() == InputConstants.KEY_SPACE && Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?>);
    }

}