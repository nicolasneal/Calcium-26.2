package net.nicolas.calcium.core.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class CalciumConfigScreen extends Screen {

    private final Screen parent;

    public CalciumConfigScreen(Screen parent) {
        super(Component.translatable("calcium.config.title"));
        this.parent = parent;
    }

    @Override protected void init() {
        int x = this.width / 2 - 100;
        this.addRenderableWidget(Button.builder(this.handRetractionLabel(), button -> {
            CalciumConfig.setHandRetraction(!CalciumConfig.handRetraction());
            button.setMessage(this.handRetractionLabel());
        }).bounds(x, this.height / 4 + 24, 200, 20).build());
        this.addRenderableWidget(Button.builder(this.distantFoliageLabel(), button -> {
            CalciumConfig.setSimplifyDistantFoliage(!CalciumConfig.simplifyDistantFoliage());
            button.setMessage(this.distantFoliageLabel());
        }).bounds(x, this.height / 4 + 48, 200, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(x, this.height - 28, 200, 20).build());
    }

    private Component handRetractionLabel() {
        return Component.translatable("calcium.config.hand_retraction", CalciumConfig.handRetraction() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private Component distantFoliageLabel() {
        return Component.translatable("calcium.config.simplify_distant_foliage", CalciumConfig.simplifyDistantFoliage() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
    }

    @Override public void onClose() {
        CalciumConfig.save();
        this.minecraft.gui.setScreen(this.parent);
    }

}