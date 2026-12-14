package net.nicolas.calcium.mixin.hitboxes.plants;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseCoralFanBlock;
import net.minecraft.world.level.block.BaseCoralPlantBlock;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CoralPlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin({BaseCoralPlantTypeBlock.class, BaseCoralPlantBlock.class, CoralPlantBlock.class, BaseCoralFanBlock.class, BaseCoralWallFanBlock.class})
public abstract class CoralMixin {

    @Unique private static final VoxelShape CORAL_SHAPE = Block.column(14.0, 0.0, 15.0);
    @Unique private static final VoxelShape CORAL_FAN_SHAPE = Block.column(14.0, 0.0, 5.0);
    @Unique private static final Map<Direction, VoxelShape> CORAL_WALL_FAN_SHAPES = Shapes.rotateHorizontal(Block.boxZ(16.0, 8.0, 5.0, 16.0));

    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    private void calcium$coralShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        Object self = this;
        if (self instanceof BaseCoralWallFanBlock) {
            cir.setReturnValue(CORAL_WALL_FAN_SHAPES.get(state.getValue(BaseCoralWallFanBlock.FACING)));
        } else if (self instanceof BaseCoralFanBlock) {
            cir.setReturnValue(CORAL_FAN_SHAPE);
        } else {
            cir.setReturnValue(CORAL_SHAPE);
        }
    }

}