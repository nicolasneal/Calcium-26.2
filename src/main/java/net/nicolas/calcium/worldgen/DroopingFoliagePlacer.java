package net.nicolas.calcium.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class DroopingFoliagePlacer extends FoliagePlacer {

    public static final MapCodec<DroopingFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> foliagePlacerParts(instance)
        .and(IntProviders.codec(0, 8).fieldOf("lobes").forGetter(placer -> placer.lobes))
        .and(Codec.floatRange(0.0F, 1.0F).fieldOf("hanging_chance").forGetter(placer -> placer.hangingChance))
        .and(Codec.floatRange(0.5F, 3.0F).fieldOf("stretch").forGetter(placer -> placer.stretch))
        .and(Codec.floatRange(0.0F, 1.0F).fieldOf("shave").forGetter(placer -> placer.shave))
        .apply(instance, DroopingFoliagePlacer::new));

    private final IntProvider lobes;
    private final float hangingChance;
    private final float stretch;
    private final float shave;

    public DroopingFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider lobes, float hangingChance, float stretch, float shave) {
        super(radius, offset);
        this.lobes = lobes;
        this.hangingChance = hangingChance;
        this.stretch = stretch;
        this.shave = shave;
    }

    @Override protected FoliagePlacerType<?> type() {
        return ModTrees.DROOPING_FOLIAGE_PLACER;
    }

    @Override protected void createFoliage(WorldGenLevel level, FoliageSetter foliageSetter, RandomSource random, TreeFeature config, int treeHeight, FoliageAttachment foliageAttachment, int foliageHeight, int leafRadius, int offset) {
        BlockPos center = foliageAttachment.pos().above(offset);
        Set<BlockPos> leaves = new LinkedHashSet<>();
        float vertical = leafRadius * this.stretch;
        lobe(leaves, random, center, leafRadius + 0.9F, vertical + 0.3F);

        int count = this.lobes.sample(random);
        double angle = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < count; i++) {
            double direction = angle + i * 2.4 + (random.nextDouble() - 0.5) * 0.6;
            double distance = leafRadius * 0.45 + 0.5 + random.nextDouble();
            double step = count == 1 ? 0.5 : (double) i / (count - 1);
            int rise = (int) Math.round((step * 1.25 - 0.55) * vertical) + random.nextInt(2);
            BlockPos side = center.offset((int) Math.round(Math.cos(direction) * distance), rise, (int) Math.round(Math.sin(direction) * distance));
            float radius = leafRadius * 0.62F + random.nextFloat() * 0.6F;
            lobe(leaves, random, side, radius + 0.5F, radius * 0.9F);
        }

        leaves.removeIf(pos -> exposed(leaves, pos) && random.nextFloat() < this.shave);

        List<BlockPos> hanging = new ArrayList<>();
        for (BlockPos pos : leaves) {
            if (leaves.contains(pos.below())) {
                continue;
            }
            boolean rim = !leaves.contains(pos.north()) || !leaves.contains(pos.south()) || !leaves.contains(pos.east()) || !leaves.contains(pos.west());
            if (random.nextFloat() >= (rim ? this.hangingChance : this.hangingChance * 0.25F)) {
                continue;
            }
            int lowest = foliageAttachment.pos().getY() - 4;
            if (pos.getY() - 1 >= lowest) {
                hanging.add(pos.below());
                if (rim && pos.getY() - 2 >= lowest && random.nextInt(3) == 0) {
                    hanging.add(pos.below(2));
                }
            }
        }
        leaves.addAll(hanging);
        leaves.retainAll(supported(level, leaves));

        int top = leaves.stream().mapToInt(BlockPos::getY).max().orElse(0);
        if (leaves.stream().filter(pos -> pos.getY() == top).count() <= 4) {
            leaves.removeIf(pos -> pos.getY() == top);
        }

        for (BlockPos pos : leaves) {
            tryPlaceLeaf(level, foliageSetter, random, config, pos);
        }
    }

    private static boolean exposed(Set<BlockPos> leaves, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (!leaves.contains(pos.relative(side))) {
                return true;
            }
        }
        return false;
    }

    private static Set<BlockPos> supported(WorldGenLevel level, Set<BlockPos> leaves) {
        Set<BlockPos> reached = new LinkedHashSet<>();
        List<BlockPos> front = new ArrayList<>();
        for (BlockPos pos : leaves) {
            for (Direction side : Direction.values()) {
                if (level.isStateAtPosition(pos.relative(side), state -> state.is(BlockTags.LOGS))) {
                    reached.add(pos);
                    front.add(pos);
                    break;
                }
            }
        }
        for (int step = 1; step < 6; step++) {
            List<BlockPos> next = new ArrayList<>();
            for (BlockPos pos : front) {
                for (Direction side : Direction.values()) {
                    BlockPos near = pos.relative(side);
                    if (leaves.contains(near) && reached.add(near)) {
                        next.add(near);
                    }
                }
            }
            front = next;
        }
        return reached;
    }

    private static void lobe(Set<BlockPos> leaves, RandomSource random, BlockPos center, float radius, float height) {
        int reach = (int) Math.ceil(radius);
        int rise = (int) Math.ceil(height);
        for (int y = -rise; y <= rise; y++) {
            if (y < -height * 0.6F) {
                continue;
            }
            for (int x = -reach; x <= reach; x++) {
                for (int z = -reach; z <= reach; z++) {
                    float distance = (x * x + z * z) / (radius * radius) + (y * y) / (height * height);
                    if (distance > 1.0F || distance > 0.72F && random.nextInt(5) == 0) {
                        continue;
                    }
                    leaves.add(center.offset(x, y, z));
                }
            }
        }
    }

    @Override public int foliageHeight(RandomSource random, int height, TreeFeature config) {
        return 4;
    }

    @Override protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return false;
    }

}