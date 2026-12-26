package net.nicolas.calcium.item;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;

    // This class stores overrides for Vanilla item components, including maximum stack sizes and enchantment glint.

public final class ModStacks {

    private ModStacks() {}

    public static void initialize() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            // Maximum Stack Size

            context.modify(Items.OAK_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SPRUCE_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BIRCH_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.JUNGLE_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.ACACIA_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.DARK_OAK_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MANGROVE_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.CHERRY_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.PALE_OAK_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.POPLAR_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BAMBOO_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.CRIMSON_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.WARPED_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));

            context.modify(Items.OAK_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SPRUCE_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BIRCH_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.JUNGLE_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.ACACIA_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.DARK_OAK_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MANGROVE_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.CHERRY_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.PALE_OAK_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.POPLAR_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BAMBOO_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.CRIMSON_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.WARPED_HANGING_SIGN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));

            context.modify(Items.OAK_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SPRUCE_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BIRCH_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.JUNGLE_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.ACACIA_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.DARK_OAK_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MANGROVE_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.CHERRY_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.PALE_OAK_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.POPLAR_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BAMBOO_RAFT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));

            context.modify(Items.OAK_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SPRUCE_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BIRCH_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.JUNGLE_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.ACACIA_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.DARK_OAK_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MANGROVE_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.CHERRY_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.PALE_OAK_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.POPLAR_CHEST_BOAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BAMBOO_CHEST_RAFT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));

            context.modify(Items.MINECART, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.CHEST_MINECART, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.FURNACE_MINECART, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.HOPPER_MINECART, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.TNT_MINECART, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.COMMAND_BLOCK_MINECART, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));

            Items.BED.forEach(bed -> context.modify(bed, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64)));
            Items.CUSHION.forEach(cushion -> context.modify(cushion, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64)));
            Items.BANNER.forEach(banner -> context.modify(banner, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64)));

            context.modify(Items.MUSIC_DISC_13, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_CAT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_BLOCKS, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_CHIRP, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_FAR, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_MALL, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_MELLOHI, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_STAL, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_STRAD, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_WARD, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_11, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_WAIT, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_OTHERSIDE, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_PIGSTEP, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_5, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_RELIC, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_CREATOR, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_CREATOR_MUSIC_BOX, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_PRECIPICE, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_TEARS, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_FLURRY, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_LAVA_CHICKEN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSIC_DISC_BOUNCE, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));

            context.modify(Items.FIELD_MASONED_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BORDURE_INDENTED_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.FLOWER_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.CREEPER_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SKULL_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MOJANG_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.GLOBE_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.PIGLIN_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.FLOW_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.GUSTER_BANNER_PATTERN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));

            context.modify(Items.ENDER_PEARL, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SNOWBALL, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.ICE_BALL, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BLUE_EGG, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.EGG, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BROWN_EGG, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));

            context.modify(Items.BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.WATER_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.LAVA_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.POWDER_SNOW_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MILK_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.PUFFERFISH_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SALMON_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.COD_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.TROPICAL_FISH_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.AXOLOTL_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SULFUR_CUBE_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.TADPOLE_BUCKET, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SPLASH_POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.LINGERING_POTION, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.HONEY_BOTTLE, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.CAKE, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.MUSHROOM_STEW, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.BEETROOT_SOUP, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.RABBIT_STEW, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.SUSPICIOUS_STEW, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.ARMOR_STAND, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.WRITTEN_BOOK, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.ENCHANTED_BOOK, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));
            context.modify(Items.GOAT_HORN, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 64));

            // Enchantment Glint

            context.modify(Items.NETHER_STAR, builder -> builder.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false));
        });
    }

}