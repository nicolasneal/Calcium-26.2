package net.nicolas.calcium.core.util;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class HitboxOverhang {

    private HitboxOverhang() {}

    public static BlockHitResult pick(Level level, ClipContext context, BlockHitResult hitResult) {
        Vec3 from = context.getFrom();
        Vec3 to = context.getTo();
        BlockHitResult[] best = {hitResult};
        LongOpenHashSet checked = new LongOpenHashSet();
        BlockPos.MutableBlockPos neighbourPos = new BlockPos.MutableBlockPos();
        BlockGetter.traverseBlocks(from, to, best, (current, pos) -> {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        neighbourPos.setWithOffset(pos, dx, dy, dz);
                        if (!checked.add(neighbourPos.asLong())) {
                            continue;
                        }
                        BlockState state = level.getBlockState(neighbourPos);
                        if (state.isAir()) {
                            continue;
                        }
                        VoxelShape shape = context.getBlockShape(state, level, neighbourPos);
                        if (!shape.isEmpty() && exceedsBlock(shape)) {
                            BlockHitResult candidate = level.clipWithInteractionOverride(from, to, neighbourPos.immutable(), shape, state);
                            if (candidate != null && isCloser(from, candidate, current[0])) {
                                current[0] = candidate;
                            }
                        }
                    }
                }
            }
            return null;
        }, current -> null);
        return best[0];
    }

    private static boolean exceedsBlock(VoxelShape shape) {
        for (Direction.Axis axis : Direction.Axis.VALUES) {
            if (shape.min(axis) < 0.0 || shape.max(axis) > 1.0) {
                return true;
            }
        }
        return false;
    }

    private static boolean isCloser(Vec3 from, BlockHitResult candidate, BlockHitResult current) {
        return current.getType() == HitResult.Type.MISS || from.distanceToSqr(candidate.getLocation()) < from.distanceToSqr(current.getLocation());
    }

}