package net.nicolas.calcium.mixin.gameplay;

import net.minecraft.core.HolderSet;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.variant.BiomeCheck;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.level.biome.Biome;
import net.nicolas.calcium.core.util.TemperatureVariants;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeCheck.class)
public abstract class BiomeCheckMixin {

    @Shadow @Final private HolderSet<Biome> requiredBiomes;

    @Inject(method = "test(Lnet/minecraft/world/entity/variant/SpawnContext;)Z", at = @At("HEAD"), cancellable = true)
    private void calcium$temperatureBands(SpawnContext context, CallbackInfoReturnable<Boolean> cir) {
        if (!(this.requiredBiomes instanceof HolderSet.Named<Biome> named)) {
            return;
        }

        boolean cold = named.key().equals(BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS) || named.key().equals(BiomeTags.SPAWNS_COLD_VARIANT_FROGS);
        boolean warm = named.key().equals(BiomeTags.SPAWNS_WARM_VARIANT_FARM_ANIMALS) || named.key().equals(BiomeTags.SPAWNS_WARM_VARIANT_FROGS);
        if (!cold && !warm) {
            return;
        }

        cir.setReturnValue(cold ? TemperatureVariants.isCold(context.level(), context.pos()) : TemperatureVariants.isWarm(context.level(), context.pos()));
    }

}