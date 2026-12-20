package net.nicolas.calcium.mixin.gameplay;

import net.minecraft.util.KeyframeTrackSampler;
import net.minecraft.world.attribute.LerpFunction;
import net.nicolas.calcium.core.util.SmoothSampler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(KeyframeTrackSampler.class)
public abstract class KeyframeTrackSamplerMixin<T> implements SmoothSampler<T> {

    @Shadow @Final private LerpFunction<T> lerp;

    @Shadow public abstract T sample(long ticks);

    @Override
    public T calcium$sample(long ticks, float partialTick) {
        if (partialTick <= 0.0F) {
            return this.sample(ticks);
        }
        return this.lerp.apply(partialTick, this.sample(ticks), this.sample(ticks + 1L));
    }

}
