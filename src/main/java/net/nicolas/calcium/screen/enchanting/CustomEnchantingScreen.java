package net.nicolas.calcium.screen.enchanting;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;


public class CustomEnchantingScreen extends AbstractRecipeBookScreen<CustomEnchantingScreenHandler> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("calcium", "textures/gui/container/enchanting_table.png");
    private static final Identifier ERROR = Identifier.fromNamespaceAndPath("calcium", "textures/gui/sprites/container/enchanting_table/error.png");
    private static final Identifier[] LEVEL_SPRITES = new Identifier[]{
        Identifier.fromNamespaceAndPath("calcium", "textures/gui/sprites/container/enchanting_table/level_1.png"),
        Identifier.fromNamespaceAndPath("calcium", "textures/gui/sprites/container/enchanting_table/level_2.png"),
        Identifier.fromNamespaceAndPath("calcium", "textures/gui/sprites/container/enchanting_table/level_3.png")
    };

    public CustomEnchantingScreen(CustomEnchantingScreenHandler handler, Inventory inventory, Component title) {
        super(handler, new EnchantingRecipeBookComponent(handler), inventory, title);
    }

    @Override protected ScreenPosition getRecipeBookButtonPosition() {
        return new ScreenPosition(this.leftPos + 5, this.height / 2 - 49);
    }


    @Override public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);

        int x = this.leftPos;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        boolean mainInputOccupied = this.menu.slots.get(37).hasItem();

        int ingredientCount = 0;
        for (int i = 38; i <= 46; i++) {
            if (this.menu.slots.get(i).hasItem()) {
                ingredientCount++;
            }
        }

        if (mainInputOccupied && ingredientCount > 0) {
            int spriteIndex = (ingredientCount - 1) / 3;
            Identifier sprite = LEVEL_SPRITES[spriteIndex];
            graphics.blit(GuiPipeline.TEXTURED, sprite, x + 73, y + 65, 0, 0, 12, 10, 12, 10);
        }

        int cost = this.menu.getLevelCost();
        if (cost > 0) {

            assert this.minecraft.player != null;
            boolean enoughLevels = this.minecraft.player.getAbilities().instabuild || this.minecraft.player.experienceLevel >= cost;
            ItemStack lapisStack = this.menu.getSlot(36).getItem();
            boolean enoughLapis = !lapisStack.isEmpty() && lapisStack.is(Items.LAPIS_LAZULI) && lapisStack.getCount() >= ingredientCount;

            if (!enoughLevels || !enoughLapis) {
                graphics.blit(GuiPipeline.TEXTURED, ERROR, x + 126, y + 37, 0, 0, 11, 12, 11, 12);
            }

        }

    }

    @Override protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - font.width(title)) / 2;
    }

}