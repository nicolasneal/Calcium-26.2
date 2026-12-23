package net.nicolas.calcium.worldgen;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.nicolas.calcium.worldgen.density.BiomeWeirdnessFunction;
import net.nicolas.calcium.worldgen.density.ShoreDistanceFunction;

import java.util.function.Consumer;

public final class CalciumOverworldBiomeBuilder {

    public static final ThreadLocal<Boolean> VANILLA_BOOTSTRAP = ThreadLocal.withInitial(() -> false);

    private static final int FRIGID = 0;
    private static final int BITTER = 1;
    private static final int COLD = 2;
    private static final int COOL = 3;
    private static final int CLEMENT = 4;
    private static final int WARM = 5;
    private static final int HOT = 6;
    private static final int ARID = 7;
    private static final int TORRID = 8;

    private final Climate.Parameter fullRange = Climate.Parameter.span(-1.0F, 1.0F);
    private final Climate.Parameter fullWeirdness = Climate.Parameter.span(-1.0F, BiomeWeirdnessFunction.STRIDE * (BiomeWeirdnessFunction.MAX_VARIANTS - 1) + 1.0F);

    private final Climate.Parameter[] temperatures = new Climate.Parameter[]{
        Climate.Parameter.point(-1.0F),
        Climate.Parameter.span(-0.999F, -0.75F),
        Climate.Parameter.span(-0.75F, -0.5F),
        Climate.Parameter.span(-0.5F, -0.25F),
        Climate.Parameter.span(-0.25F, 0.25F),
        Climate.Parameter.span(0.25F, 0.5F),
        Climate.Parameter.span(0.5F, 0.75F),
        Climate.Parameter.span(0.75F, 0.999F),
        Climate.Parameter.point(1.0F)
    };
    private final Climate.Parameter[] humidities = new Climate.Parameter[]{
        Climate.Parameter.span(-1.0F, -0.08F),
        Climate.Parameter.span(-0.08F, 0.16F),
        Climate.Parameter.span(0.16F, 1.0F)
    };
    private final Climate.Parameter[] erosions = new Climate.Parameter[]{
        Climate.Parameter.span(-1.0F, -0.78F),
        Climate.Parameter.span(-0.78F, -0.375F),
        Climate.Parameter.span(-0.375F, -0.2225F),
        Climate.Parameter.span(-0.2225F, 0.05F),
        Climate.Parameter.span(0.05F, 0.45F),
        Climate.Parameter.span(0.45F, 0.6F),
        Climate.Parameter.span(0.6F, 1.0F)
    };

    private final Climate.Parameter depthsContinentalness = Climate.Parameter.span(-1.2F, ShoreDistanceFunction.DEPTHS_EDGE);
    private final Climate.Parameter shelfContinentalness = Climate.Parameter.span(ShoreDistanceFunction.DEPTHS_EDGE, ShoreDistanceFunction.SHELF_EDGE);
    private final Climate.Parameter shallowsContinentalness = Climate.Parameter.span(ShoreDistanceFunction.SHELF_EDGE, ShoreDistanceFunction.SHORE_EDGE);
    private final Climate.Parameter coastContinentalness = Climate.Parameter.span(ShoreDistanceFunction.SHORE_EDGE, ShoreDistanceFunction.COAST_EDGE);
    private final Climate.Parameter inlandContinentalness = Climate.Parameter.span(-0.11F, 0.55F);
    private final Climate.Parameter nearInlandContinentalness = Climate.Parameter.span(ShoreDistanceFunction.COAST_EDGE, 0.03F);
    private final Climate.Parameter midInlandContinentalness = Climate.Parameter.span(0.03F, 0.3F);
    private final Climate.Parameter farInlandContinentalness = Climate.Parameter.span(0.3F, 1.0F);

