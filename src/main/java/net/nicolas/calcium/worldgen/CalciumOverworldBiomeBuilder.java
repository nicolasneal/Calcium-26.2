package net.nicolas.calcium.worldgen;

import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.nicolas.calcium.worldgen.density.BiomeWeirdnessFunction;
import net.nicolas.calcium.worldgen.density.ShoreDistanceFunction;

import java.util.List;
import java.util.function.Consumer;

public final class CalciumOverworldBiomeBuilder {

   public static final ThreadLocal<Boolean> VANILLA_BOOTSTRAP = ThreadLocal.withInitial(() -> false);

   private final Climate.Parameter FULL_RANGE = Climate.Parameter.span(-1.0F, 1.0F);
   private final Climate.Parameter FULL_WEIRDNESS = Climate.Parameter.span(-1.0F, BiomeWeirdnessFunction.ISLAND_OFFSET + 1.0F);

   private static final int FRIGID = 0;
   private static final int BITTER = 1;
   private static final int COLD = 2;
   private static final int COOL = 3;
   private static final int CLEMENT = 4;
   private static final int WARM = 5;
   private static final int HOT = 6;
   private static final int ARID = 7;
   private static final int TORRID = 8;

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
      Climate.Parameter.span(-1.0F, -0.28F),
      Climate.Parameter.span(-0.28F, 0.03F),
      Climate.Parameter.span(0.03F, 0.25F),
      Climate.Parameter.span(0.25F, 1.0F)
   };
   private final Climate.Parameter[] islandHumidities = new Climate.Parameter[]{
      Climate.Parameter.span(-1.0F, 0.0F),
      Climate.Parameter.span(0.0F, 1.0F)
   };
   private final Climate.Parameter[] erosions = new Climate.Parameter[]{
      Climate.Parameter.span(-1.0F, -0.78F),
      Climate.Parameter.span(-0.78F, -0.375F),
      Climate.Parameter.span(-0.375F, -0.2225F),
      Climate.Parameter.span(-0.2225F, 0.05F),
      Climate.Parameter.span(0.05F, 0.45F),
      Climate.Parameter.span(0.45F, 0.55F),
      Climate.Parameter.span(0.55F, 1.0F)
   };

   private final Climate.Parameter depthsContinentalness = Climate.Parameter.span(-1.2F, ShoreDistanceFunction.DEPTHS_EDGE);
   private final Climate.Parameter shelfContinentalness = Climate.Parameter.span(ShoreDistanceFunction.DEPTHS_EDGE, ShoreDistanceFunction.SHELF_EDGE);
   private final Climate.Parameter shallowsContinentalness = Climate.Parameter.span(ShoreDistanceFunction.SHELF_EDGE, ShoreDistanceFunction.SHORE_EDGE);
   private final Climate.Parameter coastContinentalness = Climate.Parameter.span(ShoreDistanceFunction.SHORE_EDGE, ShoreDistanceFunction.COAST_EDGE);
   private final Climate.Parameter inlandContinentalness = Climate.Parameter.span(-0.11F, 0.55F);
   private final Climate.Parameter nearInlandContinentalness = Climate.Parameter.span(ShoreDistanceFunction.COAST_EDGE, 0.03F);
   private final Climate.Parameter midInlandContinentalness = Climate.Parameter.span(0.03F, 0.3F);
   private final Climate.Parameter farInlandContinentalness = Climate.Parameter.span(0.3F, 1.0F);

   private final ResourceKey<Biome>[][] LOWLANDS_BIOMES = new ResourceKey[][]{
      {ModBiomes.TUNDRA, ModBiomes.TUNDRA, ModBiomes.TUNDRA, ModBiomes.TUNDRA},
      {ModBiomes.GLACIER, ModBiomes.SNOWFIELD, ModBiomes.BOREAL_FOREST, ModBiomes.PLACEHOLDER},
      {ModBiomes.STEPPE, ModBiomes.MOORLAND, ModBiomes.TAIGA, ModBiomes.REDWOODS},
      {ModBiomes.KARST, ModBiomes.GRASSLAND, ModBiomes.POPLAR_FOREST, ModBiomes.PINE_FOREST},
      {ModBiomes.MEADOW, ModBiomes.PLAINS, ModBiomes.OAK_FOREST, ModBiomes.ROOFED_FOREST},
      {ModBiomes.HEATH, ModBiomes.PRAIRIE, ModBiomes.WOODLAND, ModBiomes.RAINFOREST},
      {ModBiomes.BRUSHLAND, ModBiomes.SAVANNA, ModBiomes.THICKET, ModBiomes.JUNGLE},
      {ModBiomes.BADLANDS, ModBiomes.DESERT, ModBiomes.VELD, ModBiomes.DRY_FOREST},
      {ModBiomes.DUNES, ModBiomes.DUNES, ModBiomes.DUNES, ModBiomes.DUNES}
   };
   private final ResourceKey<Biome>[][] LOWLANDS_BIOMES_VARIANT_1 = new ResourceKey[][]{
      {null, null, null, null},
      {null, null, null, null},
      {null, null, ModBiomes.WINDSWEPT_FOREST, null},
      {null, null, null, null},
      {null, ModBiomes.SUNFLOWER_FIELDS, ModBiomes.BIRCH_FOREST, null},
      {null, null, null, null},
      {null, null, null, null},
      {null, null, null, null},
      {null, null, null, null}
   };
   private final ResourceKey<Biome>[][] LOWLANDS_BIOMES_VARIANT_2 = new ResourceKey[][]{
      {ModBiomes.ICE_SPIKES, ModBiomes.ICE_SPIKES, ModBiomes.ICE_SPIKES, ModBiomes.ICE_SPIKES},
      {null, null, null, null},
      {null, null, ModBiomes.WINDSWEPT_FOREST, null},
      {null, null, null, null},
      {null, ModBiomes.LAVENDER_FIELDS, ModBiomes.BIRCH_FOREST, ModBiomes.PALE_GARDEN},
      {null, null, null, null},
      {null, null, null, ModBiomes.BAMBOO_JUNGLE},
      {null, ModBiomes.OASIS, null, null},
      {ModBiomes.HAMADA, ModBiomes.HAMADA, ModBiomes.HAMADA, ModBiomes.HAMADA}
   };
   private final ResourceKey<Biome>[] MIDLANDS_BIOMES = new ResourceKey[]{
      ModBiomes.TUNDRA,
      ModBiomes.PLACEHOLDER,
      ModBiomes.HILLS,
      ModBiomes.PLACEHOLDER,
      ModBiomes.CHERRY_GROVE,
      ModBiomes.PLACEHOLDER,
      ModBiomes.MESA,
      ModBiomes.PLACEHOLDER,
      ModBiomes.DUNES
   };
   private final ResourceKey<Biome>[] HIGHLANDS_BIOMES = new ResourceKey[]{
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

   private final ResourceKey<Biome>[] COAST_BIOMES = new ResourceKey[]{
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

   private final ResourceKey<Biome>[] MARSH_BIOMES = new ResourceKey[]{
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

   private final ResourceKey<Biome>[][] ISLAND_COAST_BIOMES = new ResourceKey[][]{
      {ModBiomes.FRIGID_SHORE, ModBiomes.FRIGID_SHORE},
      {ModBiomes.BITTER_SHORE, ModBiomes.BITTER_SHORE},
      {ModBiomes.COLD_SHORE, ModBiomes.COLD_SHORE},
      {ModBiomes.BEACH, ModBiomes.SHORE},
      {ModBiomes.BEACH, ModBiomes.SHORE},
      {ModBiomes.BEACH, ModBiomes.SHORE},
      {ModBiomes.BEACH, ModBiomes.SHORE},
      {ModBiomes.BEACH, ModBiomes.SHORE},
      {ModBiomes.BEACH, ModBiomes.BEACH}
   };

   private final ResourceKey<Biome>[][] ISLAND_BIOMES = new ResourceKey[][]{
      {ModBiomes.TUNDRA, ModBiomes.TUNDRA},
      {ModBiomes.SNOWFIELD, ModBiomes.BITTER_MUSHROOM_ISLES},
      {ModBiomes.MOORLAND, ModBiomes.COLD_MUSHROOM_ISLES},
      {ModBiomes.GRASSLAND, ModBiomes.MUSHROOM_ISLES},
      {ModBiomes.PLAINS, ModBiomes.MUSHROOM_ISLES},
      {ModBiomes.PRAIRIE, ModBiomes.MUSHROOM_ISLES},
      {ModBiomes.SAVANNA, ModBiomes.MUSHROOM_ISLES},
      {ModBiomes.DESERT, ModBiomes.MUSHROOM_ISLES},
      {ModBiomes.DUNES, ModBiomes.DUNES}
   };

   private final ResourceKey<Biome>[][] SHALLOWS_BIOMES = new ResourceKey[][]{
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
   private final ResourceKey<Biome>[][] SHELF_BIOMES = new ResourceKey[][]{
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
   private final ResourceKey<Biome>[][] DEPTHS_BIOMES = new ResourceKey[][]{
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

   public List<Climate.ParameterPoint> spawnTarget() {

      Climate.Parameter surfaceDepth = Climate.Parameter.point(0.0F);
      float riverClearance = 0.16F;

      return List.of(
         new Climate.ParameterPoint(this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.inlandContinentalness, this.FULL_RANGE), this.FULL_RANGE, surfaceDepth, Climate.Parameter.span(riverClearance, 1.0F), 0L)
      );

   }

   public void addBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
      this.addOffCoastBiomes(biomes);
      this.addCoastBiomes(biomes);
      this.addInlandBiomes(biomes);
      this.addIslandBiomes(biomes);
      this.addUndergroundBiomes(biomes);
   }

   private void addOffCoastBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {

      for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {

         Climate.Parameter temperature = this.temperatures[temperatureIndex];

         for (int variant = 0; variant < BiomeWeirdnessFunction.MAX_VARIANTS; variant++) {

            this.addOceanBiome(biomes, temperature, this.depthsContinentalness, variant, this.DEPTHS_BIOMES[temperatureIndex][variant]);
            this.addOceanBiome(biomes, temperature, this.shelfContinentalness, variant, this.SHELF_BIOMES[temperatureIndex][variant]);
            this.addOceanBiome(biomes, temperature, this.shallowsContinentalness, variant, this.SHALLOWS_BIOMES[temperatureIndex][variant]);

         }

      }

   }

   private void addOceanBiome(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter temperature, final Climate.Parameter continentalness, final int variant, final ResourceKey<Biome> biome) {

      if (biome != null) {
         this.addSurfaceBiome(biomes, temperature, this.FULL_RANGE, continentalness, this.FULL_RANGE, this.variantSpan(0.0F, 1.0F, variant), 0.0F, biome);
      }

   }

   private void addInlandBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {

      for (int variant = 0; variant < BiomeWeirdnessFunction.MAX_VARIANTS; variant++) {

         this.addLowSlice(biomes, this.variantSpan(0.0F, 0.2667F, variant), variant);
         this.addMidSlice(biomes, this.variantSpan(0.2667F, 0.4F, variant), variant);
         this.addHighSlice(biomes, this.variantSpan(0.4F, 0.5667F, variant), variant);
         this.addPeaks(biomes, this.variantSpan(0.5667F, 0.7667F, variant), variant);
         this.addHighSlice(biomes, this.variantSpan(0.7667F, 0.9333F, variant), variant);
         this.addMidSlice(biomes, this.variantSpan(0.9333F, 1.0F, variant), variant);

      }

   }

   private void addIslandBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {

      Climate.Parameter weirdness = Climate.Parameter.span(BiomeWeirdnessFunction.ISLAND_OFFSET, BiomeWeirdnessFunction.ISLAND_OFFSET + 1.0F);
      Climate.Parameter inland = Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness);

      for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {

         Climate.Parameter temperature = this.temperatures[temperatureIndex];

         for (int humidityIndex = 0; humidityIndex < this.islandHumidities.length; humidityIndex++) {
            this.addSurfaceBiome(biomes, temperature, this.islandHumidities[humidityIndex], Climate.Parameter.span(ShoreDistanceFunction.SHORE_EDGE - 0.02F, ShoreDistanceFunction.COAST_EDGE), this.FULL_RANGE, weirdness, 0.0F, this.ISLAND_COAST_BIOMES[temperatureIndex][humidityIndex]);
            this.addSurfaceBiome(biomes, temperature, this.islandHumidities[humidityIndex], inland, this.FULL_RANGE, weirdness, 0.0F, this.ISLAND_BIOMES[temperatureIndex][humidityIndex]);
         }

      }

   }

   private void addCoastBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {

      for (int temperatureIndex = 0; temperatureIndex < this.temperatures.length; temperatureIndex++) {

         Climate.Parameter temperature = this.temperatures[temperatureIndex];
         ResourceKey<Biome> coast = this.COAST_BIOMES[temperatureIndex];
         ResourceKey<Biome> marsh = this.MARSH_BIOMES[temperatureIndex];

         for (int variant = 0; variant < BiomeWeirdnessFunction.MAX_VARIANTS; variant++) {

            if (marsh == null) {
               this.addCoastBiome(biomes, temperature, this.FULL_RANGE, this.variantSpan(0.0F, 1.0F, variant), coast);
            } else {
               this.addCoastBiome(biomes, temperature, Climate.Parameter.span(this.erosions[0], this.erosions[5]), this.variantSpan(0.0F, 1.0F, variant), coast);
               this.addCoastBiome(biomes, temperature, this.erosions[6], this.variantSpan(0.0F, 1.0F, variant), marsh);
            }

         }

      }

   }

   private void addCoastBiome(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter temperature, final Climate.Parameter erosion, final Climate.Parameter weirdness, final ResourceKey<Biome> biome) {
      this.addSurfaceBiome(biomes, temperature, this.FULL_RANGE, this.coastContinentalness, erosion, weirdness, 0.0F, biome);
   }

   private void addPeaks(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter weirdness, final int variant) {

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
            this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[4], weirdness, 0.0F, lowlandsBiome);
            this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[5], weirdness, 0.0F, lowlandsBiome);
            this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.nearInlandContinentalness, this.farInlandContinentalness), this.erosions[6], weirdness, 0.0F, this.pickMarshBiome(temperatureIndex, humidityIndex, variant));

         }

      }

   }

   private void addHighSlice(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter weirdness, final int variant) {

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
            this.addSurfaceBiome(biomes, temperature, humidity, Climate.Parameter.span(this.midInlandContinentalness, this.farInlandContinentalness), this.erosions[1], weirdness, 0.0F, lowlandsBiome);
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

   private void addMidSlice(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter weirdness, final int variant) {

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

   private void addLowSlice(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, final Climate.Parameter weirdness, final int variant) {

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

   private void addUndergroundBiomes(final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {

      this.addUndergroundBiome(biomes, this.FULL_RANGE, Climate.Parameter.span(-1.0F, 0.7F), Climate.Parameter.span(0.8F, 1.0F), this.FULL_RANGE, this.FULL_WEIRDNESS, 0.0F, Biomes.DRIPSTONE_CAVES);
      this.addUndergroundBiome(biomes, this.FULL_RANGE, Climate.Parameter.span(0.7F, 1.0F), this.FULL_RANGE, this.FULL_RANGE, this.FULL_WEIRDNESS, 0.0F, Biomes.LUSH_CAVES);
      this.addBottomBiome(biomes, this.FULL_RANGE, this.FULL_RANGE, this.FULL_RANGE, Climate.Parameter.span(this.erosions[0], this.erosions[1]), this.FULL_WEIRDNESS, 0.0F, Biomes.DEEP_DARK);

      for (int variant = 0; variant < BiomeWeirdnessFunction.MAX_VARIANTS; variant++) {
         this.addUndergroundBiome(biomes, this.FULL_RANGE, Climate.Parameter.span(-1.0F, 0.7F), Climate.Parameter.span(this.coastContinentalness, this.inlandContinentalness), Climate.Parameter.span(this.erosions[5], this.erosions[6]), this.variantSpan(0.85F, 1.1F, variant), 0.0F, Biomes.SULFUR_CAVES);
         this.addUndergroundBiome(biomes, Climate.Parameter.span(-1.0F, -0.8F), Climate.Parameter.span(-1.0F, 0.7F), Climate.Parameter.span(this.depthsContinentalness, this.shallowsContinentalness), this.FULL_RANGE, this.variantSpan(0.5F, 1.1F, variant), 0.0F, Biomes.ICE_CAVES);
      }

   }

   private Climate.Parameter variantSpan(final float min, final float max, final int variant) {
      float offset = BiomeWeirdnessFunction.STRIDE * variant;
      return Climate.Parameter.span(min + offset, max + offset);
   }

   private ResourceKey<Biome> pickLowlandsBiome(final int temperatureIndex, final int humidityIndex, final int variant) {
      ResourceKey<Biome> alternate = switch (variant) {
         case 1 -> this.LOWLANDS_BIOMES_VARIANT_1[temperatureIndex][humidityIndex];
         case 2 -> this.LOWLANDS_BIOMES_VARIANT_2[temperatureIndex][humidityIndex];
         default -> null;
      };
      return alternate == null ? this.LOWLANDS_BIOMES[temperatureIndex][humidityIndex] : alternate;
   }

   private ResourceKey<Biome> pickMarshBiome(final int temperatureIndex, final int humidityIndex, final int variant) {
      ResourceKey<Biome> marsh = this.MARSH_BIOMES[temperatureIndex];
      return marsh == null ? this.pickLowlandsBiome(temperatureIndex, humidityIndex, variant) : marsh;
   }

   private ResourceKey<Biome> pickMidlandsBiome(final int temperatureIndex) {
      return this.MIDLANDS_BIOMES[temperatureIndex];
   }

   private ResourceKey<Biome> pickHighlandsBiome(final int temperatureIndex) {
      return this.HIGHLANDS_BIOMES[temperatureIndex];
   }

   private void addSurfaceBiome(
      final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes,
      final Climate.Parameter temperature,
      final Climate.Parameter humidity,
      final Climate.Parameter continentalness,
      final Climate.Parameter erosion,
      final Climate.Parameter weirdness,
      final float offset,
      final ResourceKey<Biome> second
   ) {
      biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0F), weirdness, offset), second));
      biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0F), weirdness, offset), second));
   }

   private void addUndergroundBiome(
      final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes,
      final Climate.Parameter temperature,
      final Climate.Parameter humidity,
      final Climate.Parameter continentalness,
      final Climate.Parameter erosion,
      final Climate.Parameter weirdness,
      final float offset,
      final ResourceKey<Biome> biome
   ) {
      biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.span(0.2F, 0.9F), weirdness, offset), biome));
   }

   private void addBottomBiome(
      final Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes,
      final Climate.Parameter temperature,
      final Climate.Parameter humidity,
      final Climate.Parameter continentalness,
      final Climate.Parameter erosion,
      final Climate.Parameter weirdness,
      final float offset,
      final ResourceKey<Biome> biome
   ) {
      biomes.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.1F), weirdness, offset), biome));
   }

   public static String getDebugStringForPeaksAndValleys(final double peaksAndValleys) {
      if (peaksAndValleys < NoiseRouterData.peaksAndValleys(0.05F)) {
         return "Valley";
      }
      else if (peaksAndValleys < NoiseRouterData.peaksAndValleys(0.2667F)) {
         return "Low";
      }
      else if (peaksAndValleys < NoiseRouterData.peaksAndValleys(0.4F)) {
         return "Mid";
      }
      else {
         return peaksAndValleys < NoiseRouterData.peaksAndValleys(0.5667F) ? "High" : "Peak";
      }
   }

   public String getDebugStringForContinentalness(final double continentalness) {

      double continentalnessQuantized = Climate.quantizeCoord((float)continentalness);

      if (continentalnessQuantized < this.depthsContinentalness.max()) {
         return "Depths";
      }
      else if (continentalnessQuantized < this.shelfContinentalness.max()) {
         return "Shelf";
      }
      else if (continentalnessQuantized < this.shallowsContinentalness.max()) {
         return "Shallows";
      }
      else if (continentalnessQuantized < this.coastContinentalness.max()) {
         return "Coast";
      }
      else if (continentalnessQuantized < this.nearInlandContinentalness.max()) {
         return "Near Inland";
      }
      else {
         return continentalnessQuantized < this.midInlandContinentalness.max() ? "Mid Inland" : "Far Inland";
      }

   }

   public String getDebugStringForErosion(final double erosion) {
      return getDebugStringForNoiseValue(erosion, this.erosions);
   }

   public String getDebugStringForTemperature(final double temperature) {
      return getDebugStringForNoiseValue(temperature, this.temperatures);
   }

   public String getDebugStringForHumidity(final double humidity) {
      return getDebugStringForNoiseValue(humidity, this.humidities);
   }

   private static String getDebugStringForNoiseValue(final double noiseValue, final Climate.Parameter[] array) {
      double noiseValueQuantized = Climate.quantizeCoord((float)noiseValue);
      for (int i = 0; i < array.length; i++) {
         if (noiseValueQuantized < array[i].max()) {
            return i + "";
         }
      }
      return "?";
   }

   @VisibleForDebug public Climate.Parameter[] getTemperatureThresholds() {
      return this.temperatures;
   }

   @VisibleForDebug public Climate.Parameter[] getHumidityThresholds() {
      return this.humidities;
   }

   @VisibleForDebug public Climate.Parameter[] getErosionThresholds() {
      return this.erosions;
   }

   @VisibleForDebug public Climate.Parameter[] getContinentalnessThresholds() {
      return new Climate.Parameter[] {
         this.depthsContinentalness,
         this.shelfContinentalness,
         this.shallowsContinentalness,
         this.coastContinentalness,
         this.nearInlandContinentalness,
         this.midInlandContinentalness,
         this.farInlandContinentalness
      };
   }

   @VisibleForDebug public Climate.Parameter[] getPeaksAndValleysThresholds() {
      return new Climate.Parameter[]{
         Climate.Parameter.span(-2.0F, NoiseRouterData.peaksAndValleys(0.05F)),
         Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.05F), NoiseRouterData.peaksAndValleys(0.2667F)),
         Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.2667F), NoiseRouterData.peaksAndValleys(0.4F)),
         Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.4F), NoiseRouterData.peaksAndValleys(0.5667F)),
         Climate.Parameter.span(NoiseRouterData.peaksAndValleys(0.5667F), 2.0F)
      };
   }

   @VisibleForDebug public Climate.Parameter[] getWeirdnessThresholds() {
      return new Climate.Parameter[]{Climate.Parameter.span(-2.0F, 0.0F), Climate.Parameter.span(0.0F, 2.0F)};
   }

}