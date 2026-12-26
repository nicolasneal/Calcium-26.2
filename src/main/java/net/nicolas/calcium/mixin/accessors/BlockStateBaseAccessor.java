package net.nicolas.calcium.mixin.accessors;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockBehaviour.BlockStateBase.class)
public interface BlockStateBaseAccessor {

    @Accessor("lightEmission")
    @Mutable void calcium$setLightEmission(int lightEmission);

    @Accessor("offsetFunction")
    @Mutable void calcium$setOffsetFunction(BlockBehaviour.OffsetFunction offsetFunction);

    @Accessor("mapColor")
    @Mutable void calcium$setMapColor(MapColor mapColor);

    @Accessor("isViewBlocking")
    BlockBehaviour.StateArgumentPredicate<AABB> calcium$getViewBlocking();

    @Accessor("isViewBlocking")
    @Mutable void calcium$setViewBlocking(BlockBehaviour.StateArgumentPredicate<AABB> predicate);

}