package net.nicolas.calcium.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.nicolas.calcium.block.ModBlocks;
import net.nicolas.calcium.block.custom.MonitorBlock;
import net.nicolas.calcium.core.client.monitor.MonitorStaticSoundHandler;
import net.nicolas.calcium.core.util.ViewfinderViews;
import net.nicolas.calcium.item.ModItems;
import net.nicolas.calcium.sound.ModSoundGroups;
import org.jspecify.annotations.Nullable;

public class MonitorBlockEntity extends ItemDisplayBlockEntity {

    private @Nullable GlobalPos verifiedLink;

    public MonitorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.MONITOR_BLOCK_ENTITY, pos, state);
    }

    @Override public boolean canPlaceItem(int index, ItemStack stack) {
        return this.isEmpty() && stack.is(ModItems.SIGNAL_CARD);
    }

    @Override public SoundEvent getAddItemSound() {
        return ModSoundGroups.SIGNAL_CARD_INSERT;
    }

    @Override public @Nullable SoundEvent getRemoveItemSound() {
        return ModSoundGroups.SIGNAL_CARD_EJECT;
    }

    @Override protected void returnRemovedItem(Player player, ItemStack stack) {
        Vec3 spawnPos = Vec3.atLowerCornerWithOffset(this.worldPosition, 0.5, 1.01, 0.5).offsetRandomXZ(this.level.getRandom(), 0.7F);
        ItemEntity entity = new ItemEntity(this.level, spawnPos.x(), spawnPos.y(), spawnPos.z(), stack);
        entity.setDefaultPickUpDelay();
        this.level.addFreshEntity(entity);
    }

    public @Nullable GlobalPos getLinkedPos() {
        return this.getDisplayedItem().get(ModItems.LINKED_FEED);
    }

    public @Nullable BlockPos getLocalLinkedPos() {
        GlobalPos linked = getLinkedPos();
        return linked != null && this.level != null && linked.dimension() == this.level.dimension() ? linked.pos() : null;
    }

    public boolean canView() {
        BlockPos linked = getLocalLinkedPos();
        return linked != null && (this.level.isClientSide() || !this.level.isLoaded(linked) || getLinkedViewfinder() != null);
    }

    public @Nullable ViewfinderBlockEntity getLinkedViewfinder() {
        BlockPos linked = getLocalLinkedPos();
        return linked != null && this.level.getBlockEntity(linked) instanceof ViewfinderBlockEntity viewfinder ? viewfinder : null;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MonitorBlockEntity monitor) {
        if (level.isClientSide()) {
            MonitorStaticSoundHandler.tick(monitor);
        } else {
            GlobalPos linked = monitor.getLinkedPos();
            BlockPos localPos = monitor.getLocalLinkedPos();
            if (localPos != null && !level.isLoaded(localPos)) {
                if (!linked.equals(monitor.verifiedLink)) {
                    ViewfinderViews.load((ServerLevel) level, localPos);
                }
                return;
            }
            monitor.verifiedLink = linked;
            BlockState updated = state.setValue(MonitorBlock.HAS_CARD, !monitor.getDisplayedItem().isEmpty()).setValue(MonitorBlock.CONNECTED, monitor.getLinkedViewfinder() != null);
            if (updated != state) {
                level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
            }
        }
    }

}