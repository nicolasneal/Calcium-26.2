package net.nicolas.calcium.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.AbstractHugeMushroomFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record HugeStinkhorn(Holder<BlockStateProvider> capProvider, Holder<BlockStateProvider> stemProvider, int foliageRadius, BlockPredicate canPlaceOn) implements AbstractHugeMushroomFeature {

    public static final MapCodec<HugeStinkhorn> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        BlockStateProvider.CODEC.fieldOf("cap_provider").forGetter(HugeStinkhorn::capProvider),
        BlockStateProvider.CODEC.fieldOf("stem_provider").forGetter(HugeStinkhorn::stemProvider),
        Codec.INT.optionalFieldOf("foliage_radius", 1).forGetter(HugeStinkhorn::foliageRadius),
        BlockPredicate.CODEC.fieldOf("can_place_on").forGetter(HugeStinkhorn::canPlaceOn)
    ).apply(instance, HugeStinkhorn::new));

    private static final int MIN_CAP_HEIGHT = 5;
    private static final int MAX_CAP_HEIGHT = 6;

    @Override public MapCodec<HugeStinkhorn> codec() {
        return CODEC;
    }

    @Override public int getTreeHeight(RandomSource random) {
        int height = random.nextInt(2) + MAX_CAP_HEIGHT;
        if (random.nextInt(12) == 0) {
            height *= 2;
        }
        return height;
    }

    @Override public int getTreeRadiusForHeight(int capHeight, int height, int foliageRadius, int y) {
        return y > height - capHeight && y <= height ? foliageRadius : 0;
    }

    @Override public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        int height = this.getTreeHeight(random);
        int capHeight = MIN_CAP_HEIGHT + random.nextInt(MAX_CAP_HEIGHT - MIN_CAP_HEIGHT + 1);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        if (!this.isValidPosition(level, origin, height, capHeight, pos)) {
            return false;
        }
        this.makeCap(level, random, origin, height, capHeight, pos);
        this.placeTrunk(level, random, origin, height, pos);
        return true;
    }

    @Override public boolean isValidPosition(WorldGenLevel level, BlockPos origin, int height, BlockPos.MutableBlockPos pos) {
        return this.isValidPosition(level, origin, height, MAX_CAP_HEIGHT, pos);
    }

    private boolean isValidPosition(WorldGenLevel level, BlockPos origin, int height, int capHeight, BlockPos.MutableBlockPos pos) {
        int originY = origin.getY();
        if (originY < level.getMinY() + 1 || originY + height + 1 > level.getMaxY()) {
            return false;
        }
        if (!this.canPlaceOn.test(level, origin.below())) {
            return false;
        }
        for (int y = 0; y <= height; y++) {
            int radius = this.getTreeRadiusForHeight(capHeight, height, this.foliageRadius, y);
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockState state = level.getBlockState(pos.setWithOffset(origin, x, y, z));
                    if (!state.isAir() && !state.is(BlockTags.LEAVES)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Override public void makeCap(WorldGenLevel level, RandomSource random, BlockPos origin, int height, BlockPos.MutableBlockPos pos) {
        this.makeCap(level, random, origin, height, MIN_CAP_HEIGHT, pos);
    }

    private void makeCap(WorldGenLevel level, RandomSource random, BlockPos origin, int height, int capHeight, BlockPos.MutableBlockPos pos) {
        int radius = this.foliageRadius;
        for (int y = height - capHeight + 1; y <= height; y++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (!this.isCap(x, y, z, height, capHeight)) {
                        continue;
                    }
                    pos.setWithOffset(origin, x, y, z);
                    BlockState state = this.capProvider.value().getState(level, random, pos);
                    if (state.hasProperty(HugeMushroomBlock.WEST) && state.hasProperty(HugeMushroomBlock.EAST) && state.hasProperty(HugeMushroomBlock.NORTH) && state.hasProperty(HugeMushroomBlock.SOUTH) && state.hasProperty(HugeMushroomBlock.UP)) {
                        state = state
                            .setValue(HugeMushroomBlock.UP, !this.isFilled(x, y + 1, z, height, capHeight))
                            .setValue(HugeMushroomBlock.WEST, !this.isFilled(x - 1, y, z, height, capHeight))
                            .setValue(HugeMushroomBlock.EAST, !this.isFilled(x + 1, y, z, height, capHeight))
                            .setValue(HugeMushroomBlock.NORTH, !this.isFilled(x, y, z - 1, height, capHeight))
                            .setValue(HugeMushroomBlock.SOUTH, !this.isFilled(x, y, z + 1, height, capHeight));
                    }
                    this.placeMushroomBlock(level, pos, state);
                }
            }
        }
    }

    private boolean isCap(int x, int y, int z, int height, int capHeight) {
        if (y < height - capHeight + 1 || y > height) {
            return false;
        }
        if (y == height) {
            return Math.abs(x) + Math.abs(z) <= this.foliageRadius;
        }
        return Math.abs(x) <= this.foliageRadius && Math.abs(z) <= this.foliageRadius && (x != 0 || z != 0);
    }

    private boolean isFilled(int x, int y, int z, int height, int capHeight) {
        return this.isCap(x, y, z, height, capHeight) || (x == 0 && z == 0 && y < height);
    }

}