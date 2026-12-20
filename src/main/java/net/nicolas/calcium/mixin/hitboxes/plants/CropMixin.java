package net.nicolas.calcium.mixin.hitboxes.plants;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.BeetrootBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarrotBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.PotatoBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.TorchflowerCropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MangrovePropaguleBlock.class, CropBlock.class, CarrotBlock.class, PotatoBlock.class, BeetrootBlock.class, StemBlock.class, AttachedStemBlock.class, TorchflowerCropBlock.class, PitcherCropBlock.class, NetherWartBlock.class})
public abstract class CropMixin {

    @Unique private static final VoxelShape PROPAGULE_STAGE_0 = Block.column(4.0, 12.0, 16.0);
    @Unique private static final VoxelShape PROPAGULE_STAGE_1 = Block.column(4.0, 9.0, 16.0);
    @Unique private static final VoxelShape PROPAGULE_STAGE_2 = Block.column(4.0, 6.0, 16.0);
    @Unique private static final VoxelShape PROPAGULE_STAGE_3 = Block.column(4.0, 2.0, 16.0);
    @Unique private static final VoxelShape PROPAGULE_STAGE_4 = Block.column(4.0, 0.0, 16.0);

    @Unique private static final VoxelShape WHEAT_STAGE_0 = Block.column(14.0, -1.0, 3.0);
    @Unique private static final VoxelShape WHEAT_STAGE_1 = Block.column(16.0, -1.0, 5.0);
    @Unique private static final VoxelShape WHEAT_STAGE_2 = Block.column(16.0, -1.0, 7.0);
    @Unique private static final VoxelShape WHEAT_STAGE_3 = Block.column(16.0, -1.0, 9.0);
    @Unique private static final VoxelShape WHEAT_STAGE_4 = Block.column(16.0, -1.0, 12.0);
    @Unique private static final VoxelShape WHEAT_STAGE_5 = Block.column(16.0, -1.0, 14.0);
    @Unique private static final VoxelShape WHEAT_STAGE_6 = Block.column(16.0, -1.0, 16.0);
    @Unique private static final VoxelShape WHEAT_STAGE_7 = Block.column(16.0, -1.0, 16.0);
    @Unique private static final VoxelShape WHEAT_STAGE_6_UPPER = Block.column(16.0, 0.0, 2.0);
    @Unique private static final VoxelShape WHEAT_STAGE_7_UPPER = Block.column(16.0, 0.0, 5.0);

    @Unique private static final VoxelShape POTATO_STAGE_1 = Block.column(12.0, -1.0, 5.0);
    @Unique private static final VoxelShape POTATO_STAGE_2 = Block.column(12.0, -1.0, 8.0);
    @Unique private static final VoxelShape POTATO_STAGE_3 = Block.column(14.0, -1.0, 11.0);
    @Unique private static final VoxelShape POTATO_STAGE_4 = Block.column(14.0, -1.0, 16.0);

    @Unique private static final VoxelShape CARROT_STAGE_1 = Block.column(13.0, -1.0, 3.0);
    @Unique private static final VoxelShape CARROT_STAGE_2 = Block.column(13.0, -1.0, 5.0);
    @Unique private static final VoxelShape CARROT_STAGE_3 = Block.column(14.0, -1.0, 10.0);
    @Unique private static final VoxelShape CARROT_STAGE_4 = Block.column(14.0, -1.0, 13.0);

    @Unique private static final VoxelShape BEETROOT_STAGE_0 = Block.column(14.0, -1.0, 4.0);
    @Unique private static final VoxelShape BEETROOT_STAGE_1 = Block.column(16.0, -1.0, 5.0);
    @Unique private static final VoxelShape BEETROOT_STAGE_2 = Block.column(16.0, -1.0, 8.0);
    @Unique private static final VoxelShape BEETROOT_STAGE_3 = Block.column(16.0, -1.0, 10.0);

