package net.nicolas.calcium.event;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;

    // This class encodes Crop Waxing, the feature where right-clicking a crop with a honeycomb freezes it in
    // its current growth stage and disables harvesting in the case of crops like Sweet Berry Bush or Azureberry Vines.
    // An axe scrapes the wax back off, mirroring how copper blocks are unwaxed.

public class CropWaxing {

    public interface Waxable {

        BooleanProperty WAXED = BooleanProperty.create("waxed");
        default boolean canBeWaxed(BlockState state) { return true; }
        default boolean canBeWaxed(BlockGetter level, BlockPos pos, BlockState state) { return this.canBeWaxed(state); }
        default void onWaxed(ServerLevel level, BlockPos pos, BlockState waxedState) {}
        default void onUnwaxed(ServerLevel level, BlockPos pos, BlockState unwaxedState) {}

    }

    public static boolean isTopOfStack(BlockGetter level, BlockPos pos, Block block) {
        return !level.getBlockState(pos.above()).is(block);
    }

    public static BlockState clearWaxWhenCovered(BlockState original, Block block, Direction directionToNeighbour, BlockState neighbourState) {
        if (directionToNeighbour == Direction.UP && neighbourState.is(block) && original.is(block) && original.getValue(Waxable.WAXED)) {
            return original.setValue(Waxable.WAXED, false);
        }
        return original;
    }

    public static void registerEvents() {

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {

            BlockPos pos = hitResult.getBlockPos();
            BlockState state = world.getBlockState(pos);
            ItemStack itemStack = player.getItemInHand(hand);

            if (!(state.getBlock() instanceof Waxable) || player.isSpectator() || !player.mayBuild()) {
                return InteractionResult.PASS;
            }

            if (!state.getValue(Waxable.WAXED) && itemStack.is(Items.HONEYCOMB) && ((Waxable) state.getBlock()).canBeWaxed(world, pos, state)) {
                if (world instanceof ServerLevel serverLevel) {
                    waxBlock(serverLevel, player, pos, state, itemStack);
                }
                world.playSound(player, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
                world.levelEvent(player, LevelEvent.PARTICLES_WAX_ON, pos, 0);
                return InteractionResult.SUCCESS;
            }

            if (state.getValue(Waxable.WAXED) && itemStack.is(ItemTags.AXES)) {
                if (world instanceof ServerLevel serverLevel) {
                    unwaxBlock(serverLevel, player, hand, pos, state, itemStack);
                }
                world.playSound(player, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
                world.levelEvent(player, LevelEvent.PARTICLES_WAX_OFF, pos, 0);
                return InteractionResult.SUCCESS;
            }

            return InteractionResult.PASS;

        });

    }

    private static void waxBlock(ServerLevel level, Player player, BlockPos pos, BlockState state, ItemStack itemStack) {

        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, itemStack);
        }

        if (!player.getAbilities().instabuild) {
            itemStack.shrink(1);
        }

        BlockState waxedState = state.setValue(Waxable.WAXED, true);
        level.setBlock(pos, waxedState, 11);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, waxedState));
        ((Waxable) waxedState.getBlock()).onWaxed(level, pos, waxedState);

    }

    private static void unwaxBlock(ServerLevel level, Player player, InteractionHand hand, BlockPos pos, BlockState state, ItemStack itemStack) {

        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, itemStack);
        }

        itemStack.hurtAndBreak(1, player, hand);

        BlockState unwaxedState = state.setValue(Waxable.WAXED, false);
        level.setBlock(pos, unwaxedState, 11);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, unwaxedState));
        ((Waxable) unwaxedState.getBlock()).onUnwaxed(level, pos, unwaxedState);

    }

}