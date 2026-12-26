package net.nicolas.calcium.item;

import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.DebugStickState;
import net.minecraft.world.level.material.Fluids;
import net.nicolas.calcium.block.ModBlocks;
import net.nicolas.calcium.entity.ModEntities;
import net.nicolas.calcium.item.custom.EctoplasmBucketItem;
import net.nicolas.calcium.item.custom.SignalCardItem;
import net.nicolas.calcium.item.custom.WrenchItem;
import net.nicolas.calcium.sound.ModSoundGroups;

import java.util.function.Function;

import static net.minecraft.world.item.Items.BOWL;

    // This class stores the mod's item registrations.

public final class ModItems {

    public static final String MOD_ID = "calcium";

    // BLOCKS (4)

    public static final Item WILLOW_SIGN = register("willow_sign", properties -> new StandingAndWallBlockItem(ModBlocks.WILLOW_SIGN, ModBlocks.WILLOW_WALL_SIGN, Direction.DOWN, properties), new Item.Properties().useBlockDescriptionPrefix().stacksTo(64).signText());
    public static final Item CHORUS_SIGN = register("chorus_sign", properties -> new StandingAndWallBlockItem(ModBlocks.CHORUS_SIGN, ModBlocks.CHORUS_WALL_SIGN, Direction.DOWN, properties), new Item.Properties().useBlockDescriptionPrefix().stacksTo(64).signText());
    public static final Item WILLOW_HANGING_SIGN = register("willow_hanging_sign", properties -> new HangingSignItem(ModBlocks.WILLOW_HANGING_SIGN, ModBlocks.WILLOW_WALL_HANGING_SIGN, properties), new Item.Properties().useBlockDescriptionPrefix().stacksTo(64).signText());
    public static final Item CHORUS_HANGING_SIGN = register("chorus_hanging_sign", properties -> new HangingSignItem(ModBlocks.CHORUS_HANGING_SIGN, ModBlocks.CHORUS_WALL_HANGING_SIGN, properties), new Item.Properties().useBlockDescriptionPrefix().stacksTo(64).signText());

    // TRANSPORTATION (4)

    public static final Item WILLOW_BOAT = register("willow_boat", BoatItem::new, new Item.Properties().stacksTo(64).spawns(ModEntities.WILLOW_BOAT).dispensed(DispenseBehaviorIds.BOAT));
    public static final Item WILLOW_CHEST_BOAT = register("willow_chest_boat", BoatItem::new, new Item.Properties().stacksTo(64).spawns(ModEntities.WILLOW_CHEST_BOAT).dispensed(DispenseBehaviorIds.BOAT));
    public static final Item CHORUS_BOAT = register("chorus_boat", BoatItem::new, new Item.Properties().stacksTo(64).spawns(ModEntities.CHORUS_BOAT).dispensed(DispenseBehaviorIds.BOAT));
    public static final Item CHORUS_CHEST_BOAT = register("chorus_chest_boat", BoatItem::new, new Item.Properties().stacksTo(64).spawns(ModEntities.CHORUS_CHEST_BOAT).dispensed(DispenseBehaviorIds.BOAT));

    // INGREDIENTS (19)

    public static final Item RAW_SHADOLINE = register("raw_shadoline", Item::new, new Item.Properties().stacksTo(64));
    public static final Item NETHERITE_NUGGET = register("netherite_nugget", Item::new, new Item.Properties().stacksTo(64));
    public static final Item SHADOLINE_NUGGET = register("shadoline_nugget", Item::new, new Item.Properties().stacksTo(64));
    public static final Item SHADOLINE_INGOT = register("shadoline_ingot", Item::new, new Item.Properties().stacksTo(64));
    public static final Item WOODEN_ROD = register("wooden_rod", Item::new, new Item.Properties().stacksTo(64));
    public static final Item PUMPKIN_SLICE = register("pumpkin_slice", Item::new, new Item.Properties().stacksTo(64));
    public static final Item FLOUR = register("flour", Item::new, new Item.Properties().stacksTo(64));
    public static final Item DOUGH = register("dough", Item::new, new Item.Properties().stacksTo(64));
    public static final Item BATTER = register("batter", Item::new, new Item.Properties().stacksTo(64));

