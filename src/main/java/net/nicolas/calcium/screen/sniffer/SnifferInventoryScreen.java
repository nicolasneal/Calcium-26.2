package net.nicolas.calcium.screen.sniffer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.player.Inventory;

public class SnifferInventoryScreen extends AbstractContainerScreen<SnifferInventoryScreenHandler> {

    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/horse.png");
    private static final Identifier CHEST_SLOTS_SPRITE = Identifier.withDefaultNamespace("container/horse/chest_slots");

    public SnifferInventoryScreen(SnifferInventoryScreenHandler menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        if (this.getMenu().hasChest()) {
            graphics.blitSprite(GuiPipeline.TEXTURED, CHEST_SLOTS_SPRITE, 90, 54, 0, 0, this.leftPos + 79, this.topPos + 16, SnifferInventoryScreenHandler.CHEST_COLUMNS * 18, SnifferInventoryScreenHandler.CHEST_ROWS * 18);
        }
        Sniffer sniffer = this.getMenu().getSniffer();
        if (sniffer != null) {
            EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, this.leftPos + 26, this.topPos + 17, this.leftPos + 78, this.topPos + 69, 17.0F, 0.25F, sniffer);
        }
    }

}