package net.nicolas.calcium.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

    // This class stores the mod's biome registrations.

public class ModBiomes {

    public static final String MOD_ID = "calcium";

    // Land Biomes

    public static final ResourceKey<Biome> TUNDRA = register("tundra");
    public static final ResourceKey<Biome> ICE_SPIKES = register("ice_spikes");
    public static final ResourceKey<Biome> GLACIER = register("glacier");
    public static final ResourceKey<Biome> SNOWFIELD = register("snowfield");
    public static final ResourceKey<Biome> BOREAL_FOREST = register("boreal_forest");
    public static final ResourceKey<Biome> PLACEHOLDER = register("placeholder");
    public static final ResourceKey<Biome> STEPPE = register("steppe");
    public static final ResourceKey<Biome> MOORLAND = register("moorland");
    public static final ResourceKey<Biome> TAIGA = register("taiga");
    public static final ResourceKey<Biome> WINDSWEPT_FOREST = register("windswept_forest");
    public static final ResourceKey<Biome> REDWOODS = register("redwoods");
    public static final ResourceKey<Biome> KARST = register("karst");
    public static final ResourceKey<Biome> GRASSLAND = register("grassland");
    public static final ResourceKey<Biome> POPLAR_FOREST = register("poplar_forest");
    public static final ResourceKey<Biome> PINE_FOREST = register("pine_forest");
    public static final ResourceKey<Biome> MEADOW = register("meadow");
    public static final ResourceKey<Biome> PLAINS = register("plains");
    public static final ResourceKey<Biome> SUNFLOWER_FIELDS = register("sunflower_fields");
    public static final ResourceKey<Biome> LAVENDER_FIELDS = register("lavender_fields");
    public static final ResourceKey<Biome> OAK_FOREST = register("oak_forest");
    public static final ResourceKey<Biome> BIRCH_FOREST = register("birch_forest");
    public static final ResourceKey<Biome> ROOFED_FOREST = register("roofed_forest");
    public static final ResourceKey<Biome> PALE_GARDEN = register("pale_garden");
    public static final ResourceKey<Biome> HEATH = register("heath");
    public static final ResourceKey<Biome> PRAIRIE = register("prairie");
    public static final ResourceKey<Biome> WOODLAND = register("woodland");
    public static final ResourceKey<Biome> RAINFOREST = register("rainforest");
    public static final ResourceKey<Biome> BRUSHLAND = register("brushland");
    public static final ResourceKey<Biome> SAVANNA = register("savanna");
    public static final ResourceKey<Biome> THICKET = register("thicket");
    public static final ResourceKey<Biome> JUNGLE = register("jungle");
    public static final ResourceKey<Biome> BAMBOO_JUNGLE = register("bamboo_jungle");
    public static final ResourceKey<Biome> BADLANDS = register("badlands");
    public static final ResourceKey<Biome> DESERT = register("desert");
    public static final ResourceKey<Biome> OASIS = register("oasis");
    public static final ResourceKey<Biome> VELD = register("veld");
    public static final ResourceKey<Biome> DRY_FOREST = register("dry_forest");
    public static final ResourceKey<Biome> DUNES = register("dunes");
    public static final ResourceKey<Biome> HAMADA = register("hamada");

    public static final ResourceKey<Biome> HILLS = register("hills");
    public static final ResourceKey<Biome> CHERRY_GROVE = register("cherry_grove");
    public static final ResourceKey<Biome> MESA = register("mesa");

    public static final ResourceKey<Biome> FRIGID_PEAKS = register("frigid_peaks");
    public static final ResourceKey<Biome> SNOWY_PEAKS = register("snowy_peaks");
    public static final ResourceKey<Biome> ROCKY_PEAKS = register("rocky_peaks");
    public static final ResourceKey<Biome> DESERT_PEAKS = register("desert_peaks");
    public static final ResourceKey<Biome> TORRID_PEAKS = register("torrid_peaks");

