package net.nicolas.calcium.mixin.gameplay;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {

    @Shadow public abstract void turnToBaseBlock(Entity entity, BlockState state, Level level, BlockPos pos);

    @Invoker("isNearWater")
    private static boolean calcium$isNearWater(LevelReader level, BlockPos pos) {
        throw new AssertionError();
    }

    @Invoker("shouldMaintainFarmland")
    private static boolean calcium$shouldMaintainFarmland(BlockGetter level, BlockPos pos) {
        throw new AssertionError();
    }

    @WrapOperation(method = "fallOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/FarmlandBlock;turnToBaseBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private void calcium$preventTrampling(FarmlandBlock instance, Entity entity, BlockState state, Level level, BlockPos pos, Operation<Void> original) {
    }

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void calcium$onRandomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        int i = state.getValue(FarmlandBlock.MOISTURE);

        if (!calcium$isNearWater(level, pos) && !level.isRainingAt(pos.above())) {
            if (i > 0) {
                level.setBlock(pos, state.setValue(FarmlandBlock.MOISTURE, i - 1), 2);
            } else if (!calcium$shouldMaintainFarmland(level, pos)) {
                this.turnToBaseBlock(null, state, level, pos);
            }
        } else if (i < 7) {
            level.setBlock(pos, state.setValue(FarmlandBlock.MOISTURE, i + 1), 2);
        }

        ci.cancel();
    }

}