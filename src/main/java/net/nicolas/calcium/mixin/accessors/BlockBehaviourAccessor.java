package net.nicolas.calcium.mixin.accessors;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@Mixin(BlockBehaviour.class)
public interface BlockBehaviourAccessor {

    @Accessor("blockSoundSet")
    @Mutable void calcium$setBlockSoundSet(Optional<ResourceKey<BlockSoundSet>> blockSoundSet);

}