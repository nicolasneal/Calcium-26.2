package net.nicolas.calcium.mixin.screens.guis;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.LoomMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(LoomScreen.class)
public abstract class LoomScreenMixin extends AbstractContainerScreen<LoomMenu> {

    public LoomScreenMixin(LoomMenu handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @ModifyArgs(method = {"createScrollableLayout", "repositionElements"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ScrollableLayout;setPosition(II)V"))
    private void calcium$modifyPatternListPosition(Args args) {
        args.set(0, this.leftPos + 58);
        args.set(1, this.topPos + 15);
    }

    @ModifyArg(method = "createScrollableLayout", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ScrollableLayout;<init>(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/layouts/Layout;ILnet/minecraft/client/gui/components/AbstractScrollArea$ScrollbarSettings;ILnet/minecraft/client/gui/components/ScrollableLayout$ReserveStrategy;Lnet/minecraft/client/gui/narration/GroupNarration;)V"), index = 4)
    private int calcium$modifyScrollbarSpacing(int spacing) {
        return 4;
    }

    @ModifyConstant(method = "extractBackground", constant = @Constant(intValue = 141))
    private int calcium$modifyResultPreviewX(int constant) {
        return 142;
    }

    @ModifyConstant(method = "extractBackground", constant = @Constant(intValue = 8))
    private int calcium$modifyResultPreviewY(int constant) {
        return 9;
    }

}