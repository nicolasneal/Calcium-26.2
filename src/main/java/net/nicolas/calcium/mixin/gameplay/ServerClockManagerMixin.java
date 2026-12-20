package net.nicolas.calcium.mixin.gameplay;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.clock.ClockState;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.nicolas.calcium.core.util.DayCycle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerClockManager.class)
public abstract class ServerClockManagerMixin {

    @Shadow public abstract ServerClockManager.ServerClockInstance getInstance(Holder<WorldClock> definition);

    @Inject(method = "init", at = @At("RETURN"))
    private void calcium$applyDayCycleRate(MinecraftServer server, CallbackInfo ci) {
        Holder<WorldClock> overworld = server.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD);
        ServerClockManager.ServerClockInstance instance = this.getInstance(overworld);
        instance.loadFrom(new ClockState(instance.totalTicks(), instance.partialTick(), DayCycle.BASE_RATE, instance.isPaused()));
    }

}