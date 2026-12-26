package net.nicolas.calcium.screen.enchanting;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.nicolas.calcium.core.Calcium;
import net.nicolas.calcium.core.recipe.ModRecipes;
import net.nicolas.calcium.core.recipe.enchanting.EnchantingRecipe;
import net.nicolas.calcium.core.recipe.enchanting.EnchantingRecipeInput;
import net.nicolas.calcium.core.state.EnchantingTableLapisStorage;
import net.nicolas.calcium.item.ModTags;
import net.nicolas.calcium.screen.BigResultSlot;
import net.nicolas.calcium.screen.CustomSlot;
import net.nicolas.calcium.screen.SlotConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomEnchantingScreenHandler extends RecipeBookMenu {

    public static final int SLOT_LAPIS = 36;
    public static final int SLOT_TABLET = 37;
    public static final int SLOT_INGREDIENT_START = 38;
    public static final int SLOT_RESULT = 47;
    private static final int CONTAINER_LAPIS = 0;
    private static final int CONTAINER_TABLET = 1;
    private static final int CONTAINER_INGREDIENT_START = 2;
    private static final int CONTAINER_SIZE = 11;
    private static final int[][] INGREDIENT_POSITIONS = {{35, 53}, {35, 35}, {35, 17}, {53, 17}, {71, 17}, {89, 17}, {107, 17}, {107, 35}, {107, 53}};

    private final Container inventory;
    private final ResultContainer outputInventory = new ResultContainer();
    private final Player player;
    private final EnchantingTableLapisStorage lapisStorage;
    public final DataSlot levelCost = DataSlot.standalone();

    public CustomEnchantingScreenHandler(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, null);
    }

    public CustomEnchantingScreenHandler(int containerId, Inventory playerInventory, EnchantingTableLapisStorage lapisStorage) {
        super(Calcium.CUSTOM_ENCHANTING_SCREEN_HANDLER, containerId);
        this.inventory = new MenuAwareContainer(CONTAINER_SIZE);
        checkContainerSize(this.inventory, CONTAINER_SIZE);
        this.player = playerInventory.player;
        this.lapisStorage = lapisStorage;
        this.inventory.startOpen(this.player);
        this.addDataSlot(this.levelCost);

        if (lapisStorage != null) {
            this.inventory.setItem(CONTAINER_LAPIS, lapisStorage.calcium$getLapis());
            lapisStorage.calcium$setLapis(ItemStack.EMPTY);
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new CustomSlot.Builder(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18, Slot.Section.INVENTORY).build());
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new CustomSlot.Builder(playerInventory, i, 8 + i * 18, 142, Slot.Section.HOTBAR).build());
        }

        this.addSlot(new CustomSlot.Builder(this.inventory, CONTAINER_LAPIS, 12, 35, Slot.Section.FUEL).itemMode(SlotConfig.ItemMode.FIXED).fixedItem(Items.LAPIS_LAZULI).stackMode(SlotConfig.StackMode.STACK).tooltip(Component.translatable("tooltip.calcium.specific_fuel", Component.translatable(Items.LAPIS_LAZULI.getDescriptionId()))).showGhostQuantity(true).build());

        this.addSlot(new CustomSlot.Builder(this.inventory, CONTAINER_TABLET, 71, 44, Slot.Section.INPUT).itemMode(SlotConfig.ItemMode.TAG).allowedTag(ModTags.ENCHANTABLE).stackMode(SlotConfig.StackMode.SINGLE).tooltip(Component.translatable("tooltip.calcium.enchanting_table_item")).build());

        for (int i = 0; i < INGREDIENT_POSITIONS.length; i++) {
            this.addSlot(new CustomSlot.Builder(this.inventory, CONTAINER_INGREDIENT_START + i, INGREDIENT_POSITIONS[i][0], INGREDIENT_POSITIONS[i][1], Slot.Section.SECOND_INPUT).itemMode(SlotConfig.ItemMode.ALL).stackMode(SlotConfig.StackMode.SINGLE).build());
        }

        this.addSlot(new EnchantingOutputSlot(this.outputInventory, 0, 144, 35));
    }

    private int getXpCost(int ingredientCount) {
        if (ingredientCount <= 3) {
            return 1;
        }
        if (ingredientCount <= 6) {
            return 2;
        }
        return 3;
    }

    @Override public void slotsChanged(Container inventory) {
        super.slotsChanged(inventory);
        if (inventory == this.inventory) {
            this.updateResult(this.player.level());
        }
    }

    private List<ItemStack> getCurrentIngredients() {
        List<ItemStack> ingredients = new ArrayList<>();
        for (int i = CONTAINER_INGREDIENT_START; i < CONTAINER_SIZE; i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (!stack.isEmpty()) {
                ingredients.add(stack);
            }
        }
        return ingredients;
    }

    private void updateResult(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            ItemStack tablet = this.inventory.getItem(CONTAINER_TABLET);
            List<ItemStack> ingredients = this.getCurrentIngredients();

            EnchantingRecipeInput input = new EnchantingRecipeInput(tablet, ingredients);
            Optional<RecipeHolder<EnchantingRecipe>> match = serverLevel.getServer()
                .getRecipeManager()
                .getRecipeFor(ModRecipes.ENCHANTING_TYPE, input, level, (ResourceKey<Recipe<?>>) null);

            if (match.isPresent()) {
                int ingredientCount = ingredients.size();
                int xpCost = this.getXpCost(ingredientCount);

                this.levelCost.set(xpCost);

                ItemStack lapis = this.inventory.getItem(CONTAINER_LAPIS);
                boolean enoughLevels = this.player.getAbilities().instabuild || this.player.experienceLevel >= xpCost;
                boolean enoughLapis = !lapis.isEmpty() && lapis.is(Items.LAPIS_LAZULI) && lapis.getCount() >= ingredientCount;

                if (enoughLevels && enoughLapis) {
                    ItemStack result = match.get().value().assemble(input);
                    this.outputInventory.setItem(0, result);
                } else {
                    this.outputInventory.setItem(0, ItemStack.EMPTY);
                }
            } else {
                this.outputInventory.setItem(0, ItemStack.EMPTY);
                this.levelCost.set(0);
            }
        }
    }

    @Override public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if (slot != null && slot.hasItem()) {
            ItemStack originalStack = slot.getItem();
            newStack = originalStack.copy();

            if (slotIndex == SLOT_RESULT) {
                if (!this.moveItemStackTo(originalStack, 0, SLOT_LAPIS, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(originalStack, newStack);
            } else if (slotIndex < SLOT_LAPIS) {
                boolean placed = originalStack.is(Items.LAPIS_LAZULI) && this.moveItemStackTo(originalStack, SLOT_LAPIS, SLOT_TABLET, false);
                if (!placed && !this.moveItemStackTo(originalStack, SLOT_TABLET, SLOT_RESULT, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(originalStack, 0, SLOT_LAPIS, false)) {
                return ItemStack.EMPTY;
            }
            if (originalStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (originalStack.getCount() == newStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, newStack);
        }

        return newStack;
    }

    @Override public boolean stillValid(Player player) {
        return this.lapisStorage == null || Container.stillValidBlockEntity((BlockEntity) this.lapisStorage, player);
    }

    @Override public void removed(Player player) {
        super.removed(player);
        this.outputInventory.removeItemNoUpdate(0);
        if (this.lapisStorage != null && !((BlockEntity) this.lapisStorage).isRemoved()) {
            ItemStack held = this.inventory.getItem(CONTAINER_LAPIS);
            ItemStack stored = this.lapisStorage.calcium$getLapis();
            if (stored.isEmpty()) {
                this.lapisStorage.calcium$setLapis(this.inventory.removeItemNoUpdate(CONTAINER_LAPIS));
            } else if (ItemStack.isSameItemSameComponents(stored, held)) {
                int moved = Math.min(held.getCount(), stored.getMaxStackSize() - stored.getCount());
                stored.grow(moved);
                held.shrink(moved);
                this.lapisStorage.calcium$setLapis(stored);
            }
        }
        this.clearContainer(player, this.inventory);
    }

    public int getLevelCost() {
        return this.levelCost.get();
    }

    public List<Slot> getIngredientSlots() {
        return this.slots.subList(SLOT_INGREDIENT_START, SLOT_RESULT);
    }

    public Slot getResultSlot() {
        return this.slots.get(SLOT_RESULT);
    }

    @Override public RecipeBookType getRecipeBookType() {
        return RecipeBookType.SMOKER;
    }

    @Override public void fillCraftSlotsStackedContents(StackedItemContents stackedContents) {
        for (int i = CONTAINER_INGREDIENT_START; i < CONTAINER_SIZE; i++) {
            stackedContents.accountSimpleStack(this.inventory.getItem(i));
        }
    }

    @Override public RecipeBookMenu.PostPlaceAction handlePlacement(boolean useMaxItems, boolean allowDroppingItemsToClear, RecipeHolder<?> recipe, ServerLevel level, Inventory inventory) {
        RecipeHolder<EnchantingRecipe> enchantingRecipe = (RecipeHolder<EnchantingRecipe>) recipe;
        List<Slot> ingredientSlots = this.getIngredientSlots();

        RecipeBookMenu.PostPlaceAction result = ServerPlaceRecipe.placeRecipe(
            new ServerPlaceRecipe.CraftingMenuAccess<EnchantingRecipe>() {

                @Override public void fillCraftSlotsStackedContents(StackedItemContents stackedContents) {
                    CustomEnchantingScreenHandler.this.fillCraftSlotsStackedContents(stackedContents);
                }

                @Override public void clearCraftingContent() {
                    for (Slot slot : ingredientSlots) {
                        slot.set(ItemStack.EMPTY);
                    }
                }

                @Override public boolean recipeMatches(RecipeHolder<EnchantingRecipe> recipe) {
                    ItemStack tablet = CustomEnchantingScreenHandler.this.inventory.getItem(CONTAINER_TABLET);
                    List<ItemStack> currentIngredients = CustomEnchantingScreenHandler.this.getCurrentIngredients();
                    return recipe.value().matches(new EnchantingRecipeInput(tablet, currentIngredients), level);
                }

            },
            ingredientSlots.size(), 1,
            ingredientSlots,
            ingredientSlots,
            inventory,
            enchantingRecipe,
            useMaxItems,
            allowDroppingItemsToClear
        );

        if (result == RecipeBookMenu.PostPlaceAction.NOTHING) {
            this.autoFillTabletAndLapis(enchantingRecipe.value(), inventory, level);
        }

        return result;
    }

    // ServerPlaceRecipe only knows about the recipe's declared "ingredients" (the 9 material
    // slots) - it has no concept of the tablet or lapis slots, so once those ingredients are
    // successfully auto-placed we separately look for a matching enchantable item and enough
    // lapis in the player's inventory and fill those slots too.
    private void autoFillTabletAndLapis(EnchantingRecipe recipe, Inventory inventory, ServerLevel level) {
        List<ItemStack> currentIngredients = this.getCurrentIngredients();
        NonNullList<ItemStack> playerItems = inventory.getNonEquipmentItems();

        if (this.inventory.getItem(CONTAINER_TABLET).isEmpty()) {
            for (int i = 0; i < playerItems.size(); i++) {
                ItemStack candidate = playerItems.get(i);
                if (!candidate.isEmpty() && recipe.matches(new EnchantingRecipeInput(candidate, currentIngredients), level)) {
                    this.inventory.setItem(CONTAINER_TABLET, inventory.removeItem(i, 1));
                    break;
                }
            }
        }

        ItemStack existingLapis = this.inventory.getItem(CONTAINER_LAPIS);
        int lapisNeeded = currentIngredients.size() - (existingLapis.is(Items.LAPIS_LAZULI) ? existingLapis.getCount() : 0);

        for (int i = 0; i < playerItems.size() && lapisNeeded > 0; i++) {
            ItemStack candidate = playerItems.get(i);
            if (candidate.isEmpty() || !candidate.is(Items.LAPIS_LAZULI)) {
                continue;
            }

            ItemStack taken = inventory.removeItem(i, Math.min(lapisNeeded, candidate.getCount()));
            ItemStack lapisSlotStack = this.inventory.getItem(CONTAINER_LAPIS);
            if (lapisSlotStack.isEmpty()) {
                this.inventory.setItem(CONTAINER_LAPIS, taken);
            } else {
                lapisSlotStack.grow(taken.getCount());
            }
            lapisNeeded -= taken.getCount();
        }

        this.inventory.setChanged();
    }

    private final class MenuAwareContainer extends SimpleContainer {

        MenuAwareContainer(int size) {
            super(size);
        }

        @Override public void setChanged() {
            super.setChanged();
            CustomEnchantingScreenHandler.this.slotsChanged(this);
        }

    }

    private final class EnchantingOutputSlot extends Slot implements BigResultSlot {

        EnchantingOutputSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y, Slot.Section.RESULT);
        }

        @Override public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override public boolean mayPickup(Player player) {
            if (player.getAbilities().instabuild) {
                return true;
            }

            int lapisCost = CustomEnchantingScreenHandler.this.getCurrentIngredients().size();
            int xpCost = CustomEnchantingScreenHandler.this.getXpCost(lapisCost);
            ItemStack lapis = CustomEnchantingScreenHandler.this.inventory.getItem(CONTAINER_LAPIS);
            return player.experienceLevel >= xpCost && !lapis.isEmpty() && lapis.getCount() >= lapisCost;
        }

        @Override public void onTake(Player player, ItemStack stack) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, player.level().getRandom().nextFloat() * 0.1F + 0.9F);

            int lapisCost = CustomEnchantingScreenHandler.this.getCurrentIngredients().size();
            int xpCost = CustomEnchantingScreenHandler.this.getXpCost(lapisCost);

            if (!player.getAbilities().instabuild) {
                player.giveExperienceLevels(-xpCost);
            }

            player.awardStat(Stats.ENCHANT_ITEM);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, stack, xpCost);
            }

            CustomEnchantingScreenHandler.this.inventory.removeItem(CONTAINER_LAPIS, lapisCost);
            CustomEnchantingScreenHandler.this.inventory.setItem(CONTAINER_TABLET, ItemStack.EMPTY);

            for (int i = CONTAINER_INGREDIENT_START; i < CONTAINER_SIZE; i++) {
                ItemStack ingredientStack = CustomEnchantingScreenHandler.this.inventory.getItem(i);
                if (!ingredientStack.isEmpty()) {
                    ItemStackTemplate remainderTemplate = ingredientStack.getItem().getCraftingRemainder();
                    ItemStack remainder = remainderTemplate != null ? remainderTemplate.create() : ItemStack.EMPTY;

                    ingredientStack.shrink(1);

                    if (!remainder.isEmpty()) {
                        if (ingredientStack.isEmpty()) {
                            CustomEnchantingScreenHandler.this.inventory.setItem(i, remainder);
                        } else {
                            if (!player.getInventory().add(remainder)) {
                                player.drop(remainder, false, Prediction.PREDICTED);
                            }
                        }
                    }
                }
            }
        }

    }

}