    public static final ResourceKey<Biome> BOG = register("bog");
    public static final ResourceKey<Biome> FEN = register("fen");
    public static final ResourceKey<Biome> MARSH = register("marsh");
    public static final ResourceKey<Biome> WILLOW_SWAMP = register("willow_swamp");
    public static final ResourceKey<Biome> MANGROVE_SWAMP = register("mangrove_swamp");

    public static final ResourceKey<Biome> FRIGID_SHORE = register("frigid_shore");
    public static final ResourceKey<Biome> BITTER_SHORE = register("bitter_shore");
    public static final ResourceKey<Biome> COLD_SHORE = register("cold_shore");
    public static final ResourceKey<Biome> SHORE = register("shore");
    public static final ResourceKey<Biome> BEACH = register("beach");

    public static final ResourceKey<Biome> BITTER_MUSHROOM_ISLES = register("bitter_mushroom_isles");
    public static final ResourceKey<Biome> COLD_MUSHROOM_ISLES = register("cold_mushroom_isles");
    public static final ResourceKey<Biome> MUSHROOM_ISLES = register("mushroom_isles");

    // Water Biomes

    public static final ResourceKey<Biome> FRIGID_SHOAL = register("frigid_shoal");
    public static final ResourceKey<Biome> BITTER_SHOAL = register("bitter_shoal");
    public static final ResourceKey<Biome> COLD_SHOAL = register("cold_shoal");
    public static final ResourceKey<Biome> SEAGRASS_MEADOW = register("seagrass_meadow");
    public static final ResourceKey<Biome> SEA_STACKS = register("sea_stacks");
    public static final ResourceKey<Biome> SHOAL = register("shoal");
    public static final ResourceKey<Biome> CORAL_REEF = register("coral_reef");

    public static final ResourceKey<Biome> FRIGID_KELP_FOREST = register("frigid_kelp_forest");
    public static final ResourceKey<Biome> FRIGID_MARINE_LAWN = register("frigid_marine_lawn");
    public static final ResourceKey<Biome> FRIGID_ROCKY_FLATS = register("frigid_rocky_flats");
    public static final ResourceKey<Biome> BITTER_KELP_FOREST = register("bitter_kelp_forest");
    public static final ResourceKey<Biome> BITTER_MARINE_LAWN = register("bitter_marine_lawn");
    public static final ResourceKey<Biome> BITTER_ROCKY_FLATS = register("bitter_rocky_flats");
    public static final ResourceKey<Biome> COLD_KELP_FOREST = register("cold_kelp_forest");
    public static final ResourceKey<Biome> COLD_MARINE_LAWN = register("cold_marine_lawn");
    public static final ResourceKey<Biome> COLD_ROCKY_FLATS = register("cold_rocky_flats");
    public static final ResourceKey<Biome> KELP_FOREST = register("kelp_forest");
    public static final ResourceKey<Biome> MARINE_LAWN = register("marine_lawn");
    public static final ResourceKey<Biome> ROCKY_FLATS = register("rocky_flats");

    public static final ResourceKey<Biome> FRIGID_ABYSSAL_GARDEN = register("frigid_abyssal_garden");
    public static final ResourceKey<Biome> FRIGID_HADAL_BASIN = register("frigid_hadal_basin");
    public static final ResourceKey<Biome> FRIGID_DEEPWATER_RUBBLE = register("frigid_deepwater_rubble");
    public static final ResourceKey<Biome> BITTER_ABYSSAL_GARDEN = register("bitter_abyssal_garden");
    public static final ResourceKey<Biome> BITTER_HADAL_BASIN = register("bitter_hadal_basin");
    public static final ResourceKey<Biome> BITTER_DEEPWATER_RUBBLE = register("bitter_deepwater_rubble");
    public static final ResourceKey<Biome> ABYSSAL_GARDEN = register("abyssal_garden");
    public static final ResourceKey<Biome> HADAL_BASIN = register("hadal_basin");
    public static final ResourceKey<Biome> DEEPWATER_RUBBLE = register("deepwater_rubble");

    private static ResourceKey<Biome> register(final String name) {
        return ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MOD_ID, name));
    }

}