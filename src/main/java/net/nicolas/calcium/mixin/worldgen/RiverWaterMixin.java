package net.nicolas.calcium.mixin.worldgen;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.nicolas.calcium.worldgen.density.RiverNetworkFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.IntPredicate;

@Mixin(Aquifer.NoiseBasedAquifer.class)
public abstract class RiverWaterMixin implements IntPredicate {

    @Shadow private boolean shouldScheduleFluidUpdate;

    @Unique private int calcium$columnX;
    @Unique private int calcium$columnZ;
    @Unique private int calcium$riverbedFrom = Integer.MAX_VALUE;

    @Inject(method = "computeSubstance", at = @At("HEAD"), cancellable = true)
    private void calcium$placeRivers(final int x, final int y, final int z, final double density, final CallbackInfoReturnable<BlockState> cir) {
        if (x != this.calcium$columnX || z != this.calcium$columnZ) {
            this.calcium$columnX = x;
            this.calcium$columnZ = z;
            this.calcium$riverbedFrom = Integer.MAX_VALUE;
        }
        if (density >= RiverNetworkFunction.RIVERBED / 2.0F) {
            this.calcium$riverbedFrom = Math.min(this.calcium$riverbedFrom, y);
        } else if (density <= RiverNetworkFunction.WATER / 2.0F) {
            boolean air = density <= (RiverNetworkFunction.WATER + RiverNetworkFunction.CARVED_AIR) / 2.0F;
            this.shouldScheduleFluidUpdate = false;
            cir.setReturnValue(air ? NoiseColumn.AIR : Blocks.WATER.defaultBlockState());
        }
    }

    @Override
    public boolean test(final int y) {
        return y >= this.calcium$riverbedFrom;
    }

}