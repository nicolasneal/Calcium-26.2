package net.nicolas.calcium.mixin.performance;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NativeImage.class)
public abstract class NativeImageMixin {

    @Unique private static final int CRACK_ALPHA = 1;
    @Unique private static final int INVISIBLE_ALPHA = 12;
    @Unique private static final int OPAQUE_ALPHA = 236;

    @ModifyExpressionValue(method = "computeTransparency(IIII)Lcom/mojang/blaze3d/platform/Transparency;", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;alpha(I)I"))
    private int calcium$ignoreImperceptibleTranslucency(int alpha) {
        if (alpha > CRACK_ALPHA && alpha <= INVISIBLE_ALPHA) {
            return 0;
        }

        return alpha >= OPAQUE_ALPHA ? 255 : alpha;
    }

}