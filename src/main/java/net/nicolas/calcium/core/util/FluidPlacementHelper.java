package net.nicolas.calcium.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class FluidPlacementHelper {

    private FluidPlacementHelper() {}

    public static boolean isDestroyedByFluid(BlockState state, LevelReader level, BlockPos pos) {
        return !(state.getBlock() instanceof LiquidBlockContainer)
            && !level.getFluidState(pos).isEmpty()
            && (state.is(BlockTags.WASHED_AWAY_BY_FLUIDS) || cannotBeSubmerged(state));
    }

    private static boolean cannotBeSubmerged(BlockState state) {
        Block block = state.getBlock();
        return block instanceof SugarCaneBlock || block instanceof CactusBlock || block instanceof CakeBlock;
    }

}