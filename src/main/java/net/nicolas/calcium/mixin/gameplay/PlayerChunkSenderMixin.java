package net.nicolas.calcium.mixin.gameplay;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.world.level.ChunkPos;
import net.nicolas.calcium.core.util.ViewfinderViews;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerChunkSender.class)
public abstract class PlayerChunkSenderMixin {

    @ModifyExpressionValue(method = "sendNextChunks", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;chunkPosition()Lnet/minecraft/world/level/ChunkPos;"))
    private ChunkPos calcium$sendViewfinderChunksFirst(ChunkPos original, ServerPlayer player) {
        ChunkPos center = ViewfinderViews.getViewCenter(player);
        return center != null ? center : original;
    }

}