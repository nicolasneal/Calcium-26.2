package net.nicolas.calcium.core.client.model;

import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadTransform;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SegmentableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.nicolas.calcium.core.client.performance.DistantFoliage;

import java.util.function.Predicate;

public final class SmallPlantModel extends WrapperBlockStateModel {

    public SmallPlantModel(BlockStateModel wrapped) {
        super(wrapped);
    }

    @Override public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
        if (!DistantFoliage.isDistant(level, pos)) {
            this.wrapped.emitQuads(emitter, level, pos, state, random, cullTest);
            return;
        }

        emitter.pushTransform(new Simplifier(state.getBlock() instanceof SegmentableBlock));
        this.wrapped.emitQuads(emitter, level, pos, state, random, cullTest);
        emitter.popTransform();
    }

    @Override public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        Object key = this.wrapped.createGeometryKey(level, pos, state, random);
        return key == null || !DistantFoliage.isDistant(level, pos) ? key : new DistantKey(key);
    }

    private record DistantKey(Object wrapped) {}

    private static final class Simplifier implements QuadTransform {

        private static final float DOWNWARD = -0.9F;
        private static final float DIAGONAL = 0.5F;
        private static final float UPRIGHT = 0.5F;

        private final boolean flat;
        private boolean hasCross;
        private float minU;
        private float maxU;
        private float minV;
        private float maxV;

        private Simplifier(boolean flat) {
            this.flat = flat;
        }

        @Override public boolean transform(MutableQuadView quad) {
            float x = Math.abs(quad.faceNormal().x());
            float y = quad.faceNormal().y();
            float z = Math.abs(quad.faceNormal().z());

            if (y < DOWNWARD || this.flat && Math.abs(y) < UPRIGHT) {
                return false;
            }

            if (x > DIAGONAL && z > DIAGONAL) {
                this.addCross(quad);
                return true;
            }

            return !this.hasCross || Math.abs(y) > UPRIGHT || !this.repeatsCross(quad);
        }

        private void addCross(QuadView quad) {
            if (this.hasCross) {
                return;
            }

            this.hasCross = true;
            this.minU = Math.min(quad.u(0), quad.u(2));
            this.maxU = Math.max(quad.u(0), quad.u(2));
            this.minV = Math.min(quad.v(0), quad.v(2));
            this.maxV = Math.max(quad.v(0), quad.v(2));
        }

        private boolean repeatsCross(QuadView quad) {
            float u = (quad.u(0) + quad.u(2)) / 2;
            float v = (quad.v(0) + quad.v(2)) / 2;
            return u > this.minU && u < this.maxU && v > this.minV && v < this.maxV;
        }

    }

}