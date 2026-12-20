package net.nicolas.calcium.mixin.client.biomeblend;

import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.nicolas.calcium.core.client.biomeblend.BiomeBlendSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsBiomeBlendMixin {

    @Mutable
    @Accessor("biomeBlendRadius")
    abstract void calcium$setBiomeBlendRadius(OptionInstance<Integer> option);

    @Invoker("setGraphicsPresetToCustom")
    abstract void calcium$setGraphicsPresetToCustom();

    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V"))
    private void calcium$widenBiomeBlendRadius(Minecraft minecraft, File workingDirectory, CallbackInfo ci) {
        calcium$setBiomeBlendRadius(new OptionInstance<>(
                "options.biomeBlendRadius",
                OptionInstance.noTooltip(),
                (caption, value) -> {
                    int diameter = value * 2 + 1;
                    return Options.genericValueLabel(caption, Component.literal(diameter + "x" + diameter));
                },
                new OptionInstance.IntRange(0, BiomeBlendSettings.MAX_RADIUS, false),
                BiomeBlendSettings.MAX_RADIUS,
                value -> {
                    if (Minecraft.getInstance().levelExtractor != null) {
                        Minecraft.getInstance().levelExtractor.allChanged();
                    }
                    calcium$setGraphicsPresetToCustom();
                }
        ));
    }

}
