package net.nicolas.calcium.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record MossyBoulder(Vec3i minSize, Vec3i maxSize, Holder<BlockStateProvider> baseState, Optional<Holder<BlockStateProvider>> underwaterState, float groundReplaceChance, Optional<Holder<BlockStateProvider>> groundState) implements Feature {

    public static final MapCodec<MossyBoulder> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Vec3i.CODEC.fieldOf("min_size").forGetter(MossyBoulder::minSize),
        Vec3i.CODEC.fieldOf("max_size").forGetter(MossyBoulder::maxSize),
        BlockStateProvider.CODEC.fieldOf("base_state").forGetter(MossyBoulder::baseState),
        BlockStateProvider.CODEC.optionalFieldOf("underwater_state").forGetter(MossyBoulder::underwaterState),
        Codec.floatRange(0.0F, 1.0F).optionalFieldOf("ground_replace_chance", 0.0F).forGetter(MossyBoulder::groundReplaceChance),
        BlockStateProvider.CODEC.optionalFieldOf("ground_state").forGetter(MossyBoulder::groundState)
    ).apply(instance, MossyBoulder::new));

    private static final int WOBBLE_STEPS = 16;
    private static final float WOBBLE = 0.25F;
    private static final float HEIGHT_FALLOFF = 1.8F;
    private static final int SINK_DEPTH = 1;

    @Override public MapCodec<MossyBoulder> codec() {
        return CODEC;
    }

    @Override public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        int width = Mth.nextInt(random, this.minSize.getX(), this.maxSize.getX());
        int height = Mth.nextInt(random, this.minSize.getY(), this.maxSize.getY());
        int depth = Mth.nextInt(random, this.minSize.getZ(), this.maxSize.getZ());
        float radiusX = width / 2.0F;
        float radiusY = height / 2.0F;
        float radiusZ = depth / 2.0F;
        float[] wobble = new float[WOBBLE_STEPS];
        for (int i = 0; i < WOBBLE_STEPS; i++) {
            wobble[i] = 1.0F + (random.nextFloat() * 2.0F - 1.0F) * WOBBLE;
        }

        int lowestY = level.getMinY() + 3;
        int startY = Math.min(origin.getY(), level.getMaxY());
        int reachX = Mth.ceil(radiusX) + 1;
        int reachZ = Mth.ceil(radiusZ) + 1;
        Map<BlockPos, Integer> floors = new HashMap<>();
        boolean anyUnderwater = false;
        for (int x = origin.getX() - reachX; x <= origin.getX() + reachX; x++) {
            for (int z = origin.getZ() - reachZ; z <= origin.getZ() + reachZ; z++) {
                if (radialNorm2(origin, x, z, radiusX, radiusZ, wobble) > 1.0F) {
                    continue;
                }
                int floorY = findFloorY(level, x, startY, z, lowestY);
                if (floorY <= lowestY) {
                    continue;
                }
                floors.put(new BlockPos(x, 0, z), floorY);
                BlockPos base = new BlockPos(x, floorY + 1, z);
                anyUnderwater |= level.getFluidState(base).is(FluidTags.WATER) || level.getFluidState(base.above()).is(FluidTags.WATER);
            }
        }
        if (floors.isEmpty()) {
            return false;
        }

        BlockStateProvider rock = (anyUnderwater && this.underwaterState.isPresent() ? this.underwaterState.get() : this.baseState).value();
        boolean placedAny = false;
        for (Map.Entry<BlockPos, Integer> floor : floors.entrySet()) {
            int x = floor.getKey().getX();
            int z = floor.getKey().getZ();
            BlockPos base = new BlockPos(x, floor.getValue() + 1, z);
            if (!level.getBlockState(base.below()).isSolid()) {
                continue;
            }
            float norm2 = radialNorm2(origin, x, z, radiusX, radiusZ, wobble);
            int column = Math.clamp(1 + Mth.floor((1.0F - norm2) * radiusY * HEIGHT_FALLOFF), 1, height);
            for (int dy = -SINK_DEPTH; dy < column; dy++) {
                BlockPos pos = base.above(dy);
                if (dy < 0 || !isObstructed(level, pos)) {
                    level.setBlock(pos, rock.getState(level, random, pos), 2);
                    placedAny = true;
                }
            }
        }
        if (placedAny) {
            this.spreadGround(level, random, floors);
        }
        return placedAny;
    }

    private void spreadGround(WorldGenLevel level, RandomSource random, Map<BlockPos, Integer> floors) {
        if (this.groundReplaceChance == 0.0F || this.groundState.isEmpty()) {
            return;
        }
        for (Map.Entry<BlockPos, Integer> floor : floors.entrySet()) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos pos = new BlockPos(floor.getKey().getX() + dx, floor.getValue(), floor.getKey().getZ() + dz);
                    BlockState state = level.getBlockState(pos);
                    if ((state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD))
                        && !state.is(this.baseState.value().getState(level, random, pos).getBlock())
                        && random.nextFloat() < this.groundReplaceChance) {
                        level.setBlock(pos, this.groundState.get().value().getState(level, random, pos), 2);
                    }
                }
            }
        }
    }

    private static int findFloorY(WorldGenLevel level, int x, int startY, int z, int lowestY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, startY, z);
        while (pos.getY() > lowestY) {
            pos.move(Direction.DOWN);
            if (level.getBlockState(pos).isSolid()) {
                return pos.getY();
            }
        }
        return lowestY;
    }

    private static boolean isObstructed(LevelAccessor level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && !state.getFluidState().is(FluidTags.WATER) && !state.is(BlockTags.REPLACEABLE);
    }

    private static float radialNorm2(BlockPos origin, int x, int z, float radiusX, float radiusZ, float[] wobble) {
        double angle = Math.atan2(z - origin.getZ(), x - origin.getX());
        float scale = wobble[(int) Math.floor((angle + Math.PI) / (Math.PI * 2) * WOBBLE_STEPS) % WOBBLE_STEPS];
        float normX = (x - origin.getX()) / (radiusX * scale);
        float normZ = (z - origin.getZ()) / (radiusZ * scale);
        return normX * normX + normZ * normZ;
    }

}