package net.nicolas.calcium.mixin.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.levelgen.feature.treedecorators.CocoaDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(CocoaDecorator.class)
public abstract class CocoaDecoratorMixin {

    @Shadow @Final private float probability;

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void calcium$placeAboveBottomLog(TreeDecorator.Context context, CallbackInfo ci) {
        ci.cancel();
        RandomSource random = context.random();
        if (random.nextFloat() >= this.probability) {
            return;
        }
        List<BlockPos> logs = context.logs();
        if (logs.isEmpty()) {
            return;
        }
        int treeY = logs.getFirst().getY();
        for (BlockPos pos : logs) {
            int height = pos.getY() - treeY;
            if (height < 2 || height > 4) {
                continue;
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                if (random.nextFloat() <= 0.25F) {
                    Direction opposite = direction.getOpposite();
                    BlockPos cocoaPos = pos.offset(opposite.getStepX(), 0, opposite.getStepZ());
                    if (context.isAir(cocoaPos)) {
                        context.setBlock(cocoaPos, Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.AGE, random.nextInt(3)).setValue(CocoaBlock.FACING, direction));
                    }
                }
            }
        }
    }

}