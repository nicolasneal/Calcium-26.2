package net.nicolas.calcium.core.client.viewfinder;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.nicolas.calcium.block.entity.ViewfinderBlockEntity;
import net.nicolas.calcium.core.network.SetViewfinderOrientationPayload;
import net.nicolas.calcium.core.network.ViewfinderViewRequestPayload;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public final class ViewfinderController {

    private static final float MIN_ZOOM = 1.0F;
    private static final float MAX_ZOOM = 10.0F;
    private static final float ZOOM_STEP_FACTOR = 1.1F;
    private static final float ZOOM_SMOOTHING = 0.3F;
    private static final int SYNC_INTERVAL_TICKS = 4;

    private static @Nullable BlockPos activePos;
    private static @Nullable Level activeLevel;
    private static @Nullable BlockPos monitorPos;
    private static @Nullable BlockPos remoteViewfinderPos;
    private static boolean awaitingPlayerChunk;
    private static @Nullable CameraType previousCameraType;
    private static float panYaw;
    private static float panPitch;
    private static float zoom = MIN_ZOOM;
    private static float prevDisplayZoom = MIN_ZOOM;
    private static float displayZoom = MIN_ZOOM;
    private static int ticksSinceLastSync;

    private ViewfinderController() {}

    public static void startLooking(ViewfinderBlockEntity viewfinder) {
        if (!isActive() && monitorPos == null) {
            enterView(viewfinder);
        }
    }

    private static void enterView(ViewfinderBlockEntity viewfinder) {
        activePos = viewfinder.getBlockPos();
        activeLevel = viewfinder.getLevel();
        panYaw = viewfinder.getViewYaw();
        panPitch = viewfinder.getViewPitch();
        zoom = viewfinder.getZoom();
        prevDisplayZoom = zoom;
        displayZoom = zoom;
        ticksSinceLastSync = 0;
        previousCameraType = Minecraft.getInstance().options.getCameraType();
        Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }

    public static void tick() {
        if (!isActive()) {
            startPendingRemoteView();
            return;
        }
        prevDisplayZoom = displayZoom;
        displayZoom = Mth.lerp(ZOOM_SMOOTHING, displayZoom, zoom);
        ticksSinceLastSync++;
        if (ticksSinceLastSync >= SYNC_INTERVAL_TICKS) {
            ticksSinceLastSync = 0;
            sendOrientationUpdate();
        }
    }

    public static void requestRemoteView(BlockPos pos) {
        if (isActive() || monitorPos != null) {
            return;
        }
        monitorPos = pos;
        ClientPlayNetworking.send(new ViewfinderViewRequestPayload(Optional.of(pos)));
    }

    public static void onRemoteViewState(Optional<BlockPos> viewfinderPos) {
        if (monitorPos == null) {
            return;
        }
        if (viewfinderPos.isPresent()) {
            remoteViewfinderPos = viewfinderPos.get();
        } else {
            clearView();
        }
    }

    private static void startPendingRemoteView() {
        Level level = Minecraft.getInstance().level;
        if (remoteViewfinderPos != null && level != null && level.getBlockEntity(remoteViewfinderPos) instanceof ViewfinderBlockEntity viewfinder) {
            enterView(viewfinder);
        }
    }

    public static boolean isRemoteViewStarted() {
        return remoteViewfinderPos != null;
    }

    public static boolean shouldHoldPlayer(LocalPlayer player) {
        if (isRemoteViewStarted()) {
            return true;
        }
        if (awaitingPlayerChunk && player.level().getChunkSource().getChunk(player.chunkPosition().x(), player.chunkPosition().z(), ChunkStatus.FULL, false) != null) {
            awaitingPlayerChunk = false;
        }
        return awaitingPlayerChunk;
    }

    private static void sendOrientationUpdate() {
        if (activePos != null) {
            ClientPlayNetworking.send(new SetViewfinderOrientationPayload(activePos, panYaw, panPitch, zoom, Optional.ofNullable(monitorPos)));
        }
    }

    public static void addMouseDelta(double xo, double yo) {
        float xDelta = (float) yo * 0.15F;
        float yDelta = (float) xo * 0.15F;
        panPitch = Math.clamp(panPitch + xDelta, -90.0F, 90.0F);
        panYaw += yDelta;
    }

    public static void addZoom(double delta) {
        float factor = (float) Math.pow(ZOOM_STEP_FACTOR, Math.signum(delta));
        zoom = Math.clamp(zoom * factor, MIN_ZOOM, MAX_ZOOM);
    }

    public static float getPanYaw() {
        return panYaw;
    }

    public static float getPanPitch() {
        return panPitch;
    }

    public static float getZoom() {
        return zoom;
    }

    public static float getRenderZoom(float partialTicks) {
        return Mth.lerp(partialTicks, prevDisplayZoom, displayZoom);
    }

    public static void stopLooking() {
        sendOrientationUpdate();
        if (monitorPos != null) {
            ClientPlayNetworking.send(new ViewfinderViewRequestPayload(Optional.empty()));
        }
        clearView();
    }

    private static void clearView() {
        if (isRemoteViewStarted()) {
            awaitingPlayerChunk = true;
        }
        activePos = null;
        activeLevel = null;
        monitorPos = null;
        remoteViewfinderPos = null;
        if (previousCameraType != null) {
            Minecraft.getInstance().options.setCameraType(previousCameraType);
            previousCameraType = null;
        }
    }

    public static void reset() {
        clearView();
        awaitingPlayerChunk = false;
    }

    public static boolean isActive() {
        return activePos != null;
    }

    public static @Nullable ViewfinderBlockEntity getActiveViewfinder() {
        if (activeLevel == null || activePos == null) {
            return null;
        }
        if (activeLevel.getBlockEntity(activePos) instanceof ViewfinderBlockEntity viewfinder) {
            return viewfinder;
        }
        return null;
    }

}