package net.nicolas.calcium.core.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.nicolas.calcium.block.entity.ViewfinderBlockEntity;
import net.nicolas.calcium.core.util.InventorySorter;
import net.nicolas.calcium.core.util.ViewfinderViews;
import net.nicolas.calcium.screen.ExtraSlotsAccess;

import java.util.ArrayList;
import java.util.List;

public final class ModNetworking {

    private static final double MAX_VIEWFINDER_ORIENTATION_DISTANCE_SQ = 64.0;

    private ModNetworking() {}

    public static void initialize() {
        PayloadTypeRegistry.serverboundPlay().register(RotateExtraSlotsPayload.TYPE, RotateExtraSlotsPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(RotateExtraSlotsPayload.TYPE, (payload, context) -> rotateExtraSlots(context.player()));

        PayloadTypeRegistry.serverboundPlay().register(SortInventoryPayload.TYPE, SortInventoryPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SortInventoryPayload.TYPE, (payload, context) -> InventorySorter.sort(context.player(), payload.containerId(), payload.hoveredSlot()));

        PayloadTypeRegistry.serverboundPlay().register(SetViewfinderOrientationPayload.TYPE, SetViewfinderOrientationPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SetViewfinderOrientationPayload.TYPE, (payload, context) -> setViewfinderOrientation(context.player(), payload));

        PayloadTypeRegistry.serverboundPlay().register(ViewfinderViewRequestPayload.TYPE, ViewfinderViewRequestPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ViewfinderViewRequestPayload.TYPE, (payload, context) -> payload.monitorPos().ifPresentOrElse(
                pos -> ViewfinderViews.start(context.player(), pos),
                () -> ViewfinderViews.stop(context.player(), false)
        ));
        PayloadTypeRegistry.clientboundPlay().register(ViewfinderViewStatePayload.TYPE, ViewfinderViewStatePayload.STREAM_CODEC);
        ViewfinderViews.initialize();

        PayloadTypeRegistry.clientboundPlay().register(OpenSnifferInventoryPayload.TYPE, OpenSnifferInventoryPayload.STREAM_CODEC);
    }

    private static void setViewfinderOrientation(ServerPlayer player, SetViewfinderOrientationPayload payload) {
        if (!Float.isFinite(payload.yaw()) || !Float.isFinite(payload.pitch()) || !Float.isFinite(payload.zoom())) {
            return;
        }

        if (payload.controllerPos().isPresent()) {
            if (!payload.pos().equals(ViewfinderViews.getViewablePos(player, player.level(), payload.controllerPos().get()))) {
                return;
            }
        } else if (player.position().distanceToSqr(Vec3.atCenterOf(payload.pos())) > MAX_VIEWFINDER_ORIENTATION_DISTANCE_SQ) {
            return;
        }

        if (player.level().getBlockEntity(payload.pos()) instanceof ViewfinderBlockEntity viewfinder) {
            viewfinder.setAim(payload.yaw(), Math.clamp(payload.pitch(), -90.0F, 90.0F), Math.clamp(payload.zoom(), 1.0F, 10.0F));
        }
    }

    private static void rotateExtraSlots(ServerPlayer player) {
        if (player.isSpectator()) {
            return;
        }

        Container extraSlots = ((ExtraSlotsAccess) player).calcium$getExtraSlots();
        Inventory inventory = player.getInventory();
        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(inventory.getItem(Inventory.SLOT_OFFHAND));
        for (int i = 0; i < 3; i++) {
            stacks.add(extraSlots.getItem(i));
        }
        stacks.removeIf(ItemStack::isEmpty);
        if (stacks.isEmpty()) {
            return;
        }
        stacks.addFirst(stacks.removeLast());
        inventory.setItem(Inventory.SLOT_OFFHAND, stacks.get(0));
        for (int i = 0; i < 3; i++) {
            extraSlots.setItem(i, i + 1 < stacks.size() ? stacks.get(i + 1) : ItemStack.EMPTY);
        }
    }

}