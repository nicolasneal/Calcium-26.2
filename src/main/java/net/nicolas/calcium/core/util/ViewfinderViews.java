package net.nicolas.calcium.core.util;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.nicolas.calcium.block.entity.MonitorBlockEntity;
import net.nicolas.calcium.block.entity.ViewfinderBlockEntity;
import net.nicolas.calcium.core.network.ViewfinderViewStatePayload;
import net.nicolas.calcium.entity.ViewfinderViewer;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public final class ViewfinderViews {

    private static final double MAX_MONITOR_DISTANCE_SQ = 64.0;
    private static final int MAX_TICKET_RADIUS = 32;
    private static final int SIMULATION_RADIUS = 4;
    private static final int ENTITY_REFRESH_INTERVAL_TICKS = 10;

    private static final TicketType LOADING_TICKET = register("viewfinder_loading", TicketType.FLAG_LOADING);
    private static final TicketType SIMULATION_TICKET = register("viewfinder_simulation", TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION);

    public static class View {

        private final ServerLevel level;
        private final BlockPos monitorPos;
        private final BlockPos viewfinderPos;
        private boolean active;

        private View(ServerLevel level, BlockPos monitorPos, BlockPos viewfinderPos) {
            this.level = level;
            this.monitorPos = monitorPos;
            this.viewfinderPos = viewfinderPos;
        }

    }

    private ViewfinderViews() {}

    private static TicketType register(String name, int flags) {
        return Registry.register(BuiltInRegistries.TICKET_TYPE, Identifier.fromNamespaceAndPath("calcium", name), new TicketType(40L, flags));
    }

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tick(player);
            }
        });
    }

    public static void load(ServerLevel level, BlockPos viewfinderPos) {
        level.getChunkSource().addTicketWithRadius(LOADING_TICKET, ChunkPos.containing(viewfinderPos), 0);
    }

    public static @Nullable ChunkPos getViewCenter(ServerPlayer player) {
        View view = getActiveView(player);
        return view == null ? null : ChunkPos.containing(view.viewfinderPos);
    }

    public static Vec3 getViewPosition(ServerPlayer player, Vec3 original) {
        View view = getActiveView(player);
        return view == null ? original : Vec3.atCenterOf(view.viewfinderPos);
    }

    private static @Nullable View getActiveView(ServerPlayer player) {
        View view = ((ViewfinderViewer) player).calcium$getView();
        return view != null && view.active && view.level == player.level() ? view : null;
    }

    public static int getViewDistance(ServerPlayer player) {
        int serverViewDistance = player.level().getServer().getPlayerList().getViewDistance();
        return Math.clamp(player.requestedViewDistance(), 2, serverViewDistance);
    }

    public static void start(ServerPlayer player, BlockPos monitorPos) {
        stop(player, false);
        BlockPos linked = getViewablePos(player, player.level(), monitorPos);
        if (linked == null) {
            ServerPlayNetworking.send(player, new ViewfinderViewStatePayload(Optional.empty()));
            return;
        }
        ((ViewfinderViewer) player).calcium$setView(new View(player.level(), monitorPos, linked));
    }

    public static void stop(ServerPlayer player, boolean notify) {
        View view = ((ViewfinderViewer) player).calcium$getView();
        if (view == null) {
            return;
        }
        ((ViewfinderViewer) player).calcium$setView(null);
        if (view.active) {
            refreshTracking(player);
        }
        if (notify) {
            ServerPlayNetworking.send(player, new ViewfinderViewStatePayload(Optional.empty()));
        }
    }

    private static void tick(ServerPlayer player) {
        View view = ((ViewfinderViewer) player).calcium$getView();
        if (view == null) {
            return;
        }
        if (view.level != player.level() || !view.viewfinderPos.equals(getViewablePos(player, view.level, view.monitorPos))) {
            stop(player, true);
            return;
        }

        int viewDistance = getViewDistance(player);
        ChunkPos center = ChunkPos.containing(view.viewfinderPos);
        view.level.getChunkSource().addTicketWithRadius(LOADING_TICKET, center, Math.min(viewDistance + 2, MAX_TICKET_RADIUS));
        view.level.getChunkSource().addTicketWithRadius(SIMULATION_TICKET, center, SIMULATION_RADIUS);

        if (!view.active) {
            if (view.level.getBlockEntity(view.viewfinderPos) instanceof ViewfinderBlockEntity) {
                view.active = true;
                refreshTracking(player);
                ServerPlayNetworking.send(player, new ViewfinderViewStatePayload(Optional.of(view.viewfinderPos)));
            }
        } else if (player.tickCount % ENTITY_REFRESH_INTERVAL_TICKS == 0) {
            view.level.getChunkSource().move(player);
        }
    }

    public static @Nullable BlockPos getViewablePos(ServerPlayer player, ServerLevel level, BlockPos monitorPos) {
        if (!player.isAlive()
                || player.position().distanceToSqr(Vec3.atCenterOf(monitorPos)) > MAX_MONITOR_DISTANCE_SQ
                || !(level.getBlockEntity(monitorPos) instanceof MonitorBlockEntity monitor)
                || !monitor.getBlockState().getValue(BlockStateProperties.POWERED)
                || !monitor.canView()) {
            return null;
        }
        return monitor.getLocalLinkedPos();
    }

    private static void refreshTracking(ServerPlayer player) {
        ((ViewfinderTrackingAccess) player.level().getChunkSource().chunkMap).calcium$refreshTracking(player);
    }

}