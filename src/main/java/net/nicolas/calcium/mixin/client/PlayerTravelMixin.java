package net.nicolas.calcium.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.nicolas.calcium.core.client.viewfinder.ViewfinderController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerTravelMixin {

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void calcium$holdPositionWhileChunksAreAway(Vec3 input, CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer player && ViewfinderController.shouldHoldPlayer(player)) {
            player.setDeltaMovement(Vec3.ZERO);
            ci.cancel();
        }
    }

}