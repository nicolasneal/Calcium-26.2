package net.nicolas.calcium.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;

    // This class stores the mod's food property values and overrides for Vanilla food property values. This list does
    // not replace vanilla values entirely, so removing a Vanilla item would not remove its status as food.

public final class ModFoods {

    private ModFoods() {}

    public static void initialize() {
        overrideFood("apple", APPLE);
        overrideFood("baked_potato", BAKED_POTATO);
        overrideFood("beef", BEEF);
        overrideFood("beetroot", BEETROOT);
        overrideFood("beetroot_soup", BEETROOT_SOUP);
        overrideFood("bread", BREAD);
        overrideFood("carrot", CARROT);
        overrideFood("chicken", CHICKEN);
        overrideFood("chorus_fruit", CHORUS_FRUIT);
        overrideFood("cod", COD);
        overrideFood("cooked_beef", COOKED_BEEF);
        overrideFood("cooked_chicken", COOKED_CHICKEN);
        overrideFood("cooked_cod", COOKED_COD);
        overrideFood("cooked_mutton", COOKED_MUTTON);
        overrideFood("cooked_porkchop", COOKED_PORKCHOP);
        overrideFood("cooked_rabbit", COOKED_RABBIT);
        overrideFood("cooked_salmon", COOKED_SALMON);
        overrideFood("cookie", COOKIE);
        overrideFood("dried_kelp", DRIED_KELP);
        overrideFood("enchanted_golden_apple", ENCHANTED_GOLDEN_APPLE);
        overrideFood("glow_berries", GLOW_BERRIES);
        overrideFood("golden_apple", GOLDEN_APPLE);
        overrideFood("golden_carrot", GOLDEN_CARROT);
        overrideFood("honey_bottle", HONEY_BOTTLE);
        overrideFood("melon_slice", MELON_SLICE);
        overrideFood("mushroom_stew", MUSHROOM_STEW);
        overrideFood("mutton", MUTTON);
        overrideFood("poisonous_potato", POISONOUS_POTATO);
        overrideFood("porkchop", PORKCHOP);
        overrideFood("potato", POTATO);
        overrideFood("pufferfish", PUFFERFISH);
        overrideFood("pumpkin_pie", PUMPKIN_PIE);
        overrideFood("rabbit", RABBIT);
        overrideFood("rabbit_stew", RABBIT_STEW);
        overrideFood("rotten_flesh", ROTTEN_FLESH);
        overrideFood("salmon", SALMON);
        overrideFood("spider_eye", SPIDER_EYE);
        overrideFood("suspicious_stew", SUSPICIOUS_STEW);
        overrideFood("sweet_berries", SWEET_BERRIES);
        overrideFood("tropical_fish", TROPICAL_FISH);
    }

    private static void overrideFood(String item, FoodProperties food) {
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.add(ResourceKey.create(Registries.ITEM, Identifier.withDefaultNamespace(item)), (builder, context, key) -> builder.set(DataComponents.FOOD, food));
    }

    // VANILLA OVERRIDES

