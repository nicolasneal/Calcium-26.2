package net.nicolas.calcium.screen;

import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CustomSlot extends Slot implements TooltipSlot {

    private final SlotConfig.ItemMode itemMode;
    private final SlotConfig.StackMode stackMode;
    private final Item fixedItem;
    private final TagKey<Item> allowedTag;
    private final Component tooltip;
    private final boolean showGhostQuantity;

    private CustomSlot(Container inventory, int index, int x, int y, Slot.Section section, SlotConfig.ItemMode itemMode, SlotConfig.StackMode stackMode, Item fixedItem, TagKey<Item> allowedTag, Component tooltip, boolean showGhostQuantity) {
        super(inventory, index, x, y, section);
        this.itemMode = itemMode;
        this.stackMode = stackMode;
        this.fixedItem = fixedItem;
        this.allowedTag = allowedTag;
        this.tooltip = tooltip;
        this.showGhostQuantity = showGhostQuantity;
    }

    @Override public boolean mayPlace(ItemStack stack) {
        return switch (this.itemMode) {
            case ALL -> true;
            case FIXED -> stack.getItem() == this.fixedItem;
            case TAG -> stack.is(this.allowedTag);
        };
    }

    @Override public int getMaxStackSize(ItemStack stack) {
        return (this.stackMode == SlotConfig.StackMode.SINGLE) ? 1 : super.getMaxStackSize(stack);
    }

    @Override public Component getTooltip() {
        return this.tooltip;
    }

    public boolean showsGhostQuantity() {
        return this.showGhostQuantity;
    }

    public static class Builder {

        private final Container inventory;
        private final int index;
        private final int x;
        private final int y;
        private final Slot.Section section;

        private SlotConfig.ItemMode itemMode = SlotConfig.ItemMode.ALL;
        private SlotConfig.StackMode stackMode = SlotConfig.StackMode.STACK;
        private Item fixedItem = null;
        private TagKey<Item> allowedTag = null;
        private Component tooltip = null;
        private boolean showGhostQuantity = false;

        public Builder(Container inventory, int index, int x, int y, Slot.Section section) {
            this.inventory = inventory;
            this.index = index;
            this.x = x;
            this.y = y;
            this.section = section;
        }

        public Builder itemMode(SlotConfig.ItemMode itemMode) {
            this.itemMode = itemMode;
            return this;
        }

        public Builder stackMode(SlotConfig.StackMode stackMode) {
            this.stackMode = stackMode;
            return this;
        }

        public Builder fixedItem(Item fixedItem) {
            this.fixedItem = fixedItem;
            return this;
        }

        public Builder allowedTag(TagKey<Item> allowedTag) {
            this.allowedTag = allowedTag;
            return this;
        }

        public Builder tooltip(Component tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public Builder showGhostQuantity(boolean showGhostQuantity) {
            this.showGhostQuantity = showGhostQuantity;
            return this;
        }

        public CustomSlot build() {
            return new CustomSlot(this.inventory, this.index, this.x, this.y, this.section, this.itemMode, this.stackMode, this.fixedItem, this.allowedTag, this.tooltip, this.showGhostQuantity);
        }

    }

}