package net.nicolas.calcium.mixin.worldgen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkTerrainBuilder.class)
public abstract class FrozenOceanIcebergMixin {

    @Unique private static final TagKey<Biome> HAS_ICEBERGS = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("calcium", "has_icebergs"));

    @WrapOperation(method = "fillChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/resources/ResourceKey;)Z"))
    private boolean calcium$extendIcebergs(Holder<Biome> biome, ResourceKey<Biome> key, Operation<Boolean> original) {
        return original.call(biome, key) || key == Biomes.DEEP_FROZEN_OCEAN && biome.is(HAS_ICEBERGS);
    }

}