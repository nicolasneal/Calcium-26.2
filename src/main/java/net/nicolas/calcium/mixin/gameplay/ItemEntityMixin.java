package net.nicolas.calcium.mixin.gameplay;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.nicolas.calcium.entity.ExtendedLifetimeAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin implements ExtendedLifetimeAccess {

    @Unique private static final int DEATH_DROP_LIFETIME = 72000;
    @Unique private static final int VANILLA_LIFETIME = 6000;
    @Unique private static final int MAX_AGE_REWIND = 32000;

    @Shadow private int age;

    @Unique private int calcium$remainingLifetime;

    @Override public void calcium$extendLifetime() {
        this.age = -MAX_AGE_REWIND;
        this.calcium$remainingLifetime = DEATH_DROP_LIFETIME - VANILLA_LIFETIME - MAX_AGE_REWIND;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void calcium$rewindAge(CallbackInfo ci) {
        if (this.calcium$remainingLifetime > 0 && this.age >= 0) {
            int rewind = Math.min(this.calcium$remainingLifetime, MAX_AGE_REWIND);
            this.age -= rewind;
            this.calcium$remainingLifetime -= rewind;
        }
    }

    @Inject(method = "merge(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private static void calcium$keepLongestLifetime(ItemEntity toItem, ItemStack toStack, ItemEntity fromItem, ItemStack fromStack, CallbackInfo ci) {
        ItemEntityMixin to = (ItemEntityMixin) (Object) toItem;
        ItemEntityMixin from = (ItemEntityMixin) (Object) fromItem;
        to.calcium$remainingLifetime = Math.max(to.calcium$remainingLifetime, from.calcium$remainingLifetime);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void calcium$saveLifetime(ValueOutput output, CallbackInfo ci) {
        if (this.calcium$remainingLifetime > 0) {
            output.putInt("CalciumRemainingLifetime", this.calcium$remainingLifetime);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void calcium$loadLifetime(ValueInput input, CallbackInfo ci) {
        this.calcium$remainingLifetime = input.getIntOr("CalciumRemainingLifetime", 0);
    }

}