    public static final FoodProperties APPLE = new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build();
    public static final FoodProperties BAKED_POTATO = new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build();
    public static final FoodProperties BEEF = new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build();
    public static final FoodProperties BEETROOT = new FoodProperties.Builder().nutrition(1).saturationModifier(0.6F).build();
    public static final FoodProperties BEETROOT_SOUP = new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build();
    public static final FoodProperties BREAD = new FoodProperties.Builder().nutrition(6).saturationModifier(0.5F).build();
    public static final FoodProperties CARROT = new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).build();
    public static final FoodProperties CHICKEN = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties CHORUS_FRUIT = new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).alwaysEdible().build();
    public static final FoodProperties COD = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties COOKED_BEEF = new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build();
    public static final FoodProperties COOKED_CHICKEN = new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build();
    public static final FoodProperties COOKED_COD = new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build();
    public static final FoodProperties COOKED_MUTTON = new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build();
    public static final FoodProperties COOKED_PORKCHOP = new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build();
    public static final FoodProperties COOKED_RABBIT = new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build();
    public static final FoodProperties COOKED_SALMON = new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build();
    public static final FoodProperties COOKIE = new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build();
    public static final FoodProperties DRIED_KELP = new FoodProperties.Builder().nutrition(1).saturationModifier(0.3F).build();
    public static final FoodProperties ENCHANTED_GOLDEN_APPLE = new FoodProperties.Builder().nutrition(4).saturationModifier(1.2F).alwaysEdible().build();
    public static final FoodProperties GLOW_BERRIES = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties GOLDEN_APPLE = new FoodProperties.Builder().nutrition(4).saturationModifier(1.2F).alwaysEdible().build();
    public static final FoodProperties GOLDEN_CARROT = new FoodProperties.Builder().nutrition(6).saturationModifier(1.2F).build();
    public static final FoodProperties HONEY_BOTTLE = new FoodProperties.Builder().nutrition(6).saturationModifier(0.1F).alwaysEdible().build();
    public static final FoodProperties MELON_SLICE = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties MUSHROOM_STEW = new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build();
    public static final FoodProperties MUTTON = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties POISONOUS_POTATO = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties PORKCHOP = new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build();
    public static final FoodProperties POTATO = new FoodProperties.Builder().nutrition(1).saturationModifier(0.3F).build();
    public static final FoodProperties PUFFERFISH = new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).build();
    public static final FoodProperties PUMPKIN_PIE = new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build();
    public static final FoodProperties RABBIT = new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build();
    public static final FoodProperties RABBIT_STEW = new FoodProperties.Builder().nutrition(10).saturationModifier(0.6F).build();
    public static final FoodProperties ROTTEN_FLESH = new FoodProperties.Builder().nutrition(4).saturationModifier(0.1F).build();
    public static final FoodProperties SALMON = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties SPIDER_EYE = new FoodProperties.Builder().nutrition(2).saturationModifier(0.8F).build();
    public static final FoodProperties SUSPICIOUS_STEW = new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).alwaysEdible().build();
    public static final FoodProperties SWEET_BERRIES = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties TROPICAL_FISH = new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).build();
    public static final int CAKE_SLICE_NUTRITION = 4;
    public static final float CAKE_SLICE_SATURATION = 0.5F;

    // MOD FOODS

    public static final FoodProperties FISH = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties COOKED_FISH = new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build();
    public static final FoodProperties CHEVAL = new FoodProperties.Builder().nutrition(3).saturationModifier(0.2F).build();
    public static final FoodProperties COOKED_CHEVAL = new FoodProperties.Builder().nutrition(7).saturationModifier(0.8F).build();
    public static final FoodProperties BEAR = new FoodProperties.Builder().nutrition(3).saturationModifier(0.2F).build();
    public static final FoodProperties COOKED_BEAR = new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build();
    public static final FoodProperties CAMEL = new FoodProperties.Builder().nutrition(3).saturationModifier(0.3F).build();
    public static final FoodProperties COOKED_CAMEL = new FoodProperties.Builder().nutrition(7).saturationModifier(0.8F).build();
    public static final FoodProperties CHEVON = new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build();
    public static final FoodProperties COOKED_CHEVON = new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build();
    public static final FoodProperties FROG = new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build();
    public static final FoodProperties COOKED_FROG = new FoodProperties.Builder().nutrition(4).saturationModifier(1.0F).build();
    public static final FoodProperties TENTACLES = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties COOKED_TENTACLES = new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build();
    public static final FoodProperties COOKED_EGG = new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build();
    public static final FoodProperties CHOCOLATE = new FoodProperties.Builder().nutrition(4).saturationModifier(0.75F).build();
    public static final FoodProperties AZUREBERRIES = new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build();
    public static final FoodProperties WATER_BOWL = new FoodProperties.Builder().nutrition(0).alwaysEdible().build();

}