package net.nicolas.calcium.core;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorResolverRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.animal.sniffer.SnifferModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.particle.SplashParticle;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.nicolas.calcium.block.ModBlocks;
import net.nicolas.calcium.block.entity.MonitorBlockEntity;
import net.nicolas.calcium.block.entity.ViewfinderBlockEntity;
import net.nicolas.calcium.core.client.BiomeColorScreen;
import net.nicolas.calcium.core.client.CalciumConfig;
import net.nicolas.calcium.core.client.color.BiomeItemTintSource;
import net.nicolas.calcium.core.client.color.ModBlockTintSources;
import net.nicolas.calcium.core.client.environment.UnderwaterDepth;
import net.nicolas.calcium.core.client.model.TopVariantModel;
import net.nicolas.calcium.core.client.monitor.MonitorStaticSoundHandler;
import net.nicolas.calcium.core.client.particle.EctoplasmRayParticle;
import net.nicolas.calcium.core.client.sniffer.SnifferChestModel;
import net.nicolas.calcium.core.client.sniffer.SnifferSaddleLayer;
import net.nicolas.calcium.core.client.viewfinder.ViewfinderBlockEntityRenderer;
import net.nicolas.calcium.core.client.viewfinder.ViewfinderController;
import net.nicolas.calcium.core.client.viewfinder.ViewfinderModel;
import net.nicolas.calcium.core.network.OpenSnifferInventoryPayload;
import net.nicolas.calcium.core.network.RotateExtraSlotsPayload;
import net.nicolas.calcium.core.particle.ModParticleTypes;
import net.nicolas.calcium.entity.ModEntities;
import net.nicolas.calcium.entity.client.giantclam.GiantClamModel;
import net.nicolas.calcium.entity.client.giantclam.GiantClamRenderer;
import net.nicolas.calcium.entity.client.seacow.SeaCowModel;
import net.nicolas.calcium.entity.client.seacow.SeaCowRenderer;
import net.nicolas.calcium.entity.client.sunfish.SunfishModel;
import net.nicolas.calcium.entity.client.sunfish.SunfishRenderer;
import net.nicolas.calcium.item.custom.WrenchItem;
import net.nicolas.calcium.screen.beacon.CustomBeaconScreen;
import net.nicolas.calcium.screen.enchanting.CustomEnchantingScreen;
import net.nicolas.calcium.screen.oven.OvenScreen;
import net.nicolas.calcium.screen.sniffer.SnifferInventoryScreen;
import net.nicolas.calcium.screen.sniffer.SnifferInventoryScreenHandler;

import java.util.List;

    // This class stores miscellaneous client-side functions.

public class CalciumClient implements ClientModInitializer {

    private static boolean wrenchClickConsumed;

    public static final KeyMapping ROTATE_EXTRA_SLOTS_KEY = new KeyMapping("key.calcium.rotate_extra_slots", InputConstants.Type.KEYBOARD, InputConstants.KEY_LCONTROL, KeyMapping.Category.INVENTORY, 1);
    public static final KeyMapping TOGGLE_RECIPE_BOOK_KEY = new KeyMapping("key.calcium.toggle_recipe_book", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, KeyMapping.Category.INVENTORY, 2);
    public static final KeyMapping SORT_INVENTORY_KEY = new KeyMapping("key.calcium.sort_inventory", InputConstants.Type.KEYBOARD, InputConstants.KEY_Z, KeyMapping.Category.INVENTORY, 3);

