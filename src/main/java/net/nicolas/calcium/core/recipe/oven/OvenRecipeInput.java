package net.nicolas.calcium.core.recipe.oven;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

public record OvenRecipeInput(List<ItemStack> ingredients) implements RecipeInput {

    @Override public ItemStack getItem(int slot) {
        if (slot < this.ingredients.size()) {
            return this.ingredients.get(slot);
        }
        return ItemStack.EMPTY;
    }

    @Override public int size() {
        return this.ingredients.size();
    }

}