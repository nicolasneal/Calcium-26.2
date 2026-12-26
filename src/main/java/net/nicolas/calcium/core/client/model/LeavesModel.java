package net.nicolas.calcium.core.client.model;

import ca.fxco.moreculling.api.blockstate.MoreStateCulling;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadTransform;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.nicolas.calcium.core.client.performance.DistantFoliage;

import java.util.function.Predicate;

public final class LeavesModel extends WrapperBlockStateModel {

    private static final Direction[] DIRECTIONS = Direction.values();
    private static final int BURIED = 1 << DIRECTIONS.length;
    private static final boolean HAS_MORE_CULLING = FabricLoader.getInstance().isModLoaded("moreculling");
    private static final QuadTransform SOLID_FACES = quad -> {
        if (quad.cullFace() != null && quad.cullFace() == quad.nominalFace()) {
            quad.chunkLayer(ChunkSectionLayer.SOLID);
        }

        return true;
    };

    public LeavesModel(BlockStateModel wrapped) {
        super(wrapped);
    }

    @Override public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
        int visibility = getVisibility(level, pos, state);

        if (visibility == 0) {
            this.wrapped.emitQuads(emitter, level, pos, state, random, cullTest);
            return;
        }

        boolean buried = (visibility & BURIED) != 0;

        if (buried) {
            emitter.pushTransform(SOLID_FACES);
        }

        this.wrapped.emitQuads(emitter, level, pos, state, random, face -> face != null && (visibility & 1 << face.ordinal()) != 0 || cullTest.test(face));

        if (buried) {
            emitter.popTransform();
        }
    }

    @Override public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        Object key = this.wrapped.createGeometryKey(level, pos, state, random);
        return key == null ? null : new GeometryKey(key, getVisibility(level, pos, state));
    }

    private static int getVisibility(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        if (HAS_MORE_CULLING && MoreCullingLeaves.isCulling(state)) {
            return 0;
        }

        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        boolean distant = DistantFoliage.isDistant(level, pos);
        int visibility = BURIED;

        for (Direction direction : DIRECTIONS) {
            BlockState neighbor = level.getBlockState(neighborPos.setWithOffset(pos, direction));

            if (neighbor.getBlock() instanceof LeavesBlock) {
                if (isSameSection(pos, neighborPos) && (distant || isBuried(level, neighborPos, direction.getOpposite()))) {
                    visibility |= 1 << direction.ordinal();
                }
            } else if (!distant && !neighbor.isSolidRender()) {
                visibility &= ~BURIED;
            }
        }

        return visibility;
    }

    private static boolean isBuried(BlockAndTintGetter level, BlockPos.MutableBlockPos pos, Direction ignored) {
        for (Direction direction : DIRECTIONS) {
            if (direction != ignored) {
                BlockState neighbor = level.getBlockState(pos.move(direction));
                pos.move(direction.getOpposite());

                if (!(neighbor.getBlock() instanceof LeavesBlock) && !neighbor.isSolidRender()) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean isSameSection(BlockPos pos, BlockPos other) {
        return SectionPos.blockToSectionCoord(pos.getX()) == SectionPos.blockToSectionCoord(other.getX())
            && SectionPos.blockToSectionCoord(pos.getY()) == SectionPos.blockToSectionCoord(other.getY())
            && SectionPos.blockToSectionCoord(pos.getZ()) == SectionPos.blockToSectionCoord(other.getZ());
    }

    private record GeometryKey(Object wrapped, int visibility) {}

    private static final class MoreCullingLeaves {

        private static boolean isCulling(BlockState state) {
            return ((MoreStateCulling) state).moreculling$usesCustomShouldDrawFace();
        }

    }

}