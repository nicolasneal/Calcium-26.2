package net.nicolas.calcium.mixin.gameplay;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.gamerules.GameRules;
import net.nicolas.calcium.core.util.DayCycle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @Shadow @Final private SleepStatus sleepStatus;

    @Shadow protected abstract void wakeUpAllPlayers();

    @Unique private int calcium$asleepTicks;
    @Unique private double calcium$effectCarry;

    @WrapOperation(method = "tickPrecipitation", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;shouldFreeze(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean calcium$noRandomFreezing(Biome biome, LevelReader level, BlockPos pos, Operation<Boolean> original) {
        return false;
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/SleepStatus;areEnoughDeepSleeping(ILjava/util/List;)Z"))
    private boolean calcium$noInstantNightSkip(SleepStatus status, int percentage, List<ServerPlayer> players, Operation<Boolean> original) {
        return false;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void calcium$smoothSleep(BooleanSupplier haveTime, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (!Level.OVERWORLD.equals(level.dimension())) {
            return;
        }
        Optional<Holder<WorldClock>> clock = level.dimensionType().defaultClock();
        if (clock.isEmpty() || !level.getGameRules().get(GameRules.ADVANCE_TIME) || !level.tickRateManager().runsNormally()) {
            return;
        }
        boolean everyoneAsleep = level.canSleepThroughNights() && this.sleepStatus.areEnoughSleeping(100);
        if (!everyoneAsleep && this.calcium$asleepTicks == 0) {
            return;
        }
        ServerClockManager clocks = level.getServer().clockManager();
        if (!everyoneAsleep) {
            this.calcium$asleepTicks = 0;
            this.calcium$effectCarry = 0.0;
            clocks.setRate(clock.get(), DayCycle.BASE_RATE);
            return;
        }
        this.calcium$asleepTicks++;
        ServerClockManager.ServerClockInstance instance = clocks.getInstance(clock.get());
        long timeOfDay = Math.floorMod(instance.totalTicks(), (long) DayCycle.DAY_TICKS);
        if (timeOfDay >= DayCycle.WAKE_TICK) {
            DayCycle.clearWeatherAtMorning(level);
            this.wakeUpAllPlayers();
            this.calcium$asleepTicks = 0;
            this.calcium$effectCarry = 0.0;
            clocks.setRate(clock.get(), DayCycle.BASE_RATE);
            return;
        }
        float rate = DayCycle.sleepRate(this.calcium$asleepTicks, timeOfDay);
        if (instance.rate() != rate) {
            clocks.setRate(clock.get(), rate);
        }
        this.calcium$effectCarry += Math.max(0.0F, rate - 1.0F);
        int extraTicks = (int) this.calcium$effectCarry;
        this.calcium$effectCarry -= extraTicks;
        if (extraTicks > 0) {
            DayCycle.applyEffects(level, extraTicks);
        }
        if (timeOfDay >= DayCycle.MORNING_START) {
            DayCycle.clearWeatherAtMorning(level);
        }
    }

}