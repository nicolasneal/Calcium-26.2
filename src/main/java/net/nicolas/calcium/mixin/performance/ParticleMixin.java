package net.nicolas.calcium.mixin.performance;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.nicolas.calcium.mixin.accessors.MinecraftAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Particle.class)
public abstract class ParticleMixin {

    @Unique private long calcium$lightTick = -1L;
    @Unique private int calcium$lightCoords;

    @WrapMethod(method = "getLightCoords")
    private int calcium$sampleLightOncePerTick(float partialTick, Operation<Integer> original) {
        long tick = ((MinecraftAccessor) Minecraft.getInstance()).calcium$getClientTickCount();

        if (this.calcium$lightTick != tick) {
            this.calcium$lightTick = tick;
            this.calcium$lightCoords = original.call(partialTick);
        }

        return this.calcium$lightCoords;
    }

}