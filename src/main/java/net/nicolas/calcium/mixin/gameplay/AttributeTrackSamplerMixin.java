package net.nicolas.calcium.mixin.gameplay;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.util.KeyframeTrackSampler;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.timeline.AttributeTrackSampler;
import net.nicolas.calcium.core.util.SmoothSampler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AttributeTrackSampler.class)
public abstract class AttributeTrackSamplerMixin {

    @Shadow @Final private Holder<WorldClock> clock;
    @Shadow @Final private ClockManager clockManager;

    @WrapOperation(method = {"sampleArgument", "applyTimeBased"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/KeyframeTrackSampler;sample(J)Ljava/lang/Object;"))
    private Object calcium$sampleBetweenTicks(KeyframeTrackSampler<?> sampler, long ticks, Operation<Object> original) {
        return ((SmoothSampler<?>) sampler).calcium$sample(ticks, this.clockManager.getInstance(this.clock).partialTick());
    }

}
