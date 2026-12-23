package net.nicolas.calcium.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class GlowstoneOreBlock extends RedStoneOreBlock {

    private static final Direction[] DIRECTIONS = Direction.values();
    private static final DustParticleOptions GLOW_DUST = new DustParticleOptions(0xFFDB72, 1.0F);

    public GlowstoneOreBlock(Properties properties) {
        super(UniformInt.of(1, 5), properties);
    }

    @Override public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        interact(state, level, pos);
    }

    @Override public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!entity.isSteppingCarefully()) {
            interact(state, level, pos);
        }
    }

    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            spawnGlowParticles(level, pos);
        } else {
            interact(state, level, pos);
        }
        return stack.getItem() instanceof BlockItem && new BlockPlaceContext(player, hand, stack, hitResult).canPlace() ? InteractionResult.PASS : InteractionResult.SUCCESS;
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            spawnGlowParticles(level, pos);
        }
    }

    private static void interact(BlockState state, Level level, BlockPos pos) {
        spawnGlowParticles(level, pos);
        if (!state.getValue(LIT)) {
            level.setBlock(pos, state.setValue(LIT, true), 3);
        }
    }

    private static void spawnGlowParticles(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            RandomSource random = level.getRandom();
            for (Direction direction : DIRECTIONS) {
                BlockPos neighbourPos = pos.relative(direction);
                if (!level.getBlockState(neighbourPos).isSolidRender()) {
                    Direction.Axis axis = direction.getAxis();
                    double dx = axis == Direction.Axis.X ? 0.5 + 0.5625 * direction.getStepX() : random.nextFloat();
                    double dy = axis == Direction.Axis.Y ? 0.5 + 0.5625 * direction.getStepY() : random.nextFloat();
                    double dz = axis == Direction.Axis.Z ? 0.5 + 0.5625 * direction.getStepZ() : random.nextFloat();
                    level.addParticle(GLOW_DUST, pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz, 0.0, 0.0, 0.0);
                }
            }
        }
    }

}