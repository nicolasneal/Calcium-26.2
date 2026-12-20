package net.nicolas.calcium.mixin.hitboxes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({TorchBlock.class, RedstoneTorchBlock.class})
public abstract class TorchBlockMixin extends Block {

    @Unique private static final VoxelShape CALCIUM_SHAPE = Block.column(4.0, 0.0, 11.0);

    public TorchBlockMixin(Properties properties) {
        super(properties);
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CALCIUM_SHAPE;
    }

}