package net.nicolas.calcium.core.recipe.enchanting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

public record EnchantingRecipeInput(ItemStack tablet, List<ItemStack> ingredients) implements RecipeInput {

    @Override public ItemStack getItem(int slot) {
        if (slot == 0) {
            return this.tablet;
        }
        if (slot - 1 < this.ingredients.size()) {
            return this.ingredients.get(slot - 1);
        }
        return ItemStack.EMPTY;
    }

    @Override public int size() {
        return 1 + this.ingredients.size();
    }

    public boolean isEmpty() {
        return this.tablet.isEmpty() && this.ingredients.isEmpty();
    }

}