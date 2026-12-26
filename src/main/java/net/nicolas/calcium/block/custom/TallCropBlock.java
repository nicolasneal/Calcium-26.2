package net.nicolas.calcium.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.nicolas.calcium.event.CropWaxing;
import net.nicolas.calcium.mixin.accessors.CropBlockInvoker;
import org.jspecify.annotations.Nullable;

public class TallCropBlock extends DoublePlantBlock implements BonemealableBlock, CropWaxing.Waxable {

    public static final int MAX_AGE = 3;
    private static final int DOUBLE_AGE = 2;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    private static final VoxelShape SHAPE_STAGE_0 = Block.column(6.0, -1.0, 6.0);
    private static final VoxelShape SHAPE_STAGE_1 = Block.column(10.0, -1.0, 12.0);
    private static final VoxelShape SHAPE_STAGE_2_LOWER = Block.column(12.0, -1.0, 16.0);
    private static final VoxelShape SHAPE_STAGE_2_UPPER = Block.column(12.0, 0.0, 12.0);

    public TallCropBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(WAXED, false));
    }

    @Override public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState();
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {}

    @Override public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return false;
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean upper = state.getValue(HALF) == DoubleBlockHalf.UPPER;
        return switch (state.getValue(AGE)) {
            case 0 -> this.shapeStage0();
            case 1 -> this.shapeStage1();
            case 2 -> upper ? this.shapeStage2Upper() : this.shapeStage2Lower();
            default -> upper ? this.shapeStage3Upper() : this.shapeStage3Lower();
        };
    }

    protected VoxelShape shapeStage0() {
        return SHAPE_STAGE_0;
    }

    protected VoxelShape shapeStage1() {
        return SHAPE_STAGE_1;
    }

    protected VoxelShape shapeStage2Lower() {
        return SHAPE_STAGE_2_LOWER;
    }

    protected VoxelShape shapeStage2Upper() {
        return SHAPE_STAGE_2_UPPER;
    }

    protected VoxelShape shapeStage3Lower() {
        return this.shapeStage2Lower();
    }

    protected VoxelShape shapeStage3Upper() {
        return this.shapeStage2Upper();
    }

    @Override protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        if (isDouble(state.getValue(AGE))) {
            return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
        }
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.SUPPORTS_CROPS);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, WAXED);
        super.createBlockStateDefinition(builder);
    }

    @Override public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && !state.getValue(WAXED) && !this.isMaxAge(state);
    }

    @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        float growthSpeed = CropBlockInvoker.calcium$getGrowthSpeed(this, level, pos);
        if (random.nextInt((int) (25.0F / growthSpeed) + 1) == 0) {
            this.grow(level, state, pos);
        }
    }

    @Override public void onWaxed(ServerLevel level, BlockPos pos, BlockState waxedState) {
        this.setOtherHalfWaxed(level, pos, waxedState, true);
    }

    @Override public void onUnwaxed(ServerLevel level, BlockPos pos, BlockState unwaxedState) {
        this.setOtherHalfWaxed(level, pos, unwaxedState, false);
    }

    private void setOtherHalfWaxed(ServerLevel level, BlockPos pos, BlockState state, boolean waxed) {
        DoubleBlockHalf half = state.getValue(HALF);
        BlockPos otherPos = half == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
        BlockState otherState = level.getBlockState(otherPos);
        if (otherState.is(this) && otherState.getValue(HALF) != half) {
            level.setBlock(otherPos, otherState.setValue(WAXED, waxed), 11);
        }
    }

    private void grow(ServerLevel level, BlockState lowerState, BlockPos lowerPos) {
        int updatedAge = Math.min(lowerState.getValue(AGE) + 1, MAX_AGE);
        if (this.canGrow(level, lowerPos, lowerState, updatedAge)) {
            BlockState newLowerState = lowerState.setValue(AGE, updatedAge);
            level.setBlock(lowerPos, newLowerState, 2);
            if (isDouble(updatedAge)) {
                level.setBlock(lowerPos.above(), newLowerState.setValue(HALF, DoubleBlockHalf.UPPER), 3);
            }
        }
    }

    private boolean canGrowInto(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(this);
    }

    private boolean isLower(BlockState state) {
        return state.is(this) && state.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    private static boolean isDouble(int age) {
        return age >= DOUBLE_AGE;
    }

    private boolean canGrow(LevelReader level, BlockPos lowerPos, BlockState lowerState, int newAge) {
        return !this.isMaxAge(lowerState)
            && CropBlockInvoker.calcium$hasSufficientLight(level, lowerPos)
            && level.isInsideBuildHeight(lowerPos.above())
            && (!isDouble(newAge) || canGrowInto(level, lowerPos.above()));
    }

    private boolean isMaxAge(BlockState state) {
        return state.getValue(AGE) >= MAX_AGE;
    }

    private @Nullable PosAndState getLowerHalf(LevelReader level, BlockPos pos, BlockState state) {
        if (isLower(state)) {
            return new PosAndState(pos, state);
        }
        BlockPos lowerPos = pos.below();
        BlockState lowerState = level.getBlockState(lowerPos);
        return isLower(lowerState) ? new PosAndState(lowerPos, lowerState) : null;
    }

    @Override public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        PosAndState lowerHalf = this.getLowerHalf(level, pos, state);
        if (lowerHalf == null || lowerHalf.state.getValue(WAXED)) {
            return false;
        }
        return this.canGrow(level, lowerHalf.pos, lowerHalf.state, lowerHalf.state.getValue(AGE) + 1);
    }

    @Override public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        PosAndState lowerHalf = this.getLowerHalf(level, pos, state);
        if (lowerHalf != null) {
            this.grow(level, lowerHalf.state, lowerHalf.pos);
        }
    }

    private record PosAndState(BlockPos pos, BlockState state) {}

}