package net.nicolas.calcium.mixin.gameplay;

import com.google.common.collect.ImmutableMap;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementTabType;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(AdvancementTab.class)
public abstract class AdvancementTabIconMixin {

    @Unique private static final Map<Identifier, ItemLike> TAB_ICONS = new ImmutableMap.Builder<Identifier, ItemLike>()

        .put(Identifier.withDefaultNamespace("story/root"), Items.GRASS_BLOCK)
        .put(Identifier.withDefaultNamespace("husbandry/root"), Items.HAY_BLOCK)
        .put(Identifier.withDefaultNamespace("adventure/root"), Items.MAGMA_BLOCK)
        .put(Identifier.withDefaultNamespace("nether/root"), Items.NETHER_BRICKS)
        .put(Identifier.withDefaultNamespace("end/root"), Items.END_STONE)

        .build();

    @Mutable @Shadow @Final private ItemStack icon;

    @Shadow public abstract AdvancementHolder getRootAdvancement();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void calcium$overrideTabIcon(Minecraft minecraft, AdvancementsScreen screen, AdvancementTabType type, int index, AdvancementWidget root, ItemStackTemplate iconTemplate, Component title, Identifier background, CallbackInfo ci) {
        ItemLike replacement = TAB_ICONS.get(this.getRootAdvancement().id());
        if (replacement != null) {
            this.icon = new ItemStack(replacement);
        }
    }

}