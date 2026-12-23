package net.nicolas.calcium.worldgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

import java.util.function.Consumer;

public record EveryColumn(int margin) implements PlacementModifier {

    public static final MapCodec<EveryColumn> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.intRange(0, 16).optionalFieldOf("margin", 0).forGetter(EveryColumn::margin)
    ).apply(instance, EveryColumn::new));

    @Override public void modify(PlacementContext context, RandomSource random, BlockPos pos, Consumer<BlockPos> output) {
        int minX = pos.getX() & ~15;
        int minZ = pos.getZ() & ~15;
        for (int x = -this.margin; x < 16 + this.margin; x++) {
            for (int z = -this.margin; z < 16 + this.margin; z++) {
                output.accept(new BlockPos(minX + x, pos.getY(), minZ + z));
            }
        }
    }

    @Override public InclusiveRange<Integer> modifyXzDomain(InclusiveRange<Integer> inputDomain) {
        return new InclusiveRange<>(inputDomain.minInclusive() - this.margin, inputDomain.maxInclusive() + 15 + this.margin);
    }

    @Override public MapCodec<EveryColumn> codec() {
        return CODEC;
    }

}