    private final ResourceKey<Biome>[][] lowlandsBiomes = new ResourceKey[][]{
        {ModBiomes.TUNDRA, ModBiomes.TUNDRA, ModBiomes.TUNDRA},
        {ModBiomes.SNOWFIELD, ModBiomes.BOREAL_FOREST, ModBiomes.OLD_GROWTH},
        {ModBiomes.MOORLAND, ModBiomes.TAIGA, ModBiomes.REDWOODS},
        {ModBiomes.MEADOW, ModBiomes.DAPPLED_FOREST, ModBiomes.PINE_FOREST},
        {ModBiomes.PLAINS, ModBiomes.OAK_FOREST, ModBiomes.ROOFED_FOREST},
        {ModBiomes.PRAIRIE, ModBiomes.WOODLAND, ModBiomes.RAINFOREST},
        {ModBiomes.SAVANNA, ModBiomes.THICKET, ModBiomes.JUNGLE},
        {ModBiomes.DESERT, ModBiomes.VELD, ModBiomes.DRY_FOREST},
        {ModBiomes.DUNES, ModBiomes.DUNES, ModBiomes.DUNES}
    };
    private final ResourceKey<Biome>[][] lowlandsVariant1Biomes = new ResourceKey[][]{
        {null, null, null},
        {null, null, null},
        {null, null, null},
        {null, null, null},
        {ModBiomes.SUNFLOWER_FIELDS, ModBiomes.FLOWER_FOREST, null},
        {null, null, null},
        {ModBiomes.SHRUBLAND, null, null},
        {null, null, null},
        {null, null, null}
    };
    private final ResourceKey<Biome>[][] lowlandsVariant2Biomes = new ResourceKey[][]{
        {null, null, null},
        {null, null, null},
        {null, null, null},
        {null, null, null},
        {ModBiomes.LAVENDER_FIELDS, ModBiomes.BIRCH_FOREST, ModBiomes.PALE_GARDEN},
        {null, null, null},
        {ModBiomes.SHRUBLAND, null, ModBiomes.BAMBOO_JUNGLE},
        {null, null, null},
        {null, null, null}
    };
    private final ResourceKey<Biome>[] midlandsBiomes = new ResourceKey[]{
        ModBiomes.TUNDRA,
        ModBiomes.ICE_SPIKES,
        ModBiomes.HILLS,
        ModBiomes.STEPPE,
        ModBiomes.CHERRY_GROVE,
        ModBiomes.PLATEAU,
        ModBiomes.MESA,
        ModBiomes.BADLANDS,
        ModBiomes.DUNES
    };
    private final ResourceKey<Biome>[] highlandsBiomes = new ResourceKey[]{
        ModBiomes.FRIGID_PEAKS,
        ModBiomes.SNOWY_PEAKS,
        ModBiomes.SNOWY_PEAKS,
        ModBiomes.ROCKY_PEAKS,
        ModBiomes.ROCKY_PEAKS,
        ModBiomes.ROCKY_PEAKS,
        ModBiomes.DESERT_PEAKS,
        ModBiomes.DESERT_PEAKS,
        ModBiomes.TORRID_PEAKS
    };

    private final ResourceKey<Biome>[] coastBiomes = new ResourceKey[]{
        ModBiomes.FRIGID_SHORE,
        ModBiomes.BITTER_SHORE,
        ModBiomes.COLD_SHORE,
        ModBiomes.BEACH,
        ModBiomes.BEACH,
        ModBiomes.BEACH,
        ModBiomes.BEACH,
        ModBiomes.BEACH,
        ModBiomes.BEACH
    };

    private final ResourceKey<Biome>[] marshBiomes = new ResourceKey[]{
        null,
        null,
        ModBiomes.BOG,
        ModBiomes.FEN,
        ModBiomes.MARSH,
        ModBiomes.WILLOW_SWAMP,
        ModBiomes.MANGROVE_SWAMP,
        null,
        null
    };

