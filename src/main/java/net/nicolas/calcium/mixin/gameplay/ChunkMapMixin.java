package net.nicolas.calcium.mixin.gameplay;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.nicolas.calcium.core.util.ViewfinderTrackingAccess;
import net.nicolas.calcium.core.util.ViewfinderViews;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin implements ViewfinderTrackingAccess {

    @Shadow private void updateChunkTracking(ServerPlayer player) {}

    @Shadow private void applyChunkTrackingView(ServerPlayer player, ChunkTrackingView next) {}

    @Shadow public abstract void move(ServerPlayer player);

    @Inject(method = "updateChunkTracking", at = @At("HEAD"), cancellable = true)
    private void calcium$trackViewfinderChunks(ServerPlayer player, CallbackInfo ci) {
        ChunkPos center = ViewfinderViews.getViewCenter(player);
        if (center == null) {
            return;
        }
        int viewDistance = ViewfinderViews.getViewDistance(player);
        if (!(player.getChunkTrackingView() instanceof ChunkTrackingView.Positioned view && view.center().equals(center) && view.viewDistance() == viewDistance)) {
            this.applyChunkTrackingView(player, ChunkTrackingView.of(center, viewDistance));
        }
        ci.cancel();
    }

    @Override public void calcium$refreshTracking(ServerPlayer player) {
        this.updateChunkTracking(player);
        this.move(player);
    }

}