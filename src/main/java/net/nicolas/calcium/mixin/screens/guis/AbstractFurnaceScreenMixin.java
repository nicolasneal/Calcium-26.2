package net.nicolas.calcium.mixin.screens.guis;

import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractFurnaceMenu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractFurnaceScreen.class)
public abstract class AbstractFurnaceScreenMixin extends AbstractRecipeBookScreen<AbstractFurnaceMenu> {

    public AbstractFurnaceScreenMixin(AbstractFurnaceMenu handler, RecipeBookComponent<?> recipeBook, Inventory inventory, Component title) {
        super(handler, recipeBook, inventory, title);
    }


    @Redirect(method = "extractBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"))
    private void calcium$redirectFurnaceOverlays(GuiGraphicsExtractor instance, GuiPipeline renderPipeline, Identifier location, int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {

        if (spriteWidth == 14 && spriteHeight == 14) {
            int newX = 48;
            int baseNewY = 36;
            instance.blitSprite(renderPipeline, location, spriteWidth, spriteHeight, u, v, this.leftPos + newX, this.topPos + baseNewY + (14 - height), width, height);
        } else if (spriteWidth == 24 && spriteHeight == 16) {
            int newX = 72;
            int newY = 34;
            instance.blitSprite(renderPipeline, location, spriteWidth, spriteHeight, u, v, this.leftPos + newX, this.topPos + newY, width, height);
        }

    }

}