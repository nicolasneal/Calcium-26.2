package net.nicolas.calcium.mixin.screens.guis;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmithingMenu;
import net.nicolas.calcium.screen.BigResultSlot;
import net.nicolas.calcium.screen.TooltipSlot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin extends AbstractWidget {

    @Unique private static final int RESULT_SLOT_SIZE = 24;
    @Unique private static final int RESULT_SLOT_OFFSET = 3;
    @Unique private static final int HIGHLIGHT_SIZE = 32;

    @Shadow @Final private Slot slot;
    @Shadow @Final protected Minecraft minecraft;
    @Unique private boolean calcium$bigResultSlot;

    protected SlotWidgetMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void calcium$enlargeResultSlot(CallbackInfo ci) {
        this.calcium$bigResultSlot = this.slot instanceof BigResultSlot && !(this.minecraft.player.containerMenu instanceof InventoryMenu);
        if (this.calcium$bigResultSlot) {
            this.setX(this.getX() - RESULT_SLOT_OFFSET);
            this.setY(this.getY() - RESULT_SLOT_OFFSET);
            this.setSize(RESULT_SLOT_SIZE, RESULT_SLOT_SIZE);
        }
    }

    @ModifyArg(method = "updateX", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;setX(I)V"))
    private int calcium$keepResultSlotOffset(int x) {
        return this.calcium$bigResultSlot ? x - RESULT_SLOT_OFFSET : x;
    }

    @ModifyVariable(method = "extractWidgetRenderState", at = @At("STORE"), ordinal = 0)
    private int calcium$centerResultItemX(int x) {
        return this.calcium$bigResultSlot ? x + RESULT_SLOT_OFFSET : x;
    }

    @ModifyVariable(method = "extractWidgetRenderState", at = @At("STORE"), ordinal = 1)
    private int calcium$centerResultItemY(int y) {
        return this.calcium$bigResultSlot ? y + RESULT_SLOT_OFFSET : y;
    }

    @ModifyArgs(method = "extractSlotHighlight", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void calcium$enlargeResultHighlight(Args args) {
        if (this.calcium$bigResultSlot) {
            args.set(2, this.getX() - 4);
            args.set(3, this.getY() - 4);
            args.set(4, HIGHLIGHT_SIZE);
            args.set(5, HIGHLIGHT_SIZE);
        }
    }

    @ModifyExpressionValue(method = "updateTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget$TooltipProvider;forSlot(Lnet/minecraft/world/inventory/Slot;)Lnet/minecraft/client/gui/components/Tooltip;"))
    private Tooltip calcium$addEmptySlotHint(Tooltip original) {
        if (this.slot.hasItem()) {
            return original;
        }

        Screen screen = this.minecraft.gui.screen();
        if (screen instanceof SmithingScreen && this.slot.index == SmithingMenu.BASE_SLOT) {
            return Tooltip.create(Component.translatable("tooltip.calcium.smithing_table_gear"));
        }
        if (screen instanceof SmithingScreen && this.slot.index == SmithingMenu.ADDITIONAL_SLOT) {
            return Tooltip.create(Component.translatable("tooltip.calcium.smithing_table_material"));
        }
        if (original != null) {
            return original;
        }
        if (this.slot instanceof TooltipSlot tooltipSlot && tooltipSlot.getTooltip() != null) {
            return Tooltip.create(tooltipSlot.getTooltip());
        }
        return null;
    }

}