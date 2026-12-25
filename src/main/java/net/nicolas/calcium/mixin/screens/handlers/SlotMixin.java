package net.nicolas.calcium.mixin.screens.handlers;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.nicolas.calcium.screen.SingleBookSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Slot.class)
public abstract class SlotMixin implements SingleBookSlot {

    @Unique private boolean calcium$oneBookOnly;

    @Override public void calcium$limitToOneBook() {
        this.calcium$oneBookOnly = true;
    }

    @ModifyReturnValue(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("RETURN"))
    private int calcium$limitEnchantedBooks(int original, ItemStack stack) {
        return this.calcium$oneBookOnly && stack.is(Items.ENCHANTED_BOOK) ? 1 : original;
    }

}
