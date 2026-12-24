package net.nicolas.calcium.mixin.performance.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin {

    @Unique private final Quaternionf calcium$rotation = new Quaternionf();
    @Unique private float calcium$rotationX;
    @Unique private float calcium$rotationY;
    @Unique private float calcium$rotationZ;

    @WrapOperation(method = "translateAndRotate", at = @At(value = "INVOKE", target = "Lorg/joml/Quaternionf;rotationZYX(FFF)Lorg/joml/Quaternionf;"))
    private Quaternionf calcium$reuseRotation(Quaternionf rotation, float z, float y, float x, Operation<Quaternionf> original) {
        if (this.calcium$rotationX != x || this.calcium$rotationY != y || this.calcium$rotationZ != z) {
            original.call(this.calcium$rotation, z, y, x);
            this.calcium$rotationX = x;
            this.calcium$rotationY = y;
            this.calcium$rotationZ = z;
        }

        return this.calcium$rotation;
    }

}