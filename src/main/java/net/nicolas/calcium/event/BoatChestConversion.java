package net.nicolas.calcium.event;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CopperChestBlock;

import java.util.List;

public class BoatChestConversion {

    public static final AttachmentType<Block> BOAT_CHEST = AttachmentRegistry.create(
        Identifier.fromNamespaceAndPath("calcium", "boat_chest"),
        builder -> builder
            .persistent(BuiltInRegistries.BLOCK.byNameCodec())
            .syncWith(ByteBufCodecs.registry(Registries.BLOCK), AttachmentSyncPredicate.all())
    );

    public static void registerEvents() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            Block copperChest = stack.getItem() instanceof BlockItem item && item.getBlock() instanceof CopperChestBlock block ? block : null;
            if (!stack.is(Items.CHEST) && copperChest == null || player.isSpectator() || !(entity instanceof AbstractBoat boat) || boat instanceof AbstractChestBoat || boat.getPassengers().size() > 1) {
                return InteractionResult.PASS;
            }

            EntityType<?> chestType = chestVariant(boat.getType());
            if (chestType == null) {
                return InteractionResult.PASS;
            }

            if (level instanceof ServerLevel serverLevel && chestType.create(serverLevel, EntitySpawnReason.CONVERSION) instanceof AbstractChestBoat chestBoat) {
                if (copperChest != null) {
                    chestBoat.setAttached(BOAT_CHEST, copperChest);
                }
                convert(serverLevel, boat, chestBoat);
                serverLevel.playSound(null, boat.blockPosition(), SoundEvents.LLAMA_CHEST, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (!player.getAbilities().instabuild) {
                    stack.consume(1, player);
                }
            }
            return InteractionResult.SUCCESS;
        });
    }

    private static EntityType<?> chestVariant(EntityType<?> boatType) {
        Identifier key = EntityType.getKey(boatType);
        String path = key.getPath();
        String chestPath;
        if (path.endsWith("_boat")) {
            chestPath = path.substring(0, path.length() - "_boat".length()) + "_chest_boat";
        } else if (path.endsWith("_raft")) {
            chestPath = path.substring(0, path.length() - "_raft".length()) + "_chest_raft";
        } else {
            return null;
        }
        return BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath(key.getNamespace(), chestPath)).orElse(null);
    }

    private static void convert(ServerLevel level, AbstractBoat boat, AbstractChestBoat chestBoat) {
        List<Entity> passengers = List.copyOf(boat.getPassengers());
        Entity leashHolder = boat.getLeashHolder();

        chestBoat.snapTo(boat.getX(), boat.getY(), boat.getZ(), boat.getYRot(), boat.getXRot());
        chestBoat.setDeltaMovement(boat.getDeltaMovement());
        chestBoat.setCustomName(boat.getCustomName());
        chestBoat.setCustomNameVisible(boat.isCustomNameVisible());

        boat.ejectPassengers();
        if (leashHolder != null) {
            boat.removeLeash();
        }
        boat.discard();

        level.addFreshEntity(chestBoat);
        if (leashHolder != null) {
            chestBoat.setLeashedTo(leashHolder, true);
        }
        for (Entity passenger : passengers) {
            passenger.startRiding(chestBoat, true, false);
        }
    }

}