package net.nicolas.calcium.block.custom;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.NetherVines;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class VineHeadBlock extends GrowingPlantHeadBlock {

    private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);

    private final Supplier<Block> body;

    public VineHeadBlock(Properties properties, Supplier<Block> body) {
        super(properties, Direction.DOWN, SHAPE, false, 0.1);
        this.body = body;
    }

    @Override protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
        return NetherVines.getBlocksToGrowWhenBonemealed(random);
    }

    @Override protected boolean canGrowInto(BlockState state) {
        return NetherVines.isValidGrowthState(state);
    }

    @Override protected Block getBodyBlock() {
        return this.body.get();
    }

}