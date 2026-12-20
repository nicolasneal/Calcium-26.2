package net.nicolas.calcium.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.nicolas.calcium.block.ModFluids;
import net.nicolas.calcium.item.ModItems;
import org.jspecify.annotations.Nullable;

public final class LoggingHelper {

    public static final EnumProperty<LoggedFluid> LOGGED_FLUID = EnumProperty.create("logged_fluid", LoggedFluid.class);

    private LoggingHelper() {}

    public static void addProperties(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOGGED_FLUID);
    }

    public static BlockState unlogged(BlockState state) {
        return state.setValue(LOGGED_FLUID, LoggedFluid.NONE);
    }

    public static BlockState withLogged(BlockState state, LevelReader level, BlockPos pos) {
        FluidState fluidState = level.getFluidState(pos);
        return state.setValue(LOGGED_FLUID, loggedFluidOf(fluidState));
    }

    public static void scheduleTick(ScheduledTickAccess ticks, LevelReader level, BlockPos pos, BlockState state) {
        switch (state.getValue(LOGGED_FLUID)) {
            case LAVA -> ticks.scheduleTick(pos, Fluids.LAVA, Fluids.LAVA.getTickDelay(level));
            case ECTOPLASM -> ticks.scheduleTick(pos, ModFluids.ECTOPLASM, ModFluids.ECTOPLASM.getTickDelay(level));
            default -> {}
        }
    }

    public static FluidState fluidState(BlockState state, FluidState fallback) {
        return switch (state.getValue(LOGGED_FLUID)) {
            case LAVA -> Fluids.LAVA.getSource();
            case ECTOPLASM -> ModFluids.ECTOPLASM.getSource();
            default -> fallback;
        };
    }

    public static boolean canPlaceLiquid(BlockState state, FluidState fluidState) {
        return !isLogged(state) && withFluid(state, fluidState) != null;
    }

    public static boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {

        if (isLogged(state)) {
            return false;
        }

        BlockState logged = withFluid(state, fluidState);
        if (logged == null) {
            return false;
        }

        if (!level.isClientSide()) {
            level.setBlock(pos, logged, 3);
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
        }

        return true;

    }

    public static ItemStack pickupBlock(@Nullable LivingEntity user, LevelAccessor level, BlockPos pos, BlockState state) {

        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            return drain(user, level, pos, state.setValue(BlockStateProperties.WATERLOGGED, false), Fluids.WATER, Items.WATER_BUCKET);
        }

        return switch (state.getValue(LOGGED_FLUID)) {
            case LAVA -> drain(user, level, pos, unlogged(state), Fluids.LAVA, Items.LAVA_BUCKET);
            case ECTOPLASM -> drain(user, level, pos, unlogged(state), ModFluids.ECTOPLASM, ModItems.ECTOPLASM_BUCKET);
            default -> ItemStack.EMPTY;
        };

    }

    private static boolean isLogged(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) || state.getValue(LOGGED_FLUID) != LoggedFluid.NONE;
    }

    private static LoggedFluid loggedFluidOf(FluidState fluidState) {
        if (fluidState.isSourceOfType(Fluids.LAVA)) {
            return LoggedFluid.LAVA;
        }
        return fluidState.isSourceOfType(ModFluids.ECTOPLASM) ? LoggedFluid.ECTOPLASM : LoggedFluid.NONE;
    }

    private static @Nullable BlockState withFluid(BlockState state, FluidState fluidState) {
        if (fluidState.isSourceOfType(Fluids.WATER)) {
            return state.setValue(BlockStateProperties.WATERLOGGED, true);
        }
        LoggedFluid fluid = loggedFluidOf(fluidState);
        return fluid == LoggedFluid.NONE ? null : state.setValue(LOGGED_FLUID, fluid);
    }

    private static ItemStack drain(@Nullable LivingEntity user, LevelAccessor level, BlockPos pos, BlockState dried, Fluid fluid, Item bucket) {
        level.setBlock(pos, dried, 3);
        if (!dried.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
        playPickupSound(user, level, pos, fluid);
        return new ItemStack(bucket);
    }

    private static void playPickupSound(@Nullable LivingEntity user, LevelAccessor level, BlockPos pos, Fluid fluid) {
        fluid.getPickupSound().ifPresent(sound -> {
            if (user != null) {
                user.playSound(sound, 1.0F, 1.0F);
            } else {
                level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        });
    }

}