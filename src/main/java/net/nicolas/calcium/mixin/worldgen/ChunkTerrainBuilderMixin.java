package net.nicolas.calcium.mixin.worldgen;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;
import net.nicolas.calcium.mixin.accessors.MaterialRuleContextAccessor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.IntPredicate;

@Mixin(ChunkTerrainBuilder.class)
public abstract class ChunkTerrainBuilderMixin {

    @Shadow @Final private MaterialRuleContext ruleContext;
    @Shadow @Final private RuleEvaluator ruleEvaluator;

    @Unique private boolean calcium$roofed;
    @Unique private boolean calcium$buried;

    @Inject(method = "fillColumn", at = @At("HEAD"))
    private void calcium$startAtOpenSky(CallbackInfo ci) {
        this.calcium$roofed = false;
        this.calcium$buried = false;
    }

    @ModifyExpressionValue(method = "fillColumn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/NoiseColumn;getBlockForIndex(I)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState calcium$findNoiseGaps(BlockState block) {
        this.calcium$findGap(block);
        return block;
    }

    @ModifyExpressionValue(method = "fillColumn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/Aquifer;computeSubstance(IIID)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState calcium$findCarvedGaps(BlockState block) {
        this.calcium$findGap(block);
        return block;
    }

    @ModifyArg(method = "fillColumn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/ChunkTerrainBuilder;setBlock(Lnet/minecraft/world/level/chunk/ChunkAccess;IIILnet/minecraft/world/level/block/state/BlockState;)V", ordinal = 2), index = 4)
    private BlockState calcium$findRoofs(BlockState block) {
        if (!block.isAir() && block.getFluidState().isEmpty()) {
            this.calcium$roofed = true;
        }
        return block;
    }

    @ModifyExpressionValue(method = "fillColumn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/material/rule/RuleEvaluator;tryApply(III)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState calcium$supportFallingBlocks(BlockState block, @Local(argsOnly = true, ordinal = 0) int blockX, @Local(argsOnly = true, ordinal = 1) int blockZ, @Local(argsOnly = true) CarvingMask.Column carvingColumn, @Local(argsOnly = true) Aquifer aquifer, @Local(name = "blockY") int blockY, @Local(name = "solidAboveDepth") int solidAboveDepth, @Local(name = "fluidHeight") int fluidHeight) {
        if (carvingColumn == null || block == null || !(block.getBlock() instanceof FallingBlock) || !carvingColumn.isCarved(blockY - 1) || aquifer instanceof IntPredicate riverbed && riverbed.test(blockY - 1)) {
            return block;
        }

        this.ruleContext.updateY(solidAboveDepth, 1, fluidHeight, blockY);
        BlockState ceiling = this.ruleEvaluator.tryApply(blockX, blockY, blockZ);
        return ceiling == null ? block : ceiling;
    }

    @Unique private void calcium$findGap(BlockState block) {
        if (this.calcium$roofed && !this.calcium$buried && block != NoiseColumn.SOLID) {
            this.calcium$buried = true;
            this.ruleContext.getMinSurfaceLevel();
            ((MaterialRuleContextAccessor) (Object) this.ruleContext).calcium$setMinSurfaceLevel(Integer.MAX_VALUE);
        }
    }

}