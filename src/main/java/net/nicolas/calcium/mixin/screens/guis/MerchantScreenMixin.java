package net.nicolas.calcium.mixin.screens.guis;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.nicolas.calcium.screen.TradeSelectionAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> implements TradeSelectionAccess {

    @Shadow private int selectedOfferIndex;
    @Shadow private boolean hasSelectedTrade;

    public MerchantScreenMixin(MerchantMenu handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override public int calcium$getShopItem() {
        return this.selectedOfferIndex;
    }

    @Override public boolean calcium$hasSelectedTrade() {
        return this.hasSelectedTrade;
    }

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;<init>(Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;II)V"), index = 3)
    private static int calcium$modifyScreenSize(int imageWidth) {
        return 280;
    }

    @Redirect(method = "extractBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void calcium$redirectErrorTexture(GuiGraphicsExtractor instance, GuiPipeline pipeline, Identifier texture, int x, int y, int width, int height) {
        if (texture.getPath().contains("out_of_stock")) {
            instance.blitSprite(pipeline, texture, this.leftPos + 185, this.topPos + 41, width, height);
        } else {
            instance.blitSprite(pipeline, texture, x, y, width, height);
        }
    }

    @ModifyArg(method = "extractContents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/MerchantScreen;extractProgressBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"), index = 1)
    private int calcium$modifyExpBarX(int x) {
        return x + 5;
    }

    @ModifyArg(method = "extractContents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/MerchantScreen;extractProgressBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"), index = 2)
    private int calcium$modifyExpBarY(int y) {
        return y - 1;
    }

    @ModifyArg(method = "extractProgressBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"), index = 5)
    private int calcium$modifyExpBarBackgroundHeight(int height) {
        return 6;
    }

    @ModifyArgs(method = {"createScrollableLayout", "repositionElements"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ScrollableLayout;setPosition(II)V"))
    private void calcium$modifyTradeListPosition(Args args) {
        args.set(0, this.leftPos + 8);
        args.set(1, this.topPos + 8);
    }

    @ModifyArg(method = "createScrollableLayout", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ScrollableLayout;<init>(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/layouts/Layout;ILnet/minecraft/client/gui/components/AbstractScrollArea$ScrollbarSettings;ILnet/minecraft/client/gui/components/ScrollableLayout$ReserveStrategy;Lnet/minecraft/client/gui/narration/GroupNarration;)V"), index = 4)
    private int calcium$modifyScrollbarSpacing(int spacing) {
        return 4;
    }


    @ModifyConstant(method = "createScrollableLayout", constant = @Constant(intValue = 139))
    private int calcium$fitLastTradeButton(int height) {
        return 150;
    }

}