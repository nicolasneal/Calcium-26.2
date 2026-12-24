package net.nicolas.calcium.mixin.screens.guis;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.nicolas.calcium.core.CalciumClient;
import net.nicolas.calcium.core.network.SortInventoryPayload;
import net.nicolas.calcium.screen.ExtraSlotsAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow @Final protected AbstractContainerMenu menu;

    @Shadow protected abstract void slotClicked(SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput);

    @Shadow protected abstract SlotWidget getHoveredSlot();

    @Shadow @Final protected Set<SlotWidget> quickCraftSlots;

    @Unique private final Set<Slot> calcium$dragSlots = new HashSet<>();

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void calcium$sortInventory(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        if (self instanceof CreativeModeInventoryScreen || self.isInputCaptured() || !CalciumClient.SORT_INVENTORY_KEY.matches(event) || event.repeat()) {
            return;
        }
        SlotWidget hovered = this.getHoveredSlot();
        ClientPlayNetworking.send(new SortInventoryPayload(this.menu.containerId, hovered == null ? -1 : hovered.slot().index));
        cir.setReturnValue(true);
    }

    @ModifyExpressionValue(method = {"keyPressed", "keyReleased"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;isSelection()Z"))
    private boolean calcium$ignoreSpaceSelection(boolean isSelection, KeyEvent event) {
        return isSelection && event.key() != InputConstants.KEY_SPACE;
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void calcium$resetDragSlots(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        this.calcium$dragSlots.clear();
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"))
    private void calcium$dragInteract(MouseButtonEvent event, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        ItemStack carried = this.menu.getCarried();
        SlotWidget slotWidget = this.getHoveredSlot();
        if (slotWidget == null || carried.isEmpty()) {
            return;
        }
        Slot slot = slotWidget.slot();
        boolean isBundle = carried.getItem() instanceof BundleItem;
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && isBundle && slot.hasItem()
            && !ItemStack.isSameItemSameComponents(slot.getItem(), carried) && this.calcium$dragSlots.add(slot)) {
            this.slotClicked(slotWidget, slot.index, 0, ContainerInput.PICKUP);
        } else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT && !slot.hasItem() && !isBundle && this.calcium$dragSlots.add(slot)) {
            Player player = Minecraft.getInstance().player;
            if (player != null && slot.container == ((ExtraSlotsAccess) player).calcium$getExtraSlots()) {
                this.slotClicked(slotWidget, slot.index, 1, ContainerInput.PICKUP);
            }
        }
    }

    @Inject(method = "mouseDragged", at = @At("RETURN"))
    private void calcium$suppressBundleQuickCraft(MouseButtonEvent event, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && this.menu.getCarried().getItem() instanceof BundleItem) {
            this.quickCraftSlots.clear();
        }
    }

    @ModifyExpressionValue(method = "mouseReleased", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 0))
    private boolean calcium$keepBundleGrabbedAfterDrag(boolean isEmpty) {
        if (!isEmpty && this.menu.getCarried().getItem() instanceof BundleItem && !this.calcium$dragSlots.isEmpty()) {
            this.calcium$dragSlots.clear();
            return true;
        }
        return isEmpty;
    }

}