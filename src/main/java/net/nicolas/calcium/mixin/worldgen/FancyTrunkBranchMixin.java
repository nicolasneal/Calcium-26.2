package net.nicolas.calcium.mixin.worldgen;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(FancyTrunkPlacer.class)
public abstract class FancyTrunkBranchMixin {

    @ModifyVariable(method = "placeTrunk", at = @At("STORE"), ordinal = 2)
    private double calcium$shortenBranches(double radius, @Local(name = "treeShape") float treeShape) {
        double widest = treeShape * 1.328;
        return widest > 1.0 ? radius * (1.0 - 1.0 / widest) : 0.0;
    }

}