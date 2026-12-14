package net.nicolas.calcium.mixin.worldgen;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MonsterRoomFeature.class)
public class MonsterRoomFeatureMixin {

    @Shadow
    @Final
    @Mutable
    private static EntityType<?>[] MOBS;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void calcium$setSpawnerMobs(CallbackInfo ci) {
        MOBS = new EntityType[]{EntityTypes.SKELETON, EntityTypes.SKELETON, EntityTypes.ZOMBIE, EntityTypes.SPIDER};
    }

}