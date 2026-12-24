package net.nicolas.calcium.mixin.performance.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.UberGpuBuffer;
import net.nicolas.calcium.core.client.performance.SectionSliceHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.Map;

@Mixin(UberGpuBuffer.class)
public abstract class UberGpuBufferMixin {

    @WrapOperation(method = "uploadStagedAllocations", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object calcium$clearSlicesAfterUpload(Map<Object, Object> allocations, Object key, Object allocation, Operation<Object> original) {
        Object previous = original.call(allocations, key, allocation);
        calcium$clearSlices(key);
        return previous;
    }

    @Inject(method = "freeAllocation", at = @At("RETURN"))
    private void calcium$clearSlicesAfterFree(Object key, CallbackInfo ci) {
        calcium$clearSlices(key);
    }

    @Unique private static void calcium$clearSlices(Object key) {
        if (key instanceof SectionSliceHolder holder) {
            Arrays.fill(holder.calcium$getSlices(), null);
        }
    }

}