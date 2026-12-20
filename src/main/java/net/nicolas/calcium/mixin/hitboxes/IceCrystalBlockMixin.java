package net.nicolas.calcium.mixin.hitboxes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AbstractCrystalClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IceCrystalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.Map;

@Mixin(IceCrystalBlock.class)
public abstract class IceCrystalBlockMixin extends Block {

    @Unique private static final Map<Direction, VoxelShape> CALCIUM_SHAPES = Shapes.rotateAll(Block.boxZ(14.0, 1.0, 16.0));

    public IceCrystalBlockMixin(Properties properties) {
        super(properties);
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CALCIUM_SHAPES.get(state.getValue(AbstractCrystalClusterBlock.FACING));
    }

}