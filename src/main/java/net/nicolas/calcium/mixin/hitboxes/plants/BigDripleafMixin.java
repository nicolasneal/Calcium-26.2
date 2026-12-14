package net.nicolas.calcium.mixin.hitboxes.plants;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.BigDripleafStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Tilt;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.EnumMap;
import java.util.Map;

@Mixin({BigDripleafBlock.class, BigDripleafStemBlock.class})
public abstract class BigDripleafMixin {

    @Unique private static final VoxelShape LEAF_NONE_SHAPE = Block.column(16.0, 11.0, 15.0);
    @Unique private static final VoxelShape LEAF_UNSTABLE_SHAPE = Block.column(16.0, 11.0, 15.0);
    @Unique private static final VoxelShape LEAF_PARTIAL_SHAPE = Block.column(16.0, 11.0, 13.0);
    @Unique private static final VoxelShape LEAF_FULL_SHAPE = Shapes.empty();
    @Unique private static final Map<Direction, VoxelShape> LEAF_STEM_SHAPES = Shapes.rotateHorizontal(Block.column(8.0, 0.0, 13.0).move(0.0, 0.0, 0.25).optimize());
    @Unique private static final Map<Direction, VoxelShape> STEM_SHAPES = Shapes.rotateHorizontal(Block.column(8.0, 0.0, 16.0).move(0.0, 0.0, 0.25).optimize());
    @Unique private static final Map<Tilt, Map<Direction, VoxelShape>> LEAF_SHAPES = new EnumMap<>(Tilt.class);

    static {
        LEAF_SHAPES.put(Tilt.NONE, calcium$withStem(LEAF_NONE_SHAPE));
        LEAF_SHAPES.put(Tilt.UNSTABLE, calcium$withStem(LEAF_UNSTABLE_SHAPE));
        LEAF_SHAPES.put(Tilt.PARTIAL, calcium$withStem(LEAF_PARTIAL_SHAPE));
        LEAF_SHAPES.put(Tilt.FULL, calcium$withStem(LEAF_FULL_SHAPE));
    }

    @Unique private static Map<Direction, VoxelShape> calcium$withStem(VoxelShape leaf) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        LEAF_STEM_SHAPES.forEach((direction, stem) -> shapes.put(direction, Shapes.or(leaf, stem)));
        return shapes;
    }

    @ModifyReturnValue(method = "getShape", at = @At("RETURN"))
    private VoxelShape calcium$customShape(VoxelShape original, BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = original;
        if ((Object) this instanceof BigDripleafBlock) {
            shape = LEAF_SHAPES.get(state.getValue(BlockStateProperties.TILT)).get(state.getValue(HorizontalDirectionalBlock.FACING));
        } else if ((Object) this instanceof BigDripleafStemBlock) {
            shape = STEM_SHAPES.get(state.getValue(HorizontalDirectionalBlock.FACING));
        }
        return shape.move(state.getOffset(pos));
    }

}