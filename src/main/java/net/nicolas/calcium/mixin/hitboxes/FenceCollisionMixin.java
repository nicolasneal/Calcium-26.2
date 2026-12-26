package net.nicolas.calcium.mixin.hitboxes;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mixin({CrossCollisionBlock.class, WallBlock.class, FenceGateBlock.class})
public abstract class FenceCollisionMixin {

    @Unique private static final VoxelShape PLAYER_HEIGHT_LIMIT = Block.column(16.0, 0.0, 16.0);
    @Unique private static final Map<VoxelShape, VoxelShape> LOWERED_SHAPES = new ConcurrentHashMap<>();

    @ModifyReturnValue(method = "getCollisionShape", at = @At("RETURN"))
    private VoxelShape calcium$lowerCollisionForPlayers(VoxelShape original, BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if ((Object) this instanceof CrossCollisionBlock && !((Object) this instanceof FenceBlock)) {
            return original;
        }
        if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() instanceof Player) {
            return LOWERED_SHAPES.computeIfAbsent(original, shape -> Shapes.join(shape, PLAYER_HEIGHT_LIMIT, BooleanOp.AND));
        }
        return original;
    }

}