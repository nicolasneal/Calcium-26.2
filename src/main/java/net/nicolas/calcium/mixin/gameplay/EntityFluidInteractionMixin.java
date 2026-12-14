package net.nicolas.calcium.mixin.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.nicolas.calcium.block.ModBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityFluidInteraction.class)
public abstract class EntityFluidInteractionMixin {

    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityFluidInteraction;getOrCreateTrackerFor(Lnet/minecraft/core/Holder;)Lnet/minecraft/world/entity/EntityFluidInteraction$Tracker;"))
    private Holder<Fluid> calcium$treatEctoplasmAsLava(Holder<Fluid> fluid) {
        if (fluid.value() == ModBlocks.ECTOPLASM_FLUID) {
            return BuiltInRegistries.FLUID.wrapAsHolder(Fluids.LAVA);
        }
        return fluid;
    }

    @Redirect(method = "applyCurrentsTo", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/Fluid;getFlowScale(Lnet/minecraft/world/level/Level;)D"))
    private double calcium$suppressEctoplasmPush(Fluid fluid, Level level, Entity entity) {
        if (fluid == Fluids.LAVA && !calcium$isTouchingRealLava(entity)) {
            return 0.0;
        }
        return fluid.getFlowScale(level);
    }

    @Unique
    private static boolean calcium$isTouchingRealLava(Entity entity) {
        AABB box = entity.getBoundingBox();
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (entity.level().getFluidState(pos).getType() == Fluids.LAVA) {
                return true;
            }
        }
        return false;
    }

}