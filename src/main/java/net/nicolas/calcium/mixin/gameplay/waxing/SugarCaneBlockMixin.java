package net.nicolas.calcium.mixin.gameplay.waxing;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.nicolas.calcium.event.CropWaxing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SugarCaneBlock.class)
public abstract class SugarCaneBlockMixin extends Block implements CropWaxing.Waxable, BonemealableBlock {

    protected SugarCaneBlockMixin(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void calcium$addWaxedDefault(BlockBehaviour.Properties properties, CallbackInfo ci) {
        this.registerDefaultState(this.defaultBlockState().setValue(WAXED, false));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void calcium$addWaxedProperty(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(WAXED);
    }

    @Override public boolean canBeWaxed(BlockGetter level, BlockPos pos, BlockState state) {
        return CropWaxing.isTopOfStack(level, pos, this);
    }

    @ModifyReturnValue(method = "updateShape", at = @At("RETURN"))
    private BlockState calcium$clearWaxWhenNoLongerTop(BlockState original, BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        return CropWaxing.clearWaxWhenCovered(original, this, directionToNeighbour, neighbourState);
    }

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void calcium$freezeGrowth(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (state.getValue(WAXED)) {
            ci.cancel();
        }
    }

    @Override public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos top = this.calcium$findTop(level, pos);
        return !level.getBlockState(top).getValue(WAXED) && level.isEmptyBlock(top.above()) && this.calcium$height(level, top) < 3;
    }

    @Override public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos top = this.calcium$findTop(level, pos);
        level.setBlock(top, level.getBlockState(top).setValue(SugarCaneBlock.AGE, 0), 260);
        level.setBlockAndUpdate(top.above(), this.defaultBlockState());
    }

    @Unique private BlockPos calcium$findTop(LevelReader level, BlockPos pos) {
        while (level.getBlockState(pos.above()).is(this)) {
            pos = pos.above();
        }
        return pos;
    }

    @Unique private int calcium$height(LevelReader level, BlockPos top) {
        int height = 1;
        while (level.getBlockState(top.below(height)).is(this)) {
            height++;
        }
        return height;
    }

}