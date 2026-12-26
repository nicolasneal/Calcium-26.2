package net.nicolas.calcium.mixin.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.nicolas.calcium.screen.beacon.CustomBeaconScreenHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin extends BlockEntity {

    @Shadow @Final private ContainerData dataAccess;
    @Shadow @Mutable public static List<List<Holder<MobEffect>>> BEACON_EFFECTS;
    @Shadow @Mutable private static Set<Holder<MobEffect>> VALID_EFFECTS;

    protected BeaconBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void calcium$addNightVision(CallbackInfo ci) {
        List<Holder<MobEffect>> secondaryTier = new ArrayList<>(BEACON_EFFECTS.getLast());
        secondaryTier.add(MobEffects.NIGHT_VISION);
        List<List<Holder<MobEffect>>> tiers = new ArrayList<>(BEACON_EFFECTS.subList(0, BEACON_EFFECTS.size() - 1));
        tiers.add(List.copyOf(secondaryTier));
        BEACON_EFFECTS = List.copyOf(tiers);
        Set<Holder<MobEffect>> validEffects = new HashSet<>(VALID_EFFECTS);
        validEffects.add(MobEffects.NIGHT_VISION);
        VALID_EFFECTS = validEffects;
    }

    @ModifyConstant(method = "applyEffects", constant = @Constant(intValue = 10, ordinal = 1))
    private static int calcium$extendRange(int original) {
        return 40;
    }

    @Inject(method = "createMenu", at = @At(value = "NEW", target = "net/minecraft/world/inventory/BeaconMenu"), cancellable = true)
    private void calcium$replaceMenu(int containerId, Inventory inventory, Player player, CallbackInfoReturnable<AbstractContainerMenu> cir) {
        cir.setReturnValue(new CustomBeaconScreenHandler(containerId, inventory, this.dataAccess, ContainerLevelAccess.create(this.level, this.worldPosition)));
    }

}