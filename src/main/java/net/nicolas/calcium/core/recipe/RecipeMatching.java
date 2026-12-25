package net.nicolas.calcium.core.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.List;

public final class RecipeMatching {

    private RecipeMatching() {}

    public static boolean matchesIngredients(NonNullList<Ingredient> ingredients, List<ItemStack> inputs) {
        List<ItemStack> remaining = new ArrayList<>(inputs);
        remaining.removeIf(ItemStack::isEmpty);

        if (remaining.size() != ingredients.size()) {
            return false;
        }

        for (Ingredient ingredient : ingredients) {
            boolean found = false;
            for (int i = 0; i < remaining.size(); i++) {
                if (ingredient.test(remaining.get(i))) {
                    remaining.remove(i);
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }

        return true;
    }

    public static boolean fitsIngredients(List<Ingredient> ingredients, List<ItemStack> inputs) {
        List<Ingredient> remaining = new ArrayList<>(ingredients);

        for (ItemStack input : inputs) {
            if (input.isEmpty()) {
                continue;
            }

            boolean found = false;
            for (int i = 0; i < remaining.size(); i++) {
                if (remaining.get(i).test(input)) {
                    remaining.remove(i);
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }

        return true;
    }

}