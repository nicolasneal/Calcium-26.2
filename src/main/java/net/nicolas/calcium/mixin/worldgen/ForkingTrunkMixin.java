package net.nicolas.calcium.mixin.worldgen;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ForkingTrunkPlacer.class)
public abstract class ForkingTrunkMixin {

    @ModifyVariable(method = "placeTrunk", at = @At("STORE"), name = "leanHeight")
    private int calcium$leanFromThreeOrFourBelowTop(int leanHeight, @Local(name = "treeHeight") int treeHeight) {
        return treeHeight - 3 - ((treeHeight - leanHeight - 1) & 1);
    }

    @ModifyVariable(method = "placeTrunk", at = @At("STORE"), name = "branchPos")
    private int calcium$branchAtLeastTwoBelowLean(int branchPos) {
        return branchPos - 1;
    }

}