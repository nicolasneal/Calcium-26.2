package net.nicolas.calcium.core.client.biomeblend.sodium;

import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.option.ControlValueFormatter;
import net.caffeinemc.mods.sodium.api.config.option.OptionFlag;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.nicolas.calcium.core.client.biomeblend.BiomeBlendSettings;

public final class SodiumBiomeBlendConfigEntryPoint implements ConfigEntryPoint {

    private static ControlValueFormatter formatter() {
        return value -> {
            int diameter = 2 * value + 1;
            return Component.literal(diameter + "x" + diameter);
        };
    }

    @Override public void registerConfigLate(ConfigBuilder builder) {
        Identifier optionId = Identifier.parse("sodium:quality.biome_blend");
        builder.registerOwnModOptions().registerOptionReplacement(
                optionId,
                builder.createIntegerOption(optionId)
                        .setStorageHandler(() -> Minecraft.getInstance().options.save())
                        .setName(Component.translatable("options.biomeBlendRadius"))
                        .setValueFormatter(formatter())
                        .setTooltip(Component.translatable("calcium.options.biomeBlendRadius.tooltip"))
                        .setRange(0, BiomeBlendSettings.MAX_RADIUS, 1)
                        .setDefaultValue(BiomeBlendSettings.MAX_RADIUS)
                        .setBinding(BiomeBlendSettings::setBlendRadiusSetting, BiomeBlendSettings::getBlendRadiusSetting)
                        .setImpact(OptionImpact.LOW)
                        .setFlags(new OptionFlag[]{OptionFlag.REQUIRES_RENDERER_RELOAD})
        );
    }

}
