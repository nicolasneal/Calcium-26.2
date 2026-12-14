package net.nicolas.calcium.mixin.screens.guis;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
public abstract class AbstractSignEditScreenMixin extends Screen {

    protected AbstractSignEditScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", shift = At.Shift.AFTER))
    private void calcium$drawBackgroundTexture(GuiGraphicsExtractor graphics, CallbackInfo ci) {

        int bgWidth;
        int bgHeight;
        Identifier backgroundTexture;

        if ((Object) this instanceof HangingSignEditScreen) {
            bgWidth = 110;
            bgHeight = 86;
            backgroundTexture = Identifier.withDefaultNamespace("textures/gui/container/hanging_sign.png");
        }
        else {
            bgWidth = 122;
            bgHeight = 74;
            backgroundTexture = Identifier.withDefaultNamespace("textures/gui/container/sign.png");
        }

        int x = (this.width - bgWidth) / 2;
        int y = (this.height - bgHeight) / 2;

        graphics.blit(GuiPipeline.TEXTURED, backgroundTexture, x, y, 0.0F, 0.0F, bgWidth, bgHeight, 128, 128);

    }

    @Redirect(method = "repositionElements", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractSignEditScreen;getSignTextYOffset()I"))
    private int calcium$modifySignTextPosition(AbstractSignEditScreen instance) {
        return instance instanceof HangingSignEditScreen ? 1 : 2;
    }

    @Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToFooter(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"))
    private LayoutElement calcium$preventDoneButton(HeaderAndFooterLayout layout, LayoutElement element) {
        return element;
    }

}