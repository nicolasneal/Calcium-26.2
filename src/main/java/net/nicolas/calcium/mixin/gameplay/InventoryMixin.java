package net.nicolas.calcium.mixin.gameplay;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.nicolas.calcium.screen.ExtraSlotsAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(Inventory.class)
public abstract class InventoryMixin {

    @Shadow @Final public Player player;

    @WrapMethod(method = "add(Lnet/minecraft/world/item/ItemStack;)Z")
    private boolean calcium$fillOffhandStacksFirst(ItemStack stack, Operation<Boolean> original) {
        if (stack.isEmpty() || !stack.isStackable()) {
            return original.call(stack);
        }
        int count = stack.getCount();
        calcium$mergeInto(((Inventory) (Object) this).getItem(Inventory.SLOT_OFFHAND), stack);
        Container extraSlots = ((ExtraSlotsAccess) this.player).calcium$getExtraSlots();
        for (int i = 0; i < extraSlots.getContainerSize(); i++) {
            calcium$mergeInto(extraSlots.getItem(i), stack);
        }
        boolean merged = stack.getCount() < count;
        if (merged && this.player.containerMenu != this.player.inventoryMenu) {
            this.player.inventoryMenu.broadcastChanges();
        }
        if (stack.isEmpty()) {
            return true;
        }
        return original.call(stack) || merged;
    }

    @Unique private static void calcium$mergeInto(ItemStack target, ItemStack source) {
        if (source.isEmpty() || target.isEmpty() || !ItemStack.isSameItemSameComponents(target, source)) {
            return;
        }
        int moved = Math.min(source.getCount(), target.getMaxStackSize() - target.getCount());
        if (moved > 0) {
            target.grow(moved);
            source.shrink(moved);
            target.setPopTime(5);
        }
    }

    @Inject(method = "dropAll", at = @At("TAIL"))
    private void calcium$dropExtraSlots(CallbackInfo ci) {
        Container extraSlots = ((ExtraSlotsAccess) this.player).calcium$getExtraSlots();
        for (int i = 0; i < extraSlots.getContainerSize(); i++) {
            ItemStack stack = extraSlots.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            ItemEntity drop = this.player.createItemStackToDrop(stack, true, false);
            if (drop != null) {
                this.player.level().addFreshEntity(drop);
            }
            extraSlots.setItem(i, ItemStack.EMPTY);
        }
    }

    @ModifyReturnValue(method = "clearOrCountMatchingItems", at = @At("RETURN"))
    private int calcium$clearExtraSlots(int original, Predicate<ItemStack> predicate, boolean countingOnly, int amountToRemove, Container craftSlots) {
        Container extraSlots = ((ExtraSlotsAccess) this.player).calcium$getExtraSlots();
        int cleared = ContainerHelper.clearOrCountMatchingItems(extraSlots, predicate, amountToRemove - original, countingOnly);
        if (cleared > 0 && !countingOnly && this.player.containerMenu != this.player.inventoryMenu) {
            this.player.inventoryMenu.broadcastChanges();
        }
        return original + cleared;
    }

}