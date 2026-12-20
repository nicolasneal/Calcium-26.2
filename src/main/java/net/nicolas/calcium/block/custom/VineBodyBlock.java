package net.nicolas.calcium.block.custom;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class VineBodyBlock extends GrowingPlantBodyBlock {

    private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);

    private final Supplier<Block> head;

    public VineBodyBlock(Properties properties, Supplier<Block> head) {
        super(properties, Direction.DOWN, SHAPE, false);
        this.head = head;
    }

    @Override protected GrowingPlantHeadBlock getHeadBlock() {
        return (GrowingPlantHeadBlock) this.head.get();
    }

}