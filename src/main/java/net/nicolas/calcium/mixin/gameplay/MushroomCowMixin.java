package net.nicolas.calcium.mixin.gameplay;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.nicolas.calcium.core.util.MilkingHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MushroomCow.class)
public abstract class MushroomCowMixin extends AbstractCow {

    @Unique private int calcium$stewCooldown;

    protected MushroomCowMixin(EntityType<? extends AbstractCow> entityType, Level level) {
        super(entityType, level);
    }

    @Override public void aiStep() {
        super.aiStep();
        if (this.calcium$stewCooldown > 0) {
            this.calcium$stewCooldown--;
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void calcium$saveStewCooldown(ValueOutput output, CallbackInfo ci) {
        output.putInt("CalciumStewCooldown", this.calcium$stewCooldown);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void calcium$loadStewCooldown(ValueInput input, CallbackInfo ci) {
        this.calcium$stewCooldown = input.getIntOr("CalciumStewCooldown", 0);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void calcium$gateStew(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.BOWL) || this.isBaby()) {
            return;
        }
        if (this.calcium$stewCooldown > 0) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }
        this.calcium$stewCooldown = MilkingHelper.MILK_COOLDOWN_TICKS;
    }

}