    @Unique private static final VoxelShape STEM_STAGE_0 = Block.column(6.0, -1.0, 5.0);
    @Unique private static final VoxelShape STEM_STAGE_1 = Block.column(6.0, -1.0, 5.0);
    @Unique private static final VoxelShape STEM_STAGE_2 = Block.column(8.0, -1.0, 6.0);
    @Unique private static final VoxelShape STEM_STAGE_3 = Block.column(8.0, -1.0, 9.0);
    @Unique private static final VoxelShape STEM_STAGE_4 = Block.column(8.0, -1.0, 12.0);
    @Unique private static final VoxelShape STEM_STAGE_5 = Block.column(8.0, -1.0, 14.0);
    @Unique private static final VoxelShape STEM_STAGE_6 = Block.column(10.0, -1.0, 16.0);
    @Unique private static final VoxelShape STEM_STAGE_7 = Block.column(10.0, -1.0, 16.0);
    @Unique private static final VoxelShape WILD_STEM = Block.column(10.0, 0.0, 16.0);

    @Unique private static final VoxelShape TORCHFLOWER_STAGE_0 = Block.column(8.0, -1.0, 6.0);
    @Unique private static final VoxelShape TORCHFLOWER_STAGE_1 = Block.column(12.0, -1.0, 10.0);
    @Unique private static final VoxelShape TORCHFLOWER_STAGE_2 = Block.column(14.0, -1.0, 16.0);

    @Unique private static final VoxelShape PITCHER_STAGE_0_LOWER = Block.column(6.0, -1.0, 3.0);
    @Unique private static final VoxelShape PITCHER_STAGE_0_UPPER = Block.column(6.0, 0.0, 0.0);
    @Unique private static final VoxelShape PITCHER_STAGE_1_LOWER = Block.column(10.0, -1.0, 16.0);
    @Unique private static final VoxelShape PITCHER_STAGE_1_UPPER = Block.column(10.0, 0.0, 0.0);
    @Unique private static final VoxelShape PITCHER_STAGE_2_LOWER = Block.column(10.0, -1.0, 16.0);
    @Unique private static final VoxelShape PITCHER_STAGE_2_UPPER = Block.column(10.0, 0.0, 4.0);
    @Unique private static final VoxelShape PITCHER_STAGE_3_LOWER = Block.column(10.0, -1.0, 16.0);
    @Unique private static final VoxelShape PITCHER_STAGE_3_UPPER = Block.column(10.0, 0.0, 12.0);
    @Unique private static final VoxelShape PITCHER_STAGE_4_LOWER = Block.column(10.0, -1.0, 16.0);
    @Unique private static final VoxelShape PITCHER_STAGE_4_UPPER = Block.column(10.0, 0.0, 16.0);

