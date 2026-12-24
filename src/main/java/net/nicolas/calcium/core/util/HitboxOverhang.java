package net.nicolas.calcium.core.util;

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
        Search search = new Search(level, context, hitResult);
        BlockGetter.traverseBlocks(context.getFrom(), hitResult.getLocation(), search, Search::visit, current -> null);
        return search.best;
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

    private static final class Search {

        private final Level level;
        private final ClipContext context;
        private final BlockPos.MutableBlockPos previousPos = new BlockPos.MutableBlockPos();
        private final BlockPos.MutableBlockPos neighbourPos = new BlockPos.MutableBlockPos();
        private boolean started;
        private BlockHitResult best;

        private Search(Level level, ClipContext context, BlockHitResult hitResult) {
            this.level = level;
            this.context = context;
            this.best = hitResult;
        }

        private Object visit(BlockPos pos) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        this.neighbourPos.setWithOffset(pos, dx, dy, dz);
                        if (!this.isAlreadyChecked()) {
                            this.check();
                        }
                    }
                }
            }
            this.previousPos.set(pos);
            this.started = true;
            return null;
        }

        private boolean isAlreadyChecked() {
            return this.started
                && Math.abs(this.neighbourPos.getX() - this.previousPos.getX()) <= 1
                && Math.abs(this.neighbourPos.getY() - this.previousPos.getY()) <= 1
                && Math.abs(this.neighbourPos.getZ() - this.previousPos.getZ()) <= 1;
        }

        private void check() {
            BlockState state = this.level.getBlockState(this.neighbourPos);
            if (state.isAir() || state.isSolidRender()) {
                return;
            }
            VoxelShape shape = this.context.getBlockShape(state, this.level, this.neighbourPos);
            if (!shape.isEmpty() && exceedsBlock(shape)) {
                Vec3 from = this.context.getFrom();
                BlockHitResult candidate = this.level.clipWithInteractionOverride(from, this.context.getTo(), this.neighbourPos.immutable(), shape, state);
                if (candidate != null && isCloser(from, candidate, this.best)) {
                    this.best = candidate;
                }
            }
        }

    }

}