    private final ResourceKey<Biome>[][] shallowsBiomes = new ResourceKey[][]{
        {ModBiomes.FRIGID_SHOAL, ModBiomes.FRIGID_SHOAL, ModBiomes.FRIGID_SHOAL},
        {ModBiomes.BITTER_SHOAL, ModBiomes.BITTER_SHOAL, ModBiomes.BITTER_SHOAL},
        {ModBiomes.COLD_SHOAL, ModBiomes.COLD_SHOAL, ModBiomes.COLD_SHOAL},
        {ModBiomes.SEAGRASS_MEADOW, ModBiomes.SEA_STACKS, ModBiomes.SHOAL},
        {ModBiomes.SEAGRASS_MEADOW, ModBiomes.SEA_STACKS, ModBiomes.SHOAL},
        {ModBiomes.SEAGRASS_MEADOW, ModBiomes.SEA_STACKS, ModBiomes.SHOAL},
        {ModBiomes.CORAL_REEF, ModBiomes.SEAGRASS_MEADOW, ModBiomes.SEA_STACKS},
        {ModBiomes.CORAL_REEF, ModBiomes.SEAGRASS_MEADOW, ModBiomes.SEA_STACKS},
        {ModBiomes.SHOAL, ModBiomes.SHOAL, ModBiomes.SHOAL}
    };
    private final ResourceKey<Biome>[][] shelfBiomes = new ResourceKey[][]{
        {ModBiomes.FRIGID_KELP_FOREST, ModBiomes.FRIGID_MARINE_LAWN, ModBiomes.FRIGID_ROCKY_FLATS},
        {ModBiomes.BITTER_KELP_FOREST, ModBiomes.BITTER_MARINE_LAWN, ModBiomes.BITTER_ROCKY_FLATS},
        {ModBiomes.COLD_KELP_FOREST, ModBiomes.COLD_MARINE_LAWN, ModBiomes.COLD_ROCKY_FLATS},
        {ModBiomes.KELP_FOREST, ModBiomes.MARINE_LAWN, ModBiomes.ROCKY_FLATS},
        {ModBiomes.KELP_FOREST, ModBiomes.MARINE_LAWN, ModBiomes.ROCKY_FLATS},
        {ModBiomes.KELP_FOREST, ModBiomes.MARINE_LAWN, ModBiomes.ROCKY_FLATS},
        {ModBiomes.KELP_FOREST, ModBiomes.MARINE_LAWN, ModBiomes.ROCKY_FLATS},
        {ModBiomes.KELP_FOREST, ModBiomes.MARINE_LAWN, ModBiomes.ROCKY_FLATS},
        {ModBiomes.MARINE_LAWN, ModBiomes.MARINE_LAWN, ModBiomes.MARINE_LAWN}
    };
    private final ResourceKey<Biome>[][] depthsBiomes = new ResourceKey[][]{
        {ModBiomes.FRIGID_ABYSSAL_GARDEN, ModBiomes.FRIGID_HADAL_BASIN, ModBiomes.FRIGID_DEEPWATER_RUBBLE},
        {ModBiomes.BITTER_ABYSSAL_GARDEN, ModBiomes.BITTER_HADAL_BASIN, ModBiomes.BITTER_DEEPWATER_RUBBLE},
        {ModBiomes.ABYSSAL_GARDEN, ModBiomes.HADAL_BASIN, ModBiomes.DEEPWATER_RUBBLE},
        {ModBiomes.ABYSSAL_GARDEN, ModBiomes.HADAL_BASIN, ModBiomes.DEEPWATER_RUBBLE},
        {ModBiomes.ABYSSAL_GARDEN, ModBiomes.HADAL_BASIN, ModBiomes.DEEPWATER_RUBBLE},
        {ModBiomes.ABYSSAL_GARDEN, ModBiomes.HADAL_BASIN, ModBiomes.DEEPWATER_RUBBLE},
        {ModBiomes.ABYSSAL_GARDEN, ModBiomes.HADAL_BASIN, ModBiomes.DEEPWATER_RUBBLE},
        {ModBiomes.ABYSSAL_GARDEN, ModBiomes.HADAL_BASIN, ModBiomes.DEEPWATER_RUBBLE},
        {ModBiomes.ABYSSAL_GARDEN, ModBiomes.HADAL_BASIN, ModBiomes.DEEPWATER_RUBBLE}
    };

