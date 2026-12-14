package net.nicolas.calcium.mixin.worldgen;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.nicolas.calcium.mixin.accessors.OverworldBiomeBuilderInvoker;
import net.nicolas.calcium.worldgen.CalciumOverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Consumer;

@Mixin(MultiNoiseBiomeSourceParameterList.Preset.class)
public abstract class OverworldPresetMixin {

    @Redirect(method = "generateOverworldBiomes", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/OverworldBiomeBuilder;addBiomes(Ljava/util/function/Consumer;)V"))
    private static void calcium$useCalciumBiomeTable(OverworldBiomeBuilder vanillaBuilder, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        if (CalciumOverworldBiomeBuilder.VANILLA_BOOTSTRAP.get()) {
            ((OverworldBiomeBuilderInvoker) (Object) vanillaBuilder).calcium$addBiomes(biomes);
        } else {
            new CalciumOverworldBiomeBuilder().addBiomes(biomes);
        }
    }

}