package net.nicolas.calcium.core.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.nicolas.calcium.item.ModOrder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class InventorySorter {

    private static final int FIRST_MAIN_SLOT = 9;
    private static final int LAST_MAIN_SLOT = 35;

    private static final Comparator<ItemStack> ORDER = Comparator
            .comparingInt((ItemStack stack) -> ModOrder.rankOf(stack.getItem()))
            .thenComparing(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath())
            .thenComparing(stack -> stack.getHoverName().getString())
            .thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed());

    private InventorySorter() {}

    public static void sort(ServerPlayer player, int containerId, int hoveredSlot) {
        AbstractContainerMenu menu = player.containerMenu;
        if (menu.containerId != containerId || player.isSpectator() || !menu.stillValid(player)) {
            return;
        }

        List<Slot> playerSlots = new ArrayList<>();
        List<Slot> containerSlots = new ArrayList<>();
        boolean sortableContainer = menu instanceof ChestMenu || menu instanceof ShulkerBoxMenu || menu instanceof HopperMenu || menu instanceof DispenserMenu;
        for (Slot slot : menu.slots) {
            if (slot.container instanceof Inventory) {
                if (slot.getContainerSlot() >= FIRST_MAIN_SLOT && slot.getContainerSlot() <= LAST_MAIN_SLOT) {
                    playerSlots.add(slot);
                }
            } else if (sortableContainer) {
                containerSlots.add(slot);
            }
        }

        Slot hovered = hoveredSlot >= 0 && hoveredSlot < menu.slots.size() ? menu.slots.get(hoveredSlot) : null;
        if (hovered != null && playerSlots.contains(hovered)) {
            sortSlots(playerSlots);
        } else if (hovered != null && containerSlots.contains(hovered)) {
            sortSlots(containerSlots);
        } else {
            sortSlots(playerSlots);
            sortSlots(containerSlots);
        }
        menu.broadcastChanges();
    }

    private static void sortSlots(List<Slot> slots) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Slot slot : slots) {
            ItemStack remaining = slot.getItem().copy();
            if (remaining.isEmpty()) {
                continue;
            }
            for (ItemStack existing : stacks) {
                if (remaining.isEmpty()) {
                    break;
                }
                if (ItemStack.isSameItemSameComponents(existing, remaining) && existing.getCount() < existing.getMaxStackSize()) {
                    int moved = Math.min(remaining.getCount(), existing.getMaxStackSize() - existing.getCount());
                    existing.grow(moved);
                    remaining.shrink(moved);
                }
            }
            if (!remaining.isEmpty()) {
                stacks.add(remaining);
            }
        }
        stacks.sort(ORDER);
        for (int i = 0; i < slots.size(); i++) {
            slots.get(i).set(i < stacks.size() ? stacks.get(i) : ItemStack.EMPTY);
        }
    }

}