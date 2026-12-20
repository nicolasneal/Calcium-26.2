package net.nicolas.calcium.mixin.screens.handlers;

import net.minecraft.world.inventory.HopperMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(HopperMenu.class)
public abstract class HopperScreenHandlerMixin {

    @ModifyArg(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;<init>(Lnet/minecraft/world/Container;IIILnet/minecraft/world/inventory/Slot$Section;)V"), index = 3)
    private int calcium$modifyHopperSlotY(int y) {
        return 35;
    }

    @ModifyArg(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/HopperMenu;addStandardInventorySlots(Lnet/minecraft/world/Container;II)V"), index = 2)
    private int calcium$modifyPlayerInventoryY(int top) {
        return 84;
    }

}