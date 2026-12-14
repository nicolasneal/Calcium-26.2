package net.nicolas.calcium.mixin.worldgen;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.nicolas.calcium.worldgen.CalciumOverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiNoiseBiomeSourceParameterLists.class)
public abstract class VanillaBiomeBootstrapMixin {

    @Inject(method = "bootstrap", at = @At("HEAD"))
    private static void calcium$startVanillaBootstrap(BootstrapContext<MultiNoiseBiomeSourceParameterList> context, CallbackInfo ci) {
        CalciumOverworldBiomeBuilder.VANILLA_BOOTSTRAP.set(true);
    }

    @Inject(method = "bootstrap", at = @At("RETURN"))
    private static void calcium$endVanillaBootstrap(BootstrapContext<MultiNoiseBiomeSourceParameterList> context, CallbackInfo ci) {
        CalciumOverworldBiomeBuilder.VANILLA_BOOTSTRAP.remove();
    }

}