package net.nicolas.calcium.mixin.worldgen;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.AbstractHugeMushroomFeature;
import net.minecraft.world.level.levelgen.feature.HugeBrownMushroomFeature;
import net.minecraft.world.level.levelgen.feature.HugeRedMushroomFeature;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({HugeBrownMushroomFeature.class, HugeRedMushroomFeature.class})
public abstract class HugeMushroomFeatureMixin implements AbstractHugeMushroomFeature {

    @Override public int getTreeHeight(RandomSource random) {
        return 5 + random.nextInt(3);
    }

}