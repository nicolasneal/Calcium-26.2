package net.nicolas.calcium.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.nicolas.calcium.item.ModTags;

public class TallEndPlantBlock extends DoublePlantBlock {

    public TallEndPlantBlock(Properties properties) {
        super(properties);
    }

    @Override protected boolean mayPlaceOn(BlockState floor, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(floor, level, pos) || floor.is(ModTags.END_PLANT_PLACEMENT);
    }

}