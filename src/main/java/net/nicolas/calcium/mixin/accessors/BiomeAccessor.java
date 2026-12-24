package net.nicolas.calcium.mixin.accessors;

import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Biome.class)
public interface BiomeAccessor {

    @Accessor("attributes")
    @Mutable void calcium$setAttributes(EnvironmentAttributeMap attributes);

    @Accessor("specialEffects")
    @Mutable void calcium$setSpecialEffects(BiomeSpecialEffects specialEffects);

}