package net.nicolas.calcium.mixin.worldgen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.IntPredicate;

@Mixin(ChunkTerrainBuilder.class)
public abstract class RiverbedMixin {

    @WrapOperation(method = "fillColumn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/CarvingMask$Column;isCarved(I)Z"))
    private boolean calcium$keepCarversOutOfRiverbeds(final CarvingMask.Column column, final int y, final Operation<Boolean> original, @Local(argsOnly = true) final Aquifer aquifer) {
        return !(aquifer instanceof IntPredicate riverbed && riverbed.test(y)) && original.call(column, y);
    }

}