    public void addBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        this.addOffCoastBiomes(biomes);
        this.addCoastBiomes(biomes);
        this.addInlandBiomes(biomes);
        this.addUndergroundBiomes(biomes);
    }

    private void addOffCoastBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];

            for (int variant = 0; variant < BiomeWeirdnessFunction.MAX_VARIANTS; variant++) {
                this.addOceanBiome(biomes, temperature, this.depthsContinentalness, variant, this.depthsBiomes[temperatureIndex][variant]);
                this.addOceanBiome(biomes, temperature, this.shelfContinentalness, variant, this.shelfBiomes[temperatureIndex][variant]);
                this.addOceanBiome(biomes, temperature, this.shallowsContinentalness, variant, this.shallowsBiomes[temperatureIndex][variant]);
            }
        }
    }

    private void addOceanBiome(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter temperature, Climate.Parameter continentalness, int variant, ResourceKey<Biome> biome) {
        if (biome != null) {
            this.addSurfaceBiome(biomes, temperature, this.fullRange, continentalness, this.fullRange, this.variantSpan(0.0F, 1.0F, variant), 0.0F, biome);
        }
    }

    private void addInlandBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        for (int variant = 0; variant < BiomeWeirdnessFunction.MAX_VARIANTS; variant++) {
            this.addLowSlice(biomes, this.variantSpan(0.0F, 0.2667F, variant), variant);
            this.addMidSlice(biomes, this.variantSpan(0.2667F, 0.4F, variant), variant);
            this.addHighSlice(biomes, this.variantSpan(0.4F, 0.5667F, variant), variant);
            this.addPeaks(biomes, this.variantSpan(0.5667F, 1.0F, variant), variant);
        }
    }

    private void addCoastBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];
            ResourceKey<Biome> coast = this.coastBiomes[temperatureIndex];
            ResourceKey<Biome> marsh = this.marshBiomes[temperatureIndex];

            for (int variant = 0; variant < BiomeWeirdnessFunction.MAX_VARIANTS; variant++) {
                if (marsh == null) {
                    this.addCoastBiome(biomes, temperature, this.fullRange, this.variantSpan(0.0F, 1.0F, variant), coast);
                } else {
                    this.addCoastBiome(biomes, temperature, Climate.Parameter.span(this.erosions[0], this.erosions[5]), this.variantSpan(0.0F, 1.0F, variant), coast);
                    this.addCoastBiome(biomes, temperature, this.erosions[6], this.variantSpan(0.0F, 1.0F, variant), marsh);
                }
            }
        }
    }

    private void addCoastBiome(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter temperature, Climate.Parameter erosion, Climate.Parameter weirdness, ResourceKey<Biome> biome) {
        this.addSurfaceBiome(biomes, temperature, this.fullRange, this.coastContinentalness, erosion, weirdness, 0.0F, biome);
    }

    private void addPeaks(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter weirdness, int variant) {
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];

            for (int humidityIndex = 0; humidityIndex < this.humidities.length; humidityIndex++) {
                Climate.Parameter humidity = this.humidities[humidityIndex];

                ResourceKey<Biome> lowlandsBiome = this.pickLowlandsBiome(temperatureIndex, humidityIndex, variant);
                ResourceKey<Biome> midlandsBiome = this.pickMidlandsBiome(temperatureIndex);
                ResourceKey<Biome> highlandsBiome = this.pickHighlandsBiome(temperatureIndex);

                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[0], weirdness, 0.0F, highlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[1], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[1], weirdness, 0.0F, highlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[2], this.erosions[3]), weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[2], weirdness, 0.0F, midlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.midInlandContinentalness, this.erosions[3], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.farInlandContinentalness, this.erosions[3], weirdness, 0.0F, midlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[4], this.erosions[5]), weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0F, this.pickMarshBiome(temperatureIndex, humidityIndex, variant));
            }
        }
    }

    private void addHighSlice(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter weirdness, int variant) {
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];

            for (int humidityIndex = 0; humidityIndex < this.humidities.length; humidityIndex++) {
                Climate.Parameter humidity = this.humidities[humidityIndex];

                ResourceKey<Biome> lowlandsBiome = this.pickLowlandsBiome(temperatureIndex, humidityIndex, variant);
                ResourceKey<Biome> midlandsBiome = this.pickMidlandsBiome(temperatureIndex);
                ResourceKey<Biome> highlandsBiome = this.pickHighlandsBiome(temperatureIndex);

                this.addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[0], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[0], weirdness, 0.0F, highlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[1], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[1], weirdness, 0.0F, midlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[2], this.erosions[3]), weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[2], weirdness, 0.0F, midlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.midInlandContinentalness, this.erosions[3], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.farInlandContinentalness, this.erosions[3], weirdness, 0.0F, midlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[4], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[5], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0F, this.pickMarshBiome(temperatureIndex, humidityIndex, variant));
            }
        }
    }

    private void addMidSlice(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter weirdness, int variant) {
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];

            for (int humidityIndex = 0; humidityIndex < this.humidities.length; humidityIndex++) {
                Climate.Parameter humidity = this.humidities[humidityIndex];
                ResourceKey<Biome> lowlandsBiome = this.pickLowlandsBiome(temperatureIndex, humidityIndex, variant);
                ResourceKey<Biome> midlandsBiome = this.pickMidlandsBiome(temperatureIndex);

                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[0], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.midInlandContinentalness), this.erosions[1], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.farInlandContinentalness, this.erosions[1], weirdness, 0.0F, temperatureIndex == FRIGID ? lowlandsBiome : midlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[2], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.midInlandContinentalness, this.erosions[2], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.farInlandContinentalness, this.erosions[2], weirdness, 0.0F, midlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, this.erosions[3], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[3], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[4], this.erosions[5]), weirdness, 0.0F, lowlandsBiome);

                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0F, this.pickMarshBiome(temperatureIndex, humidityIndex, variant));
            }
        }
    }

    private void addLowSlice(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter weirdness, int variant) {
        for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {
            Climate.Parameter temperature = this.temperatures[temperatureIndex];

            for (int humidityIndex = 0; humidityIndex < this.humidities.length; humidityIndex++) {
                Climate.Parameter humidity = this.humidities[humidityIndex];

                ResourceKey<Biome> lowlandsBiome = this.pickLowlandsBiome(temperatureIndex, humidityIndex, variant);

                this.addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[0], this.erosions[1]), weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, this.nearInlandContinentalness, Climate.Parameter.span(this.erosions[2], this.erosions[3]), weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), Climate.Parameter.span(this.erosions[2], this.erosions[3]), weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[4], weirdness, 0.0F, lowlandsBiome);
                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[5], weirdness, 0.0F, lowlandsBiome);

                this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0F, this.pickMarshBiome(temperatureIndex, humidityIndex, variant));
            }
        }
    }

    private void addUndergroundBiomes(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        this.addUndergroundBiome(biomes, this.fullRange, Climate.Parameter.span(-1.0F, 0.7F), Climate.Parameter.span(0.8F, 1.0F), this.fullRange, this.fullWeirdness, 0.0F, Biomes.DRIPSTONE_CAVES);
        this.addUndergroundBiome(biomes, this.fullRange, Climate.Parameter.span(0.7F, 1.0F), this.fullRange, this.fullRange, this.fullWeirdness, 0.0F, Biomes.LUSH_CAVES);
        this.addBottomBiome(biomes, this.fullRange, this.fullRange, this.fullRange, Climate.Parameter.span(this.erosions[0], this.erosions[1]), this.fullWeirdness, 0.0F, Biomes.DEEP_DARK);

        for (int variant = 0; variant < BiomeWeirdnessFunction.MAX_VARIANTS; variant++) {
            this.addUndergroundBiome(biomes, this.fullRange, Climate.Parameter.span(-1.0F, 0.7F), Climate.Parameter.span(this.coastContinentalness, this.inlandContinentalness), Climate.Parameter.span(this.erosions[5], this.erosions[6]), this.variantSpan(0.85F, 1.1F, variant), 0.0F, Biomes.SULFUR_CAVES);
            this.addUndergroundBiome(biomes, Climate.Parameter.span(-1.0F, -0.8F), Climate.Parameter.span(-1.0F, 0.7F), Climate.Parameter.span(this.depthsContinentalness, this.shallowsContinentalness), this.fullRange, this.variantSpan(0.5F, 1.1F, variant), 0.0F, Biomes.ICE_CAVES);
        }
    }

    private Climate.Parameter variantSpan(float min, float max, int variant) {
        float offset = BiomeWeirdnessFunction.STRIDE * variant;
        return Climate.Parameter.span(min + offset, max + offset);
    }

    private ResourceKey<Biome> pickLowlandsBiome(int temperatureIndex, int humidityIndex, int variant) {
        ResourceKey<Biome> alternate = switch (variant) {
            case 1 -> this.lowlandsVariant1Biomes[temperatureIndex][humidityIndex];
            case 2 -> this.lowlandsVariant2Biomes[temperatureIndex][humidityIndex];
            default -> null;
        };
        return alternate == null ? this.lowlandsBiomes[temperatureIndex][humidityIndex] : alternate;
    }

    private ResourceKey<Biome> pickMarshBiome(int temperatureIndex, int humidityIndex, int variant) {
        ResourceKey<Biome> marsh = this.marshBiomes[temperatureIndex];
        return marsh == null ? this.pickLowlandsBiome(temperatureIndex, humidityIndex, variant) : marsh;
    }

    private ResourceKey<Biome> pickMidlandsBiome(int temperatureIndex) {
        return this.midlandsBiomes[temperatureIndex];
    }

    private ResourceKey<Biome> pickHighlandsBiome(int temperatureIndex) {
        return this.highlandsBiomes[temperatureIndex];
    }

    private void addSurfaceBiome(
        Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes,
        Climate.Parameter temperature,
        Climate.Parameter humidity,
        Climate.Parameter continentalness,
        Climate.Parameter erosion,
        Climate.Parameter weirdness,
        float offset,
        ResourceKey<Biome> second
    ) {
        biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0F), weirdness, offset), second));
        biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0F), weirdness, offset), second));
    }

    private void addUndergroundBiome(
        Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes,
        Climate.Parameter temperature,
        Climate.Parameter humidity,
        Climate.Parameter continentalness,
        Climate.Parameter erosion,
        Climate.Parameter weirdness,
        float offset,
        ResourceKey<Biome> biome
    ) {
        biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.span(0.2F, 0.9F), weirdness, offset), biome));
    }

    private void addBottomBiome(
        Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes,
        Climate.Parameter temperature,
        Climate.Parameter humidity,
        Climate.Parameter continentalness,
        Climate.Parameter erosion,
        Climate.Parameter weirdness,
        float offset,
        ResourceKey<Biome> biome
    ) {
        biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.1F), weirdness, offset), biome));
    }

}