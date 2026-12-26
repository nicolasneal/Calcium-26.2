package net.nicolas.calcium.worldgen.feature;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.nicolas.calcium.block.ModBlocks;
import net.nicolas.calcium.block.custom.LargeSeaPickleBlock;
import net.nicolas.calcium.block.custom.LargeSeaPickleType;
import org.jspecify.annotations.Nullable;

public record LargeSeaPickle() implements Feature {

    public static final MapCodec<LargeSeaPickle> CODEC = MapCodec.unit(LargeSeaPickle::new);

    private static final int TRIES = 6;
    private static final int RADIUS = 1;
    private static final int FLOOR_SEARCH_DEPTH = 16;
    private static final float DOUBLE_CHANCE = 0.3F;

    @Override public MapCodec<LargeSeaPickle> codec() {
        return CODEC;
    }

    @Override public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        boolean placedAny = false;
        for (int i = 0; i < TRIES; i++) {
            BlockPos pos = this.findFloor(level, origin.offset(random.nextInt(RADIUS * 2 + 1) - RADIUS, 0, random.nextInt(RADIUS * 2 + 1) - RADIUS));
            if (pos == null) {
                continue;
            }
            if (level.getBlockState(pos).is(Blocks.TALL_SEAGRASS)) {
                level.setBlock(pos.above(), Blocks.WATER.defaultBlockState(), 2);
            }
            boolean single = random.nextFloat() > DOUBLE_CHANCE;
            BlockState state = ModBlocks.LARGE_SEA_PICKLE.defaultBlockState()
                .setValue(LargeSeaPickleBlock.TYPE, single ? LargeSeaPickleType.SINGLE : LargeSeaPickleType.DOUBLE)
                .setValue(BlockStateProperties.WATERLOGGED, true)
                .setValue(LargeSeaPickleBlock.TIP, LargeSeaPickleBlock.shouldTipBeTrue(true, single, level, pos));
            level.setBlock(pos, state, 2);
            placedAny = true;
        }
        return placedAny;
    }

    private @Nullable BlockPos findFloor(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos floor = start.mutable();
        int lowest = Math.max(level.getMinY(), start.getY() - FLOOR_SEARCH_DEPTH);
        for (; floor.getY() > lowest; floor.move(Direction.DOWN)) {
            BlockState above = level.getBlockState(floor.above());
            if (level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP) && isReplaceable(above)) {
                return floor.above().immutable();
            }
        }
        return null;
    }

    private static boolean isReplaceable(BlockState state) {
        return state.is(Blocks.WATER) && state.getFluidState().isSource() || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS);
    }

}