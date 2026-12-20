package net.nicolas.calcium.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.AbstractHugeMushroomFeature;
import net.minecraft.world.level.levelgen.feature.Feature;

import java.util.Optional;

public class StinkhornBlock extends GenericPlantBlock implements BonemealableBlock {

    private final ResourceKey<Feature> feature;

    public StinkhornBlock(ResourceKey<Feature> feature, Properties properties) {
        super(properties);
        this.feature = feature;
    }

    @Override public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        Optional<Holder.Reference<Feature>> holder = serverLevel.registryAccess().lookupOrThrow(Registries.FEATURE).get(this.feature);
        return holder.isPresent() && holder.get().value() instanceof AbstractHugeMushroomFeature mushroom && level.isInsideBuildHeight(pos.above(4 + mushroom.foliageRadius()));
    }

    @Override public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return random.nextFloat() < 0.4F;
    }

    @Override public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        Registry<Feature> registry = level.registryAccess().lookupOrThrow(Registries.FEATURE);
        Optional<Holder.Reference<Feature>> holder = registry.get(this.feature);
        if (holder.isEmpty()) {
            return;
        }
        level.removeBlock(pos, false);
        if (!holder.get().value().place(level, level.getChunkSource().getGenerator(), random, pos)) {
            level.setBlockAndUpdate(pos, state);
        }
    }

}