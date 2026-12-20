package net.nicolas.calcium.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

public final class CoverLogsDecorator extends TreeDecorator {

    public static final MapCodec<CoverLogsDecorator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(decorator -> decorator.provider),
        Codec.floatRange(0.0F, 1.0F).fieldOf("from_height").forGetter(decorator -> decorator.fromHeight),
        Codec.BOOL.fieldOf("branches_only").orElse(false).forGetter(decorator -> decorator.branchesOnly)
    ).apply(instance, CoverLogsDecorator::new));

    private final Holder<BlockStateProvider> provider;
    private final float fromHeight;
    private final boolean branchesOnly;

    public CoverLogsDecorator(Holder<BlockStateProvider> provider, float fromHeight, boolean branchesOnly) {
        this.provider = provider;
        this.fromHeight = fromHeight;
        this.branchesOnly = branchesOnly;
    }

    @Override protected TreeDecoratorType<?> type() {
        return ModTrees.COVER_LOGS_DECORATOR;
    }

    @Override public void place(Context context) {
        if (context.logs().isEmpty()) {
            return;
        }

        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (BlockPos log : context.logs()) {
            minY = Math.min(minY, log.getY());
            maxY = Math.max(maxY, log.getY());
        }

        int startY = minY + Math.round((maxY - minY) * this.fromHeight);
        for (BlockPos log : context.logs()) {
            boolean vertical = context.checkBlock(log, state -> !state.hasProperty(BlockStateProperties.AXIS) || state.getValue(BlockStateProperties.AXIS) == Direction.Axis.Y);
            if ((!this.branchesOnly || !vertical) && (log.getY() >= startY || !vertical)) {
                for (Direction direction : Direction.values()) {
                    if (direction != Direction.DOWN || log.getY() > startY) {
                        BlockPos target = log.relative(direction);
                        if (context.isAir(target)) {
                            BlockState state = this.provider.value().getState(context.level(), context.random(), target);
                            if (state.hasProperty(BlockStateProperties.SNOWY)) {
                                state = state.setValue(BlockStateProperties.SNOWY, true);
                            }
                            context.setBlock(target, state);
                        }
                    }
                }
            }
        }
    }

}