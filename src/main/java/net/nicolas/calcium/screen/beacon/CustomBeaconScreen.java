package net.nicolas.calcium.screen.beacon;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CustomBeaconScreen extends AbstractContainerScreen<CustomBeaconScreenHandler> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/beacon.png");
    private static final Identifier BUTTON_TEXTURE = Identifier.withDefaultNamespace("container/beacon/button");
    private static final Identifier BUTTON_HIGHLIGHTED_TEXTURE = Identifier.withDefaultNamespace("container/beacon/button_highlighted");
    private static final Identifier BUTTON_SELECTED_TEXTURE = Identifier.withDefaultNamespace("container/beacon/button_selected");
    private static final Identifier BUTTON_DISABLED_TEXTURE = Identifier.withDefaultNamespace("container/beacon/button_disabled");

    private static final int SECONDARY_TIER = 3;
    private static final int[][] BUTTON_POSITIONS = {{41, 16}, {67, 16}, {41, 42}, {67, 42}, {54, 68}, {133, 42}, {107, 42}, {120, 68}};

    private final List<EffectButtonWidget> buttons = new ArrayList<>();

    public CustomBeaconScreen(CustomBeaconScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title, 176, 188);
    }

    @Override protected void init() {
        super.init();
        this.buttons.clear();

        for (int tier = 0; tier < BeaconBlockEntity.BEACON_EFFECTS.size(); tier++) {
            for (Holder<MobEffect> effect : BeaconBlockEntity.BEACON_EFFECTS.get(tier)) {
                this.addButton(new EffectButtonWidget(effect, tier < SECONDARY_TIER, tier));
            }
        }
        this.addButton(new UpgradeButtonWidget(BeaconBlockEntity.BEACON_EFFECTS.getFirst().getFirst()));
        this.updateButtons();
    }

    private void addButton(EffectButtonWidget button) {
        int index = this.buttons.size();
        if (index < BUTTON_POSITIONS.length) {
            button.setX(this.leftPos + BUTTON_POSITIONS[index][0]);
            button.setY(this.topPos + BUTTON_POSITIONS[index][1]);
        }
        this.addRenderableWidget(button);
        this.buttons.add(button);
    }

    private void updateButtons() {
        int levels = this.menu.getProperties();
        for (EffectButtonWidget button : this.buttons) {
            button.update(levels);
        }
    }

    @Override public void containerTick() {
        super.containerTick();
        this.updateButtons();
    }

    @Override public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    private class EffectButtonWidget extends AbstractButton {

        private final boolean primary;
        private final int tier;
        private Holder<MobEffect> effect;
        private Identifier sprite;
        private boolean selected;

        private EffectButtonWidget(Holder<MobEffect> effect, boolean primary, int tier) {
            super(0, 0, 22, 22, CommonComponents.EMPTY);
            this.primary = primary;
            this.tier = tier;
            this.setEffect(effect);
        }

        protected void setEffect(Holder<MobEffect> effect) {
            if (effect.equals(this.effect)) {
                return;
            }
            this.effect = effect;
            this.sprite = Hud.getMobEffectSprite(effect);
            this.setTooltip(Tooltip.create(this.describe(effect), null));
        }

        protected MutableComponent describe(Holder<MobEffect> effect) {
            return Component.translatable(effect.value().getDescriptionId());
        }

        protected void update(int levels) {
            this.active = this.tier < levels;
            this.selected = this.effect.equals(this.primary ? CustomBeaconScreen.this.menu.getPrimaryEffect() : CustomBeaconScreen.this.menu.getSecondaryEffect());
        }

        @Override public void onPress(InputWithModifiers input) {
            if (this.selected) {
                return;
            }
            ServerboundSetBeaconPacket packet = this.primary
                ? new ServerboundSetBeaconPacket(Optional.of(this.effect), Optional.empty())
                : new ServerboundSetBeaconPacket(Optional.ofNullable(CustomBeaconScreen.this.menu.getPrimaryEffect()), Optional.of(this.effect));
            Objects.requireNonNull(CustomBeaconScreen.this.minecraft.getConnection()).send(packet);
        }

        @Override protected void extractContents(GuiGraphicsExtractor graphics) {
            Identifier background;
            if (!this.active) {
                background = BUTTON_DISABLED_TEXTURE;
            } else if (this.selected) {
                background = BUTTON_SELECTED_TEXTURE;
            } else if (this.isHighlighted()) {
                background = BUTTON_HIGHLIGHTED_TEXTURE;
            } else {
                background = BUTTON_TEXTURE;
            }
            graphics.blitSprite(GuiPipeline.TEXTURED, background, this.getX(), this.getY(), this.width, this.height);
            graphics.blitSprite(GuiPipeline.TEXTURED, this.sprite, this.getX() + 2, this.getY() + 2, 18, 18);
        }

        @Override protected MutableComponent createNarrationMessage() {
            return this.describe(this.effect);
        }

        @Override public void updateWidgetNarration(NarrationElementOutput output) {
            this.defaultButtonNarrationText(output);
        }

    }

    private class UpgradeButtonWidget extends EffectButtonWidget {

        private UpgradeButtonWidget(Holder<MobEffect> effect) {
            super(effect, false, SECONDARY_TIER);
        }

        @Override protected MutableComponent describe(Holder<MobEffect> effect) {
            return super.describe(effect).append(" II");
        }

        @Override protected void update(int levels) {
            Holder<MobEffect> primaryEffect = CustomBeaconScreen.this.menu.getPrimaryEffect();
            this.setVisible(primaryEffect != null);
            if (primaryEffect != null) {
                this.setEffect(primaryEffect);
                super.update(levels);
            }
        }

    }

}