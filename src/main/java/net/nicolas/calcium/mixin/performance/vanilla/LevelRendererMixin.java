package net.nicolas.calcium.mixin.performance.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.DynamicGpuData;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Unique private static final ChunkSectionLayer[] LAYERS = ChunkSectionLayer.values();

    @Unique private int calcium$lastSectionCount;

    @WrapOperation(method = "extractSectionDrawGroups", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;values()[Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;"))
    private ChunkSectionLayer[] calcium$reuseLayers(Operation<ChunkSectionLayer[]> original) {
        return LAYERS;
    }

    @Inject(method = "extractSectionDrawGroups", at = @At("HEAD"))
    private void calcium$reserveSections(boolean respectTranslucentOrder, List<DynamicGpuData.ChunkSectionInfo> sections, Map<ChunkSectionLayer, ?> drawGroups, CallbackInfoReturnable<Integer> cir) {
        if (sections instanceof ArrayList<DynamicGpuData.ChunkSectionInfo> list) {
            list.ensureCapacity(this.calcium$lastSectionCount + this.calcium$lastSectionCount / 8);
        }
    }

    @Inject(method = "extractSectionDrawGroups", at = @At("RETURN"))
    private void calcium$recordSectionCount(boolean respectTranslucentOrder, List<DynamicGpuData.ChunkSectionInfo> sections, Map<ChunkSectionLayer, ?> drawGroups, CallbackInfoReturnable<Integer> cir) {
        this.calcium$lastSectionCount = sections.size();
    }

}