    public static final ModelLayerLocation WILLOW_BOAT_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("calcium", "boat/willow"), "main");
    public static final ModelLayerLocation WILLOW_CHEST_BOAT_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("calcium", "chest_boat/willow"), "main");
    public static final ModelLayerLocation CHORUS_BOAT_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("calcium", "boat/chorus"), "main");
    public static final ModelLayerLocation CHORUS_CHEST_BOAT_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath("calcium", "chest_boat/chorus"), "main");

    @Override public void onInitializeClient() {
        CalciumConfig.load();

        KeyMappingHelper.registerKeyMapping(TOGGLE_RECIPE_BOOK_KEY);
        KeyMappingHelper.registerKeyMapping(ROTATE_EXTRA_SLOTS_KEY);
        KeyMappingHelper.registerKeyMapping(SORT_INVENTORY_KEY);
        BiomeColorScreen.register();

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ViewfinderController.reset();
            MonitorStaticSoundHandler.reset();
            UnderwaterDepth.reset();
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!client.options.keyAttack.isDown()) {
                wrenchClickConsumed = false;
            }
            while (ROTATE_EXTRA_SLOTS_KEY.consumeClick()) {
                if (client.player != null) {
                    ClientPlayNetworking.send(new RotateExtraSlotsPayload());
                }
            }
        });

        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, Calcium.CUSTOM_BEACON_SCREEN_HANDLER, CustomBeaconScreen::new);
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, Calcium.CUSTOM_ENCHANTING_SCREEN_HANDLER, CustomEnchantingScreen::new);
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, Calcium.OVEN_MENU, OvenScreen::new);
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, Calcium.SNIFFER_INVENTORY_MENU, SnifferInventoryScreen::new);
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, Calcium.SNIFFER_INVENTORY_MENU_CHESTED, SnifferInventoryScreen::new);

        ClientPlayNetworking.registerGlobalReceiver(OpenSnifferInventoryPayload.TYPE, (payload, context) -> {
            if (context.player().containerMenu instanceof SnifferInventoryScreenHandler menu && menu.containerId == payload.containerId() && context.player().level().getEntity(payload.entityId()) instanceof Sniffer sniffer) {
                menu.setClientSniffer(sniffer);
            }
        });

        FluidRenderingRegistry.register(ModBlocks.ECTOPLASM_FLUID, new FluidModel.Unbaked(new Material(Identifier.fromNamespaceAndPath("calcium", "block/ectoplasm_still")), new Material(Identifier.fromNamespaceAndPath("calcium", "block/ectoplasm_flow")), null, null));

        ModelLayerRegistry.registerModelLayer(ViewfinderBlockEntityRenderer.LAYER, ViewfinderModel::createLayer);
        BlockEntityRenderers.register((WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, ModBlocks.VIEWFINDER_BLOCK_ENTITY, ViewfinderBlockEntityRenderer::new);

        ModelLayerRegistry.registerModelLayer(SnifferSaddleLayer.LAYER, SnifferModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(SnifferChestModel.LAYER, SnifferChestModel::createChestLayer);

        ModelLayerRegistry.registerModelLayer(GiantClamRenderer.LAYER, GiantClamModel::createBodyLayer);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.GIANT_CLAM, GiantClamRenderer::new);

        ModelLayerRegistry.registerModelLayer(SeaCowRenderer.LAYER, SeaCowModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(SeaCowRenderer.BABY_LAYER, SeaCowModel::createBabyBodyLayer);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SEA_COW, SeaCowRenderer::new);

        ModelLayerRegistry.registerModelLayer(SunfishRenderer.LAYER, SunfishModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(SunfishRenderer.BABY_LAYER, SunfishModel::createBabyBodyLayer);
        ModelLayerRegistry.registerModelLayer(SunfishRenderer.NEWBORN_LAYER, SunfishModel::createNewbornBodyLayer);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.SUNFISH, SunfishRenderer::new);

        ModelLayerRegistry.registerModelLayer(WILLOW_BOAT_LAYER, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(WILLOW_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.WILLOW_BOAT, context -> new BoatRenderer(context, WILLOW_BOAT_LAYER));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.WILLOW_CHEST_BOAT, context -> new BoatRenderer(context, WILLOW_CHEST_BOAT_LAYER));

        ModelLayerRegistry.registerModelLayer(CHORUS_BOAT_LAYER, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(CHORUS_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CHORUS_BOAT, context -> new BoatRenderer(context, CHORUS_BOAT_LAYER));
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CHORUS_CHEST_BOAT, context -> new BoatRenderer(context, CHORUS_CHEST_BOAT_LAYER));

        ParticleProviderRegistry.getInstance().register(ModParticleTypes.ECTOPLASM_RAYS, EctoplasmRayParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ModParticleTypes.ECTOPLASM_SPLASH, SplashParticle.Provider::new);

        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (!level.isClientSide() || hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty()) {
                return InteractionResult.PASS;
            }
            BlockEntity blockEntity = level.getBlockEntity(hitResult.getBlockPos());
            if (blockEntity instanceof ViewfinderBlockEntity viewfinder) {
                ViewfinderController.startLooking(viewfinder);
                return InteractionResult.SUCCESS;
            }
            if (blockEntity instanceof MonitorBlockEntity monitor && !player.isShiftKeyDown() && monitor.getBlockState().getValue(BlockStateProperties.POWERED)) {
                ViewfinderBlockEntity linkedViewfinder = monitor.getLinkedViewfinder();
                if (linkedViewfinder != null) {
                    ViewfinderController.startLooking(linkedViewfinder, monitor.getBlockPos());
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (!ViewfinderController.isActive()) {
                return;
            }
            if (client.options.keyInventory.consumeClick()) {
                ViewfinderController.stopLooking();
                return;
            }
            ViewfinderController.tick();
        });

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (!level.isClientSide() || !(player.getMainHandItem().getItem() instanceof WrenchItem)) {
                return InteractionResult.PASS;
            }
            if (wrenchClickConsumed || !WrenchItem.canSelect(level.getBlockState(pos))) {
                return InteractionResult.FAIL;
            }
            wrenchClickConsumed = true;
            return InteractionResult.SUCCESS;
        });

        ColorResolverRegistry.register(ModBlockTintSources.DIRT_RESOLVER);
        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Identifier.fromNamespaceAndPath("calcium", "biome"), BiomeItemTintSource.MAP_CODEC);
        CustomUnbakedBlockStateModel.register(Identifier.fromNamespaceAndPath("calcium", "top_variant"), TopVariantModel.Unbaked.CODEC);

        BlockColorRegistry.register(List.of(BlockTintSources.stem()), ModBlocks.WILD_PUMPKIN_STEM, ModBlocks.WILD_MELON_STEM);
        BlockColorRegistry.register(List.of(BlockTintSources.constant(-2046180)), ModBlocks.ATTACHED_WILD_PUMPKIN_STEM, ModBlocks.ATTACHED_WILD_MELON_STEM);

        BlockColorRegistry.register(
            List.of(BlockTintSources.grass()),
            ModBlocks.WILD_WHEAT,
            ModBlocks.WILD_CARROT,
            ModBlocks.WILD_POTATO,
            ModBlocks.WILD_BEETROOT,
            ModBlocks.BARLEY,
            ModBlocks.CLOVERS
        );

        BlockColorRegistry.register(
            List.of(ModBlockTintSources.grassUntintedParticle()),
            Blocks.CORNFLOWER,
            Blocks.POPPY,
            Blocks.DANDELION,
            Blocks.SWEET_BERRY_BUSH,
            Blocks.OXEYE_DAISY,
            Blocks.AZURE_BLUET,
            Blocks.ALLIUM,
            Blocks.BLUE_ORCHID,
            Blocks.LILY_OF_THE_VALLEY,
            Blocks.RED_TULIP,
            Blocks.ORANGE_TULIP,
            Blocks.PINK_TULIP,
            Blocks.WHITE_TULIP,
            Blocks.ROSE_BUSH,
            Blocks.LILAC,
            Blocks.PEONY,
            ModBlocks.PONTEDERIA,
            ModBlocks.HIBISCUS,
            ModBlocks.POKER,
            ModBlocks.LAVENDER
        );

        BlockTintSource dirtTint = ModBlockTintSources.dirt();

        BlockColorRegistry.register(
            List.of(dirtTint),
            Blocks.DIRT,
            Blocks.COARSE_DIRT,
            Blocks.DIRT_PATH,
            Blocks.FARMLAND,
            Blocks.ROOTED_DIRT
        );

        BlockColorRegistry.register(
            List.of(ModBlockTintSources.grassDirtParticle(), dirtTint),
            Blocks.GRASS_BLOCK
        );

        BlockColorRegistry.register(
            List.of(dirtTint, dirtTint),
            Blocks.PODZOL,
            Blocks.MYCELIUM
        );

        BlockColorRegistry.register(
            List.of(ModBlockTintSources.grassUntintedParticle(), dirtTint),
            BuiltInRegistries.BLOCK.stream()
                .filter(block -> block instanceof FlowerPotBlock)
                .toArray(Block[]::new)
        );

        BlockColorRegistry.register(
            List.of(BlockTintSources.foliage()),
            Blocks.SPRUCE_LEAVES,
            ModBlocks.WILLOW_LEAVES,
            Blocks.VINE,
            Blocks.LILY_PAD
        );

        BlockColorRegistry.register(
            List.of(BlockTintSources.constant(-1)),
            Blocks.SUGAR_CANE
        );
    }

}