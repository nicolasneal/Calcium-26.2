package net.nicolas.calcium.mixin.hitboxes.plants;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin({FlowerBedBlock.class, LeafLitterBlock.class})
public abstract class FlowerBedBlockMixin {

    @Unique private static final Map<VoxelShape, VoxelShape> CALCIUM_RAISED_SHAPES = new ConcurrentHashMap<>();

    @Inject(method = "getShape", at = @At("RETURN"), cancellable = true)
    private void calcium$raiseShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        cir.setReturnValue(CALCIUM_RAISED_SHAPES.computeIfAbsent(cir.getReturnValue(), shape -> {
            AABB bounds = shape.bounds();
            return Shapes.create(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY + 0.0625, bounds.maxZ);
        }));
    }

}