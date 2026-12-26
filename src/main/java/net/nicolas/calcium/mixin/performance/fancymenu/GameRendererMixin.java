package net.nicolas.calcium.mixin.performance.fancymenu;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.GameRenderer;
import net.nicolas.calcium.core.client.performance.MenuPoseTracking;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @WrapMethod(method = "renderLevel")
    private void calcium$markWorldRendering(Operation<Void> original) {
        MenuPoseTracking.setRenderingWorld(true);

        try {
            original.call();
        } finally {
            MenuPoseTracking.setRenderingWorld(false);
        }
    }

}