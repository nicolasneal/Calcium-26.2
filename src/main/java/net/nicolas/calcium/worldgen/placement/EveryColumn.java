package net.nicolas.calcium.worldgen.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

import java.util.function.Consumer;

public record EveryColumn() implements PlacementModifier {

    public static final MapCodec<EveryColumn> CODEC = MapCodec.unit(EveryColumn::new);

    @Override public void modify(PlacementContext context, RandomSource random, BlockPos pos, Consumer<BlockPos> output) {
        int minX = pos.getX() & ~15;
        int minZ = pos.getZ() & ~15;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                output.accept(new BlockPos(minX + x, pos.getY(), minZ + z));
            }
        }
    }

    @Override public InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain) {
        return new InclusiveRange<>(inputDomain.minInclusive(), inputDomain.maxInclusive() + 15);
    }

    @Override public MapCodec<EveryColumn> codec() {
        return CODEC;
    }

}