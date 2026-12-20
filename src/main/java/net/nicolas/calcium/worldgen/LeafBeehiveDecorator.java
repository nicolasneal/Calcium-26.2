package net.nicolas.calcium.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import java.util.List;

public final class LeafBeehiveDecorator extends TreeDecorator {

    private static final int LOWEST_LEAVES = 4;

    public static final MapCodec<LeafBeehiveDecorator> CODEC = Codec.floatRange(0.0F, 1.0F).fieldOf("probability").xmap(LeafBeehiveDecorator::new, decorator -> decorator.probability);

    private final float probability;

    public LeafBeehiveDecorator(float probability) {
        this.probability = probability;
    }

    @Override protected TreeDecoratorType<?> type() {
        return ModTrees.LEAF_BEEHIVE_DECORATOR;
    }

    @Override public void place(Context context) {
        if (context.logs().isEmpty() || context.leaves().isEmpty() || context.random().nextFloat() >= this.probability) {
            return;
        }

        List<BlockPos> lowest = context.leaves().stream().filter(leaf -> Direction.Plane.HORIZONTAL.stream().anyMatch(direction -> context.logs().contains(leaf.relative(direction)))).limit(LOWEST_LEAVES).toList();
        if (lowest.isEmpty()) {
            return;
        }

        BlockPos pos = lowest.get(context.random().nextInt(lowest.size()));
        BlockPos log = context.logs().getFirst();
        Direction facing = Direction.getApproximateNearest(pos.getX() - log.getX(), 0, pos.getZ() - log.getZ());
        context.setBlock(pos, Blocks.BEE_NEST.defaultBlockState().setValue(BeehiveBlock.FACING, facing));
        context.level().getBlockEntity(pos, BlockEntityTypes.BEEHIVE).ifPresent(beehive -> {
            int bees = 2 + context.random().nextInt(2);
            for (int i = 0; i < bees; i++) {
                beehive.storeBee(BeehiveBlockEntity.Occupant.create(context.random().nextInt(599)));
            }
        });
    }

}