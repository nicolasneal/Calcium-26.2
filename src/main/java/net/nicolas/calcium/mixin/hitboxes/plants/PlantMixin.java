package net.nicolas.calcium.mixin.hitboxes.plants;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.nicolas.calcium.block.custom.DirtPlantBlock;
import net.nicolas.calcium.block.custom.GenericPlantBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(value = {FlowerBlock.class, MangrovePropaguleBlock.class,CactusFlowerBlock.class, MushroomBlock.class, SaplingBlock.class, TallGrassBlock.class, BushBlock.class, DryVegetationBlock.class, SporeBlossomBlock.class, HangingRootsBlock.class, LilyPadBlock.class, BambooSaplingBlock.class, SugarCaneBlock.class, DoublePlantBlock.class, GenericPlantBlock.class, DirtPlantBlock.class, ShortDryGrassBlock.class, TallDryGrassBlock.class, SeagrassBlock.class, TallSeagrassBlock.class, SmallDripleafBlock.class}, priority = 1500)
public abstract class PlantMixin {

    @Unique private static final Map<BlockState, Optional<VoxelShape>> SHAPES = new ConcurrentHashMap<>();

    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
    private void calcium$plantShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        Optional<VoxelShape> shape = SHAPES.computeIfAbsent(state, PlantMixin::calcium$findShape);
        if (shape.isPresent()) {
            cir.setReturnValue(shape.get().move(state.getOffset(pos)));
        }
    }

    @Unique private static Optional<VoxelShape> calcium$findShape(BlockState state) {
        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        if (state.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).orElse(null) == DoubleBlockHalf.UPPER) {
            id += "#upper";
        }

        VoxelShape shape = null;
        if (id.equals("minecraft:oak_sapling")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:spruce_sapling")) {shape = Block.column(10.0, 0.0, 16.0);}
        else if (id.equals("minecraft:birch_sapling")) {shape = Block.column(10.0, 0.0, 16.0);}
        else if (id.equals("minecraft:jungle_sapling")) {shape = Block.column(10.0, 0.0, 16.0);}
        else if (id.equals("minecraft:acacia_sapling")) {shape = Block.column(12.0, 0.0, 16.0);}
        else if (id.equals("minecraft:dark_oak_sapling")) {shape = Block.column(12.0, 0.0, 15.0);}
        else if (id.equals("minecraft:cherry_sapling")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:pale_oak_sapling")) {shape = Block.column(12.0, 0.0, 17.0);}
        else if (id.equals("minecraft:poplar_sapling")) {shape = Block.column(12.0, 0.0, 16.0);}
        else if (id.equals("calcium:willow_sapling")) {shape = Block.column(12.0, 0.0, 15.0);}
        else if (id.equals("minecraft:mangrove_propagule") && !state.getValue(MangrovePropaguleBlock.HANGING)) {shape = Block.column(8.0, 0.0, 15.0);}
        else if (id.equals("minecraft:bamboo_sapling")) {shape = Block.column(8.0, 0.0, 14.0);}

        else if (id.equals("minecraft:short_grass")) {shape = Block.column(14.0, 0.0, 14.0);}
        else if (id.equals("minecraft:fern")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:bush")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:dead_bush")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:red_shrub")) {shape = Block.column(14.0, 0.0, 15.0);}
        else if (id.equals("calcium:short_icy_iris")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("calcium:busy_lizzie")) {shape = Block.column(16.0, 0.0, 14.0);}
        else if (id.equals("minecraft:short_dry_grass")) {shape = Block.column(10.0, 0.0, 10.0);}
        else if (id.equals("minecraft:tall_dry_grass")) {shape = Block.column(14.0, 0.0, 16.0);}

        else if (id.equals("minecraft:tall_grass")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:tall_grass#upper")) {shape = Block.column(14.0, 0.0, 13.0);}
        else if (id.equals("minecraft:large_fern")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:large_fern#upper")) {shape = Block.column(14.0, 0.0, 13.0);}
        else if (id.equals("calcium:barley")) {shape = Block.column(16.0, 0.0, 16.0);}
        else if (id.equals("calcium:barley#upper")) {shape = Block.column(16.0, 0.0, 15.0);}
        else if (id.equals("calcium:sea_oats")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("calcium:sea_oats#upper")) {shape = Block.column(14.0, 0.0, 17.0);}
        else if (id.equals("calcium:pampas")) {shape = Block.column(16.0, 0.0, 16.0);}
        else if (id.equals("calcium:pampas#upper")) {shape = Block.column(16.0, 0.0, 17.0);}
        else if (id.equals("calcium:tall_icy_iris")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("calcium:tall_icy_iris#upper")) {shape = Block.column(14.0, 0.0, 13.0);}

        else if (id.equals("calcium:wild_wheat")) {shape = Block.column(16.0, 0.0, 17.0);}
        else if (id.equals("calcium:wild_carrot")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("calcium:wild_potato")) {shape = Block.column(12.0, 0.0, 17.0);}
        else if (id.equals("calcium:wild_beetroot")) {shape = Block.column(14.0, 0.0, 15.0);}

        else if (id.equals("minecraft:seagrass")) {shape = Block.column(14.0, 0.0, 13.0);}
        else if (id.equals("minecraft:tall_seagrass")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:tall_seagrass#upper")) {shape = Block.column(14.0, 0.0, 16.0);}

        else if (id.equals("minecraft:dandelion")) {shape = Block.column(14.0, 0.0, 13.0);}
        else if (id.equals("minecraft:golden_dandelion")) {shape = Block.column(14.0, 0.0, 13.0);}
        else if (id.equals("minecraft:poppy")) {shape = Block.column(12.0, 0.0, 14.0);}
        else if (id.equals("minecraft:cornflower")) {shape = Block.column(12.0, 0.0, 13.0);}
        else if (id.equals("minecraft:oxeye_daisy")) {shape = Block.column(8.0, 0.0, 15.0);}
        else if (id.equals("minecraft:azure_bluet")) {shape = Block.column(10.0, 0.0, 11.0);}
        else if (id.equals("minecraft:allium")) {shape = Block.column(8.0, 0.0, 15.0);}
        else if (id.equals("minecraft:blue_orchid")) {shape = Block.column(12.0, 0.0, 13.0);}
        else if (id.equals("minecraft:lily_of_the_valley")) {shape = Block.column(10.0, 0.0, 13.0);}
        else if (id.equals("minecraft:red_tulip")) {shape = Block.column(8.0, 0.0, 14.0);}
        else if (id.equals("minecraft:orange_tulip")) {shape = Block.column(8.0, 0.0, 14.0);}
        else if (id.equals("minecraft:pink_tulip")) {shape = Block.column(8.0, 0.0, 14.0);}
        else if (id.equals("minecraft:white_tulip")) {shape = Block.column(8.0, 0.0, 14.0);}
        else if (id.equals("calcium:pontederia")) {shape = Block.column(8.0, 0.0, 17.0);}
        else if (id.equals("calcium:hibiscus")) {shape = Block.column(8.0, 0.0, 16.0);}
        else if (id.equals("calcium:poker")) {shape = Block.column(10.0, 0.0, 16.0);}
        else if (id.equals("minecraft:closed_eyeblossom")) {shape = Block.column(8.0, 0.0, 13.0);}
        else if (id.equals("minecraft:open_eyeblossom")) {shape = Block.column(6.0, 0.0, 10.0);}
        else if (id.equals("minecraft:torchflower")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:wither_rose")) {shape = Block.column(8.0, 0.0, 12.0);}
        else if (id.equals("minecraft:red_mushroom")) {shape = Block.column(8.0, 0.0, 8.0);}
        else if (id.equals("minecraft:brown_mushroom")) {shape = Block.column(10.0, 0.0, 8.0);}
        else if (id.equals("calcium:black_stinkhorn")) {shape = Block.column(6.0, 0.0, 11.0);}
        else if (id.equals("calcium:white_stinkhorn")) {shape = Block.column(6.0, 0.0, 12.0);}

        else if (id.equals("minecraft:lilac")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:lilac#upper")) {shape = Block.column(14.0, 0.0, 15.0);}
        else if (id.equals("minecraft:rose_bush")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:rose_bush#upper")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:peony")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:peony#upper")) {shape = Block.column(14.0, 0.0, 13.0);}
        else if (id.equals("minecraft:sunflower")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:sunflower#upper")) {shape = Block.column(14.0, 0.0, 14.0);}
        else if (id.equals("calcium:manedrop")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("calcium:manedrop#upper")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("calcium:guzmania")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("calcium:guzmania#upper")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:pitcher_plant")) {shape = Block.column(14.0, 0.0, 16.0);}
        else if (id.equals("minecraft:pitcher_plant#upper")) {shape = Block.column(14.0, 0.0, 12.0);}
        else if (id.equals("minecraft:small_dripleaf")) {shape = Block.column(12.0, 0.0, 16.0);}
        else if (id.equals("minecraft:small_dripleaf#upper")) {shape = Block.column(12.0, 0.0, 15.0);}

        else if (id.equals("minecraft:cactus_flower")) {shape = Block.column(14.0, 0.0, 5.0);}
        else if (id.equals("minecraft:spore_blossom")) {shape = Block.column(16.0, 10.0, 16.0);}
        else if (id.equals("minecraft:hanging_roots")) {shape = Block.column(14.0, 5.0, 16.0);}
        else if (id.equals("minecraft:lily_pad")) {shape = Block.column(14.0, -2.3, -0.3);}
        else if (id.equals("calcium:duckweed")) {shape = Block.column(16.0, -2.3, -0.3);}
        else if (id.equals("minecraft:sugar_cane")) {shape = Block.column(14.0, 0.0, 16.0);}

        return Optional.ofNullable(shape);
    }

}