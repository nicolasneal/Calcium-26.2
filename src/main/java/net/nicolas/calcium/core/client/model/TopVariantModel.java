package net.nicolas.calcium.core.client.model;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.Predicate;

public record TopVariantModel(BlockStateModel body, BlockStateModel top) implements BlockStateModel {

    private BlockStateModel select(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.above()).is(state.getBlock()) ? this.body : this.top;
    }

    @Override public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
        this.select(level, pos, state).emitQuads(emitter, level, pos, state, random, cullTest);
    }

    @Override public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return this.select(level, pos, state).createGeometryKey(level, pos, state, random);
    }

    @Override public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        return this.select(level, pos, state).particleMaterial(level, pos, state);
    }

    @Override public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return this.select(level, pos, state).materialFlags(level, pos, state, random);
    }

    @Override public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        this.body.collectParts(random, output);
    }

    @Override public Material.Baked particleMaterial() {
        return this.body.particleMaterial();
    }

    @Override public int materialFlags() {
        return this.body.materialFlags() | this.top.materialFlags();
    }

    public record Unbaked(SingleVariant.Unbaked body, SingleVariant.Unbaked top) implements CustomUnbakedBlockStateModel {

        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SingleVariant.Unbaked.CODEC.fieldOf("body").forGetter(Unbaked::body),
            SingleVariant.Unbaked.CODEC.fieldOf("top").forGetter(Unbaked::top)
        ).apply(instance, Unbaked::new));

        @Override public MapCodec<Unbaked> codec() {
            return CODEC;
        }

        @Override public BlockStateModel bake(ModelBaker baker) {
            return new TopVariantModel(this.body.bake(baker), this.top.bake(baker));
        }

        @Override public void resolveDependencies(ResolvableModel.Resolver resolver) {
            this.body.resolveDependencies(resolver);
            this.top.resolveDependencies(resolver);
        }

    }

}