    @Unique private static final VoxelShape NETHER_WART_STAGE_0 = Block.column(14.0, 0.0, 7.0);
    @Unique private static final VoxelShape NETHER_WART_STAGE_1 = Block.column(16.0, 0.0, 9.0);
    @Unique private static final VoxelShape NETHER_WART_STAGE_2 = Block.column(16.0, 0.0, 12.0);
    @Unique private static final VoxelShape NETHER_WART_STAGE_3 = Block.column(16.0, 0.0, 15.0);

    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    private void calcium$cropShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {

        if ((Object) this instanceof MangrovePropaguleBlock) {
            if (state.getValue(MangrovePropaguleBlock.HANGING)) {
                VoxelShape shape = switch (state.getValue(MangrovePropaguleBlock.AGE)) {
                    case 0 -> PROPAGULE_STAGE_0;
                    case 1 -> PROPAGULE_STAGE_1;
                    case 2 -> PROPAGULE_STAGE_2;
                    case 3 -> PROPAGULE_STAGE_3;
                    default -> PROPAGULE_STAGE_4;
                };
                cir.setReturnValue(shape.move(state.getOffset(pos)));
            }
        } else if (state.is(Blocks.WHEAT)) {
            int age = state.getValue(CropBlock.AGE);
            if (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
                cir.setReturnValue(age == 6 ? WHEAT_STAGE_6_UPPER : WHEAT_STAGE_7_UPPER);
                return;
            }
            cir.setReturnValue(switch (age) {
                case 0 -> WHEAT_STAGE_0;
                case 1 -> WHEAT_STAGE_1;
                case 2 -> WHEAT_STAGE_2;
                case 3 -> WHEAT_STAGE_3;
                case 4 -> WHEAT_STAGE_4;
                case 5 -> WHEAT_STAGE_5;
                case 6 -> WHEAT_STAGE_6;
                default -> WHEAT_STAGE_7;
            });
        } else if ((Object) this instanceof PotatoBlock) {
            cir.setReturnValue(switch (state.getValue(CropBlock.AGE)) {
                case 0, 1 -> POTATO_STAGE_1;
                case 2, 3 -> POTATO_STAGE_2;
                case 4, 5, 6 -> POTATO_STAGE_3;
                default -> POTATO_STAGE_4;
            });
        } else if ((Object) this instanceof CarrotBlock) {
            cir.setReturnValue(switch (state.getValue(CropBlock.AGE)) {
                case 0, 1 -> CARROT_STAGE_1;
                case 2, 3 -> CARROT_STAGE_2;
                case 4, 5, 6 -> CARROT_STAGE_3;
                default -> CARROT_STAGE_4;
            });
        } else if ((Object) this instanceof BeetrootBlock) {
            cir.setReturnValue(switch (state.getValue(BeetrootBlock.AGE)) {
                case 0 -> BEETROOT_STAGE_0;
                case 1 -> BEETROOT_STAGE_1;
                case 2 -> BEETROOT_STAGE_2;
                default -> BEETROOT_STAGE_3;
            });
        } else if (((Object) this instanceof StemBlock || (Object) this instanceof AttachedStemBlock) && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("calcium")) {
            cir.setReturnValue(WILD_STEM);
        } else if ((Object) this instanceof AttachedStemBlock) {
            cir.setReturnValue(STEM_STAGE_7);
        } else if ((Object) this instanceof StemBlock) {
            cir.setReturnValue(switch (state.getValue(StemBlock.AGE)) {
                case 0 -> STEM_STAGE_0;
                case 1 -> STEM_STAGE_1;
                case 2 -> STEM_STAGE_2;
                case 3 -> STEM_STAGE_3;
                case 4 -> STEM_STAGE_4;
                case 5 -> STEM_STAGE_5;
                case 6 -> STEM_STAGE_6;
                default -> STEM_STAGE_7;
            });
        } else if ((Object) this instanceof TorchflowerCropBlock) {
            cir.setReturnValue(switch (state.getValue(TorchflowerCropBlock.AGE)) {
                case 0 -> TORCHFLOWER_STAGE_0;
                case 1 -> TORCHFLOWER_STAGE_1;
                default -> TORCHFLOWER_STAGE_2;
            });
        } else if ((Object) this instanceof PitcherCropBlock) {
            boolean upper = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER;
            cir.setReturnValue(switch (state.getValue(PitcherCropBlock.AGE)) {
                case 0 -> upper ? PITCHER_STAGE_0_UPPER : PITCHER_STAGE_0_LOWER;
                case 1 -> upper ? PITCHER_STAGE_1_UPPER : PITCHER_STAGE_1_LOWER;
                case 2 -> upper ? PITCHER_STAGE_2_UPPER : PITCHER_STAGE_2_LOWER;
                case 3 -> upper ? PITCHER_STAGE_3_UPPER : PITCHER_STAGE_3_LOWER;
                default -> upper ? PITCHER_STAGE_4_UPPER : PITCHER_STAGE_4_LOWER;
            });
        } else if ((Object) this instanceof NetherWartBlock) {
            cir.setReturnValue(switch (state.getValue(NetherWartBlock.AGE)) {
                case 0 -> NETHER_WART_STAGE_0;
                case 1 -> NETHER_WART_STAGE_1;
                case 2 -> NETHER_WART_STAGE_2;
                default -> NETHER_WART_STAGE_3;
            });
        }

    }

}