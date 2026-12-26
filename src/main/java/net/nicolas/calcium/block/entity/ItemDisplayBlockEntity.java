package net.nicolas.calcium.block.entity;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.stream.IntStream;

public abstract class ItemDisplayBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {

    private final int[] slots;
    private NonNullList<ItemStack> stacks;

    protected ItemDisplayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, 1);
    }

    protected ItemDisplayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        this.stacks = NonNullList.withSize(slots, ItemStack.EMPTY);
        this.slots = IntStream.range(0, slots).toArray();
    }

    @Override public void setChanged() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        this.serverSideUpdateWhenChanged(this.level.registryAccess());
        if (this.needsToUpdateClientWhenChanged()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        }
        super.setChanged();
    }

    public boolean needsToUpdateClientWhenChanged() {
        return true;
    }

    public void clientSideUpdateWhenChanged(HolderLookup.Provider registries) {}

    public void serverSideUpdateWhenChanged(HolderLookup.Provider registries) {}

    public ItemStack getDisplayedItem() {
        return this.getItem(0);
    }

    public void setDisplayedItem(ItemStack stack) {
        this.setItem(0, stack);
    }

    public InteractionResult interactWithPlayerItem(Player player, InteractionHand hand, ItemStack stack) {
        return this.interactWithPlayerItem(player, hand, stack, 0);
    }

    public InteractionResult interactWithPlayerItem(Player player, InteractionHand hand, ItemStack handItem, int slot) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        boolean clientSide = this.level.isClientSide();
        if (handItem.isEmpty()) {
            ItemStack removed = this.removeItemNoUpdate(slot);
            if (removed.isEmpty()) {
                return InteractionResult.PASS;
            }
            this.onItemRemoved(player, removed, slot);
            if (clientSide) {
                this.clientSideUpdateWhenChanged(this.level.registryAccess());
            } else {
                this.returnRemovedItem(player, removed);
                this.playSound(this.getRemoveItemSound());
                this.setChanged();
            }
        } else if (this.canPlaceItem(slot, handItem)) {
            ItemStack added = handItem.copy();
            added.setCount(1);
            this.setItem(slot, added);
            handItem.consume(1, player);
            this.onItemAdded(player, added, slot);
            if (clientSide) {
                this.clientSideUpdateWhenChanged(this.level.registryAccess());
            } else {
                this.playSound(this.getAddItemSound());
            }
        } else {
            return InteractionResult.PASS;
        }
        return clientSide ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }

    protected void returnRemovedItem(Player player, ItemStack stack) {
        if (!player.addItem(stack)) {
            player.drop(stack, false, Prediction.SERVER_ONLY);
        }
    }

    private void playSound(@Nullable SoundEvent sound) {
        if (sound != null) {
            this.level.playSound(null, this.worldPosition, sound, SoundSource.BLOCKS, 1.0F, this.level.getRandom().nextFloat() * 0.10F + 0.95F);
        }
    }

    public void onItemRemoved(Player player, ItemStack stack, int slot) {
        this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.worldPosition, GameEvent.Context.of(player, this.getBlockState()));
    }

    public void onItemAdded(Player player, ItemStack stack, int slot) {
        this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.worldPosition, GameEvent.Context.of(player, this.getBlockState()));
        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, this.worldPosition, stack);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        }
    }

    public SoundEvent getAddItemSound() {
        return SoundEvents.ITEM_FRAME_ADD_ITEM;
    }

    public @Nullable SoundEvent getRemoveItemSound() {
        return null;
    }

    @Override protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        if (!this.tryLoadLootTable(input)) {
            this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
            ContainerHelper.loadAllItems(input, this.stacks);
        }
        if (this.level != null) {
            if (this.level.isClientSide()) {
                this.clientSideUpdateWhenChanged(this.level.registryAccess());
            } else {
                this.serverSideUpdateWhenChanged(this.level.registryAccess());
            }
        }
    }

    @Override protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.stacks);
        }
    }

    @Override public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override public int getContainerSize() {
        return this.stacks.size();
    }

    @Override public int getMaxStackSize() {
        return 1;
    }

    @Override public @Nullable AbstractContainerMenu createMenu(int id, Inventory player) {
        return null;
    }

    @Override protected Component getDefaultName() {
        return this.getBlockState().getBlock().getName();
    }

    @Override protected NonNullList<ItemStack> getItems() {
        return this.stacks;
    }

    @Override public void setItems(NonNullList<ItemStack> stacks) {
        this.stacks = stacks;
    }

    @Override public boolean canPlaceItem(int index, ItemStack stack) {
        return this.isEmpty();
    }

    @Override public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
        return false;
    }

    @Override public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return false;
    }

    @Override public int[] getSlotsForFace(Direction side) {
        return this.slots;
    }

}