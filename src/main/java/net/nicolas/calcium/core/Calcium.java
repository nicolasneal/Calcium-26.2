package net.nicolas.calcium.core;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.BlockTransformerHelper;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.nicolas.calcium.block.ModBlocks;
import net.nicolas.calcium.core.network.ModNetworking;
import net.nicolas.calcium.core.particle.ModParticleTypes;
import net.nicolas.calcium.core.recipe.ModRecipes;
import net.nicolas.calcium.entity.ModAttributes;
import net.nicolas.calcium.entity.ModEntities;
import net.nicolas.calcium.event.BoatChestConversion;
import net.nicolas.calcium.event.Cracking;
import net.nicolas.calcium.event.CropWaxing;
import net.nicolas.calcium.event.MinecartBlockConversion;
import net.nicolas.calcium.event.WheatHalves;
import net.nicolas.calcium.item.ModCompostables;
import net.nicolas.calcium.item.ModFoods;
import net.nicolas.calcium.item.ModFuels;
import net.nicolas.calcium.item.ModItems;
import net.nicolas.calcium.item.ModOrder;
import net.nicolas.calcium.item.ModStacks;
import net.nicolas.calcium.item.custom.EctoplasmBucketItem;
import net.nicolas.calcium.item.custom.WrenchItem;
import net.nicolas.calcium.mixin.accessors.BlockStateBaseAccessor;
import net.nicolas.calcium.mixin.accessors.CauldronDispatcherAccessor;
import net.nicolas.calcium.mixin.accessors.CauldronInteractionsAccessor;
import net.nicolas.calcium.mixin.accessors.FireBlockInvoker;
import net.nicolas.calcium.mixin.accessors.PoiTypesAccessor;
import net.nicolas.calcium.screen.beacon.CustomBeaconScreenHandler;
import net.nicolas.calcium.screen.enchanting.CustomEnchantingScreenHandler;
import net.nicolas.calcium.screen.oven.OvenScreenHandler;
import net.nicolas.calcium.screen.sniffer.SnifferInventoryScreenHandler;
import net.nicolas.calcium.sound.ModSoundGroups;
import net.nicolas.calcium.sound.ModSounds;
import net.nicolas.calcium.worldgen.ModDensityFunctions;
import net.nicolas.calcium.worldgen.ModFeatures;
import net.nicolas.calcium.worldgen.ModPlacements;
import net.nicolas.calcium.worldgen.ModTrees;

import java.util.List;
import java.util.Map;

    // This class, as I understand it, it the mod's main class that initializes all other classes. It's content can be
    // relocated to another class, as long as that class is initialized here. Many miscellaneous functions are kept
    // here instead of being stored elsewhere. I suspect that it is the server counterpart to CalciumClient.

public class Calcium implements ModInitializer {

    // Screen Registration

