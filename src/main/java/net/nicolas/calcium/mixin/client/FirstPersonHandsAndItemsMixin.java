package net.nicolas.calcium.mixin.client;

import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.nicolas.calcium.core.client.HandRetraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItems.class)
public abstract class FirstPersonHandsAndItemsMixin {

    @Unique private float calcium$mainRetraction;
    @Unique private float calcium$oldMainRetraction;
    @Unique private float calcium$offRetraction;
    @Unique private float calcium$oldOffRetraction;

    @Inject(method = "tick", at = @At("TAIL"))
    private void calcium$updateRetraction(LocalPlayer player, CallbackInfo ci) {
        float[] targets = HandRetraction.targets(player);
        this.calcium$oldMainRetraction = this.calcium$mainRetraction;
        this.calcium$oldOffRetraction = this.calcium$offRetraction;
        this.calcium$mainRetraction = HandRetraction.approach(this.calcium$mainRetraction, targets[0]);
        this.calcium$offRetraction = HandRetraction.approach(this.calcium$offRetraction, targets[1]);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void calcium$applyRetraction(LocalPlayer player, float partialTicks, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
        state.mainHandHeight -= this.calcium$mainRetraction;
        state.oldMainHandHeight -= this.calcium$oldMainRetraction;
        state.offHandHeight -= this.calcium$offRetraction;
        state.oldOffHandHeight -= this.calcium$oldOffRetraction;
    }

}