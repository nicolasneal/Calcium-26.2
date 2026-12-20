package net.nicolas.calcium.mixin.gameplay;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MushroomBlock.class)
public abstract class BrownMushroomGrowthMixin {

    @Unique private static final Identifier CALCIUM$VANILLA_BROWN = Identifier.withDefaultNamespace("huge_brown_mushroom");

    @Unique private static final ResourceKey<Feature> CALCIUM$BROWN = ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath("calcium", "trees/huge_brown_mushroom"));

    @ModifyExpressionValue(method = "growMushroom", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/MushroomBlock;feature:Lnet/minecraft/resources/ResourceKey;"))
    private ResourceKey<Feature> calcium$growTwoLayerBrownMushroom(ResourceKey<Feature> feature) {
        return feature.identifier().equals(CALCIUM$VANILLA_BROWN) ? CALCIUM$BROWN : feature;
    }

}