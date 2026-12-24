package net.nicolas.calcium.item.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.nicolas.calcium.sound.ModSoundGroups;
import org.jspecify.annotations.Nullable;

public class EctoplasmBucketItem extends BucketItem {

    public EctoplasmBucketItem(Fluid fluid, Item.Properties properties) {
        super(fluid, properties);
    }

    public static boolean evaporatesIn(Level level) {
        return level.dimension() == Level.OVERWORLD || level.dimension() == Level.END;
    }

    @Override protected void playEmptySound(@Nullable LivingEntity user, LevelAccessor level, BlockPos pos) {
        level.playSound(user, pos, ModSoundGroups.ECTOPLASM_BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(user, GameEvent.FLUID_PLACE, pos);
    }

}