    public static final MenuType<CustomBeaconScreenHandler> CUSTOM_BEACON_SCREEN_HANDLER = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath("calcium", "beacon"), new MenuType<>(CustomBeaconScreenHandler::new, FeatureFlagSet.of(FeatureFlags.VANILLA)));
    public static final MenuType<CustomEnchantingScreenHandler> CUSTOM_ENCHANTING_SCREEN_HANDLER = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath("calcium", "enchanting_screen"), new MenuType<>(CustomEnchantingScreenHandler::new, FeatureFlagSet.of(FeatureFlags.VANILLA)));
    public static final MenuType<OvenScreenHandler> OVEN_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath("calcium", "oven"), new MenuType<>(OvenScreenHandler::new, FeatureFlagSet.of(FeatureFlags.VANILLA)));
    public static final MenuType<SnifferInventoryScreenHandler> SNIFFER_INVENTORY_MENU = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath("calcium", "sniffer_inventory"), new MenuType<>((containerId, inventory) -> new SnifferInventoryScreenHandler(containerId, inventory, false), FeatureFlagSet.of(FeatureFlags.VANILLA)));
    public static final MenuType<SnifferInventoryScreenHandler> SNIFFER_INVENTORY_MENU_CHESTED = Registry.register(BuiltInRegistries.MENU, Identifier.fromNamespaceAndPath("calcium", "sniffer_inventory_chested"), new MenuType<>((containerId, inventory) -> new SnifferInventoryScreenHandler(containerId, inventory, true), FeatureFlagSet.of(FeatureFlags.VANILLA)));

    @Override public void onInitialize() {

        // Class Initialization

        ModItems.initialize();
        ModFuels.initialize();
        ModStacks.initialize();
        ModFoods.initialize();
        ModBlocks.initialize();
        ModCompostables.initialize();
        ModRecipes.initialize();
        ModSoundGroups.initialize();
        ModSounds.initialize();
        ModAttributes.initialize();
        ModParticleTypes.initialize();
        ModEntities.initialize();
        ModNetworking.initialize();
        ModOrder.initialize();
        Cracking.registerEvents();
        CropWaxing.registerEvents();
        WrenchItem.registerEvents();
        BoatChestConversion.registerEvents();
        MinecartBlockConversion.registerEvents();
        WheatHalves.registerEvents();

        // World Generation Foliage Placer Types

        ModDensityFunctions.initialize();
        ModFeatures.initialize();
        ModPlacements.initialize();
        ModTrees.initialize();

        // Resource Pack Initialization

        FabricLoader.getInstance().getModContainer("calcium").ifPresent(container -> {
            registerPack(container, "addons", "§lNicolas's Add-Ons §r§7[2.2.5]", PackActivationType.ALWAYS_ENABLED);
            registerPack(container, "cubic", "§l3D Sun & Moon §r§7[1.0.0]", PackActivationType.DEFAULT_ENABLED);
            registerPack(container, "bushy", "§lBushy Leaves §r§7[1.0.0]", PackActivationType.DEFAULT_ENABLED);
            registerPack(container, "stone", "§lAlternative Stone §r§7[1.0.0]", PackActivationType.DEFAULT_ENABLED);
            registerPack(container, "overlays", "§lBlock Overlays §r§7[2.2.5]", PackActivationType.DEFAULT_ENABLED);
        });

        // Cauldron Behavior

        ((CauldronDispatcherAccessor) (Object) CauldronInteractions.EMPTY).calcium$put(ModItems.ECTOPLASM_BUCKET, (state, level, pos, player, hand, stack) -> EctoplasmBucketItem.evaporatesIn(level) ? InteractionResult.PASS : CauldronInteractionsAccessor.calcium$emptyBucket(level, pos, player, hand, stack, ModBlocks.ECTOPLASM_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), ModSoundGroups.ECTOPLASM_BUCKET_EMPTY));
        ((CauldronDispatcherAccessor) (Object) ModBlocks.ECTOPLASM_CAULDRON_BEHAVIOR).calcium$put(Items.BUCKET, (state, level, pos, player, hand, stack) -> CauldronInteractionsAccessor.calcium$fillBucket(state, level, pos, player, hand, stack, new ItemStack(ModItems.ECTOPLASM_BUCKET), (statex) -> true, ModSoundGroups.ECTOPLASM_BUCKET_FILL));

        // Villager POI Overwrites

        Holder<PoiType> butcherPoiType = PoiTypes.BUTCHER;
        Map<BlockState, Holder<PoiType>> poiTypeByState = PoiTypesAccessor.calcium$getTypeByState();
        Blocks.SMOKER.getStateDefinition().getPossibleStates().forEach(poiTypeByState::remove);
        ModBlocks.OVEN.getStateDefinition().getPossibleStates().forEach(state -> poiTypeByState.put(state, butcherPoiType));

        // Model Offsets

        BlockBehaviour.OffsetFunction xzOffset = (state, pos) -> {
            long seed = Mth.getSeed(pos.getX(), 0, pos.getZ());
            double x = Math.clamp(((float) (seed & 15L) / 15.0F - 0.5) * 0.5, -0.25, 0.25);
            double z = Math.clamp(((float) (seed >> 8 & 15L) / 15.0F - 0.5) * 0.5, -0.25, 0.25);
            return new Vec3(x, 0.0, z);
        };
        for (Block block : new Block[]{Blocks.FERN, Blocks.BUSH, Blocks.DEAD_BUSH, Blocks.RED_SHRUB, Blocks.FIREFLY_BUSH, Blocks.SWEET_BERRY_BUSH, Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM}) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                ((BlockStateBaseAccessor) state).calcium$setOffsetFunction(xzOffset);
            }
        }

        BlockBehaviour.OffsetFunction xyzOffset = (state, pos) -> {
            long seed = Mth.getSeed(pos.getX(), 0, pos.getZ());
            double y = ((float) (seed >> 4 & 15L) / 15.0F - 1.0) * 0.2;
            double x = Math.clamp(((float) (seed & 15L) / 15.0F - 0.5) * 0.5, -0.25, 0.25);
            double z = Math.clamp(((float) (seed >> 8 & 15L) / 15.0F - 0.5) * 0.5, -0.25, 0.25);
            return new Vec3(x, y, z);
        };
        for (Block block : new Block[]{Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.SUNFLOWER, Blocks.SEAGRASS, Blocks.TALL_SEAGRASS, Blocks.KELP, Blocks.KELP_PLANT, ModBlocks.REEDS}) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                ((BlockStateBaseAccessor) state).calcium$setOffsetFunction(xyzOffset);
            }
        }

        BlockBehaviour.OffsetFunction lavenderOffset = (state, pos) -> {
            Vec3 offset = xyzOffset.evaluate(state, pos);
            return new Vec3(offset.x, offset.y * 0.625, offset.z);
        };
        for (BlockState state : ModBlocks.LAVENDER.getStateDefinition().getPossibleStates()) {
            ((BlockStateBaseAccessor) state).calcium$setOffsetFunction(lavenderOffset);
        }

        // Packed Mud Set Map Color

        for (Block block : new Block[]{Blocks.MUD_BRICKS, Blocks.MUD_BRICK_STAIRS, Blocks.MUD_BRICK_SLAB, Blocks.MUD_BRICK_WALL}) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                ((BlockStateBaseAccessor) state).calcium$setMapColor(MapColor.DIRT);
            }
        }

        for (WeatheringCopperCollection.ByState<Block> lanterns : List.of(Blocks.COPPER_LANTERN.weathering(), Blocks.COPPER_LANTERN.waxed())) {
            setLightEmission(lanterns.exposed(), 12);
            setLightEmission(lanterns.weathered(), 8);
            setLightEmission(lanterns.oxidized(), 4);
        }

        BlockBehaviour.StateArgumentPredicate<AABB> stairViewBlocking = ((BlockStateBaseAccessor) Blocks.STONE_BRICK_STAIRS.defaultBlockState()).calcium$getViewBlocking();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("calcium") && (block instanceof StairBlock || block instanceof SlabBlock)) {
                for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                    ((BlockStateBaseAccessor) state).calcium$setViewBlocking(stairViewBlocking);
                }
            }
        }

        // Chorus Wood Registration

        BlockTransformerHelper.registerStripping(ModBlocks.CHORUS_BLOCK, BlockStateProvider.of(ModBlocks.STRIPPED_CHORUS_BLOCK));
        BlockTransformerHelper.registerStripping(ModBlocks.WILLOW_LOG, BlockStateProvider.of(ModBlocks.STRIPPED_WILLOW_LOG));
        BlockTransformerHelper.registerStripping(ModBlocks.WILLOW_WOOD, BlockStateProvider.of(ModBlocks.STRIPPED_WILLOW_WOOD));

        FireBlockInvoker fireBlock = (FireBlockInvoker) (Object) Blocks.FIRE;
        fireBlock.calcium$setFlammable(ModBlocks.CHORUS_BLOCK, 5, 5);
        fireBlock.calcium$setFlammable(ModBlocks.STRIPPED_CHORUS_BLOCK, 5, 5);
        fireBlock.calcium$setFlammable(ModBlocks.CHORUS_PLANKS, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.CHORUS_STAIRS, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.CHORUS_SLAB, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.CHORUS_FENCE, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.CHORUS_FENCE_GATE, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.CHORUS_SHELF, 30, 20);
        fireBlock.calcium$setFlammable(ModBlocks.WILLOW_LOG, 5, 5);
        fireBlock.calcium$setFlammable(ModBlocks.WILLOW_WOOD, 5, 5);
        fireBlock.calcium$setFlammable(ModBlocks.STRIPPED_WILLOW_LOG, 5, 5);
        fireBlock.calcium$setFlammable(ModBlocks.STRIPPED_WILLOW_WOOD, 5, 5);
        fireBlock.calcium$setFlammable(ModBlocks.WILLOW_PLANKS, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.WILLOW_STAIRS, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.WILLOW_SLAB, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.WILLOW_FENCE, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.WILLOW_FENCE_GATE, 5, 20);
        fireBlock.calcium$setFlammable(ModBlocks.WILLOW_LEAVES, 30, 60);
        fireBlock.calcium$setFlammable(ModBlocks.JACARANDA_LEAVES, 30, 60);
        fireBlock.calcium$setFlammable(ModBlocks.LAVENDER, 60, 100);
        fireBlock.calcium$setFlammable(ModBlocks.REEDS, 60, 100);
        fireBlock.calcium$setFlammable(ModBlocks.WILLOW_SHELF, 30, 20);
        fireBlock.calcium$setFlammable(ModBlocks.AZUREBERRY_VINES, 15, 60);
        for (Block block : new Block[]{ModBlocks.BARLEY, ModBlocks.SEA_OATS, ModBlocks.PAMPAS, ModBlocks.BUSY_LIZZIE, ModBlocks.ICY_IRIS, ModBlocks.TALL_ICY_IRIS, ModBlocks.PONTEDERIA, ModBlocks.HIBISCUS, ModBlocks.POKER, ModBlocks.GUZMANIA, ModBlocks.MANEDROP, ModBlocks.CLOVERS, ModBlocks.WILD_WHEAT, ModBlocks.WILD_CARROT, ModBlocks.WILD_POTATO, ModBlocks.WILD_BEETROOT}) {
            fireBlock.calcium$setFlammable(block, 60, 100);
        }

        ((FabricBlockEntityType) BlockEntityTypes.SHELF).addValidBlock(ModBlocks.CHORUS_SHELF);
        ((FabricBlockEntityType) BlockEntityTypes.SHELF).addValidBlock(ModBlocks.WILLOW_SHELF);

        FabricBlockEntityType signType = (FabricBlockEntityType) BlockEntityTypes.SIGN;
        signType.addValidBlock(ModBlocks.CHORUS_SIGN);
        signType.addValidBlock(ModBlocks.CHORUS_WALL_SIGN);
        signType.addValidBlock(ModBlocks.WILLOW_SIGN);
        signType.addValidBlock(ModBlocks.WILLOW_WALL_SIGN);

        FabricBlockEntityType hangingSignType = (FabricBlockEntityType) BlockEntityTypes.HANGING_SIGN;
        hangingSignType.addValidBlock(ModBlocks.CHORUS_HANGING_SIGN);
        hangingSignType.addValidBlock(ModBlocks.CHORUS_WALL_HANGING_SIGN);
        hangingSignType.addValidBlock(ModBlocks.WILLOW_HANGING_SIGN);
        hangingSignType.addValidBlock(ModBlocks.WILLOW_WALL_HANGING_SIGN);
    }

    private static void setLightEmission(Block block, int lightEmission) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            ((BlockStateBaseAccessor) state).calcium$setLightEmission(lightEmission);
        }
    }

    private static void registerPack(ModContainer container, String name, String title, PackActivationType type) {
        ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath("calcium", name), container, Component.nullToEmpty(title), type);
    }

}