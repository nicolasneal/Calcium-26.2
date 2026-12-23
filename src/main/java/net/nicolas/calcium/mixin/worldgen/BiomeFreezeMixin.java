package net.nicolas.calcium.mixin.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public abstract class BiomeFreezeMixin {

    @Unique private static final TagKey<Biome> NO_SNOW_OR_ICE = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("calcium", "no_snow_or_ice"));
    @Unique private static final TagKey<Biome> NO_SNOW_ON_PACKED_ICE = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("calcium", "no_snow_on_packed_ice"));

    @Inject(method = "shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Z)Z", at = @At("HEAD"), cancellable = true)
    private void calcium$noIce(LevelReader level, BlockPos pos, boolean checkNeighbors, CallbackInfoReturnable<Boolean> cir) {
        if (level.getBiome(pos).is(NO_SNOW_OR_ICE)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "shouldSnow", at = @At("HEAD"), cancellable = true)
    private void calcium$noSnowLayers(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        Holder<Biome> biome = level.getBiome(pos);
        if (biome.is(NO_SNOW_OR_ICE) || biome.is(NO_SNOW_ON_PACKED_ICE) && level.getBlockState(pos.below()).is(Blocks.PACKED_ICE)) {
            cir.setReturnValue(false);
        }
    }

}