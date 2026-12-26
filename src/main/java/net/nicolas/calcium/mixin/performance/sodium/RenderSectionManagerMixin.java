package net.nicolas.calcium.mixin.performance.sodium;

import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.minecraft.client.Minecraft;
import net.nicolas.calcium.mixin.accessors.MinecraftAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderSectionManager.class, remap = false)
public abstract class RenderSectionManagerMixin {

    @Unique private long calcium$spriteTick = -1L;

    @Inject(method = "tickVisibleRenders", at = @At("HEAD"), cancellable = true)
    private void calcium$markSpritesOncePerTick(CallbackInfo ci) {
        long tick = ((MinecraftAccessor) Minecraft.getInstance()).calcium$getClientTickCount();

        if (this.calcium$spriteTick == tick) {
            ci.cancel();
        }

        this.calcium$spriteTick = tick;
    }

}