package net.nicolas.calcium.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec2;
import net.nicolas.calcium.core.client.sound.EctoplasmSound;
import net.nicolas.calcium.block.ModBlocks;
import net.nicolas.calcium.mixin.accessors.ClientInputAccessor;
import net.nicolas.calcium.core.client.viewfinder.ViewfinderController;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class ClientPlayerEntityMixin {

    @Shadow @Final protected Minecraft minecraft;

    @Unique private boolean calcium$submergedInEctoplasm;

    @Inject(method = "updateIsUnderwater", at = @At("RETURN"))
    private void calcium$tickEctoplasmSounds(CallbackInfoReturnable<Boolean> cir) {

        LocalPlayer player = (LocalPlayer) (Object) this;
        boolean wasSubmerged = this.calcium$submergedInEctoplasm;
        FluidState state = player.level().getFluidState(BlockPos.containing(player.getEyePosition()));
        boolean isSubmerged = state.is(ModBlocks.ECTOPLASM_FLUID);
        this.calcium$submergedInEctoplasm = isSubmerged;

        if (!wasSubmerged && isSubmerged) {
            this.minecraft.getSoundManager().play(new EctoplasmSound(player));
            player.level().playLocalSound(
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMBIENT_UNDERWATER_ENTER,
                SoundSource.AMBIENT, 1.0F, 1.0F, false
            );
        } else if (wasSubmerged && !isSubmerged) {
            player.level().playLocalSound(
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMBIENT_UNDERWATER_EXIT,
                SoundSource.AMBIENT, 1.0F, 1.0F, false
            );
        }

    }

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = At.Shift.AFTER))
    private void calcium$suppressMovementForViewfinder(CallbackInfo ci) {
        if (!ViewfinderController.isActive()) {
            return;
        }
        LocalPlayer player = (LocalPlayer) (Object) this;
        player.input.keyPresses = Input.EMPTY;
        ((ClientInputAccessor) (Object) player.input).setMoveVector(Vec2.ZERO);
    }

}