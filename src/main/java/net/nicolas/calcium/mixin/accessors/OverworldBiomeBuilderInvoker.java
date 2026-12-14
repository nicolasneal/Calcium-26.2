package net.nicolas.calcium.mixin.accessors;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.Consumer;

@Mixin(OverworldBiomeBuilder.class)
public interface OverworldBiomeBuilderInvoker {

    @Invoker("addBiomes")
    void calcium$addBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes);

}