package net.nicolas.calcium.mixin.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mixin(StructureTemplate.class)
public abstract class StructureTemplateMixin {

    @Inject(method = "processBlockInfos", at = @At("RETURN"), cancellable = true)
    private static void calcium$removeOrphanedUpperWheat(CallbackInfoReturnable<List<StructureTemplate.StructureBlockInfo>> cir) {
        List<StructureTemplate.StructureBlockInfo> blocks = cir.getReturnValue();
        if (blocks.stream().noneMatch(info -> calcium$isWheat(info.state(), DoubleBlockHalf.UPPER))) {
            return;
        }
        Set<BlockPos> lowers = blocks.stream()
            .filter(info -> calcium$isWheat(info.state(), DoubleBlockHalf.LOWER))
            .map(StructureTemplate.StructureBlockInfo::pos)
            .collect(Collectors.toSet());
        cir.setReturnValue(blocks.stream()
            .map(info -> calcium$isWheat(info.state(), DoubleBlockHalf.UPPER) && !lowers.contains(info.pos().below())
                ? new StructureTemplate.StructureBlockInfo(info.pos(), Blocks.AIR.defaultBlockState(), null)
                : info)
            .toList());
    }

    @Unique private static boolean calcium$isWheat(BlockState state, DoubleBlockHalf half) {
        return state.is(Blocks.WHEAT) && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == half;
    }

}