    public static final Item HIDE = register("hide", Item::new, new Item.Properties().stacksTo(64));
    public static final Item FUR = register("fur", Item::new, new Item.Properties().stacksTo(64));
    public static final Item PIXIE_DUST = register("pixie_dust", Item::new, new Item.Properties().stacksTo(64));
    public static final Item FOUR_LEAF_CLOVER = register("four_leaf_clover", Item::new, new Item.Properties().stacksTo(64));
    public static final Item DOLPHIN_FIN = register("dolphin_fin", Item::new, new Item.Properties().stacksTo(64));
    public static final Item PEARL = register("pearl", Item::new, new Item.Properties().stacksTo(64));
    public static final Item GHAST_TENTACLE = register("ghast_tentacle", Item::new, new Item.Properties().stacksTo(64));
    public static final Item WARDEN_HEART = register("warden_heart", Item::new, new Item.Properties().stacksTo(64));

    public static final Item WATER_BOWL = register("water_bowl", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.WATER_BOWL).component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK).usingConvertsTo(BOWL).craftRemainder(BOWL));

    public static final Item CRESCENT_BANNER_PATTERN = register("crescent_banner_pattern", Item::new, new Item.Properties().stacksTo(64).delayedComponent(DataComponents.PROVIDES_BANNER_PATTERNS, context -> context.getOrThrow(TagKey.create(Registries.BANNER_PATTERN, Identifier.fromNamespaceAndPath(MOD_ID, "pattern_item/crescent")))));

    // FOOD AND DRINK (20)

    public static final Item AZUREBERRIES = register("azureberries", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.AZUREBERRIES));
    public static final Item CHEVAL = register("cheval", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.CHEVAL));
    public static final Item COOKED_CHEVAL = register("cooked_cheval", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.COOKED_CHEVAL));
    public static final Item BEAR = register("bear", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.BEAR));
    public static final Item COOKED_BEAR = register("cooked_bear", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.COOKED_BEAR));
    public static final Item CAMEL = register("camel", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.CAMEL));
    public static final Item COOKED_CAMEL = register("cooked_camel", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.COOKED_CAMEL));
    public static final Item CHEVON = register("chevon", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.CHEVON));
    public static final Item COOKED_CHEVON = register("cooked_chevon", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.COOKED_CHEVON));
    public static final Item FROG = register("frog", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.FROG));
    public static final Item COOKED_FROG = register("cooked_frog", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.COOKED_FROG));
    public static final Item FISH = register("fish", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.FISH));
    public static final Item COOKED_FISH = register("cooked_fish", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.COOKED_FISH));
    public static final Item TENTACLES = register("tentacles", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.TENTACLES));
    public static final Item COOKED_TENTACLES = register("cooked_tentacles", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.COOKED_TENTACLES));
    public static final Item COOKED_EGG = register("cooked_egg", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.COOKED_EGG));
    public static final Item CHOCOLATE = register("chocolate", Item::new, new Item.Properties().stacksTo(64).food(ModFoods.CHOCOLATE));
    public static final Item CHOCOLATE_CAKE = register("chocolate_cake", properties -> new BlockItem(ModBlocks.CHOCOLATE_CAKE, properties), new Item.Properties().useBlockDescriptionPrefix().stacksTo(64));
    public static final Item PUMPKIN_CAKE_ROLL = register("pumpkin_cake_roll", properties -> new BlockItem(ModBlocks.PUMPKIN_CAKE_ROLL, properties), new Item.Properties().useBlockDescriptionPrefix().stacksTo(64));
    public static final Item CHORUS_CAKE_ROLL = register("chorus_cake_roll", properties -> new BlockItem(ModBlocks.CHORUS_CAKE_ROLL, properties), new Item.Properties().useBlockDescriptionPrefix().stacksTo(64));

    // SEEDS (3)

    public static final Item AZUREBERRY_SEEDS = register("azureberry_seeds", properties -> new BlockItem(ModBlocks.AZUREBERRY_VINES, properties), new Item.Properties().stacksTo(64));
    public static final Item GUZMANIA_SEEDS = register("guzmania_seeds", properties -> new BlockItem(ModBlocks.GUZMANIA_CROP, properties), new Item.Properties().stacksTo(64));
    public static final Item MANEDROP_SEEDS = register("manedrop_seeds", properties -> new BlockItem(ModBlocks.MANEDROP_CROP, properties), new Item.Properties().stacksTo(64));

    // TOOLS & UTILITY (12, 1)

    public static final Item SIGNAL_CARD = register("signal_card", SignalCardItem::new, new Item.Properties().stacksTo(64));
    public static final DataComponentType<GlobalPos> LINKED_FEED = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "linked_feed"), DataComponentType.<GlobalPos>builder().persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC).build());
    public static final Item WRENCH = register("wrench", WrenchItem::new, new Item.Properties().durability(238).enchantable(14).component(DataComponents.DEBUG_STICK_STATE, DebugStickState.EMPTY));
    public static final Item BABY_SUNFISH_BUCKET = register("baby_sunfish_bucket", properties -> new MobBucketItem(ModEntities.SUNFISH, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, properties), new Item.Properties().craftRemainder(Items.BUCKET).dispensed(DispenseBehaviorIds.FILLED_BUCKET).stacksTo(64));
    public static final Item ECTOPLASM_BUCKET = register("ectoplasm_bucket", properties -> new EctoplasmBucketItem(ModBlocks.ECTOPLASM_FLUID, properties), new Item.Properties().craftRemainder(Items.BUCKET).dispensed(DispenseBehaviorIds.FILLED_BUCKET).stacksTo(64));
    public static final Item COPPER_COIN = register("copper_coin", Item::new, new Item.Properties().stacksTo(64));
    public static final Item IRON_COIN = register("iron_coin", Item::new, new Item.Properties().stacksTo(64));
    public static final Item GOLD_COIN = register("gold_coin", Item::new, new Item.Properties().stacksTo(64));
    public static final Item NETHERITE_COIN = register("netherite_coin", Item::new, new Item.Properties().stacksTo(64));
    public static final Item MUSIC_DISC_EPILOGUE = register("music_disc_epilogue", Item::new, new Item.Properties().jukeboxPlayable(ModSoundGroups.EPILOGUE).stacksTo(64));
    public static final Item MUSIC_DISC_BLISS = register("music_disc_bliss", Item::new, new Item.Properties().jukeboxPlayable(ModSoundGroups.BLISS).stacksTo(64));
    public static final Item MUSIC_DISC_DECAY = register("music_disc_decay", Item::new, new Item.Properties().jukeboxPlayable(ModSoundGroups.DECAY).stacksTo(64));
    public static final Item MUSIC_DISC_GLARE = register("music_disc_glare", Item::new, new Item.Properties().jukeboxPlayable(ModSoundGroups.GLARE).stacksTo(64));

    // SPAWN EGGS (3)

    public static final Item SUNFISH_SPAWN_EGG = register("sunfish_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.SUNFISH).dispensed(DispenseBehaviorIds.SPAWN_EGG).stacksTo(64));
    public static final Item SEA_COW_SPAWN_EGG = register("sea_cow_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.SEA_COW).dispensed(DispenseBehaviorIds.SPAWN_EGG).stacksTo(64));
    public static final Item GIANT_CLAM_SPAWN_EGG = register("giant_clam_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(ModEntities.GIANT_CLAM).dispensed(DispenseBehaviorIds.SPAWN_EGG).stacksTo(64));

    private ModItems() {}

    public static void initialize() {}

    private static <T extends Item> T register(String name, Function<Item.Properties, T> constructor, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
        T item = constructor.apply(properties.setId(key));
        if (item instanceof BlockItem blockItem) {
            blockItem.registerBlocks(Item.BY_BLOCK, item);
        }
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

}