package net.nicolas.calcium.mixin.hitboxes.plants;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusFlowerBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.DryVegetationBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.HangingRootsBlock;
import net.minecraft.world.level.block.LilyPadBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.ShortDryGrassBlock;
import net.minecraft.world.level.block.SmallDripleafBlock;
import net.minecraft.world.level.block.SporeBlossomBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.TallDryGrassBlock;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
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

@Mixin(value = {FlowerBlock.class, MangrovePropaguleBlock.class, CactusFlowerBlock.class, MushroomBlock.class, SaplingBlock.class, TallGrassBlock.class, BushBlock.class, DryVegetationBlock.class, SporeBlossomBlock.class, HangingRootsBlock.class, LilyPadBlock.class, BambooSaplingBlock.class, SugarCaneBlock.class, DoublePlantBlock.class, GenericPlantBlock.class, DirtPlantBlock.class, ShortDryGrassBlock.class, TallDryGrassBlock.class, SeagrassBlock.class, TallSeagrassBlock.class, SmallDripleafBlock.class}, priority = 1500)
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

        VoxelShape shape = switch (id) {
            case "minecraft:oak_sapling" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:spruce_sapling" -> Block.column(10.0, 0.0, 16.0);
            case "minecraft:birch_sapling" -> Block.column(10.0, 0.0, 16.0);
            case "minecraft:jungle_sapling" -> Block.column(10.0, 0.0, 16.0);
            case "minecraft:acacia_sapling" -> Block.column(12.0, 0.0, 16.0);
            case "minecraft:dark_oak_sapling" -> Block.column(12.0, 0.0, 15.0);
            case "minecraft:cherry_sapling" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:pale_oak_sapling" -> Block.column(12.0, 0.0, 17.0);
            case "minecraft:poplar_sapling" -> Block.column(12.0, 0.0, 16.0);
            case "calcium:willow_sapling" -> Block.column(12.0, 0.0, 15.0);
            case "calcium:jacaranda_sapling" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:mangrove_propagule" -> state.getValue(MangrovePropaguleBlock.HANGING) ? null : Block.column(8.0, 0.0, 15.0);
            case "minecraft:bamboo_sapling" -> Block.column(8.0, 0.0, 14.0);

            case "minecraft:short_grass" -> Block.column(14.0, 0.0, 14.0);
            case "minecraft:fern" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:bush" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:dead_bush" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:red_shrub" -> Block.column(14.0, 0.0, 15.0);
            case "calcium:short_icy_iris" -> Block.column(14.0, 0.0, 16.0);
            case "calcium:busy_lizzie" -> Block.column(16.0, 0.0, 14.0);
            case "minecraft:short_dry_grass" -> Block.column(10.0, 0.0, 10.0);
            case "minecraft:tall_dry_grass" -> Block.column(14.0, 0.0, 16.0);

            case "minecraft:tall_grass" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:tall_grass#upper" -> Block.column(14.0, 0.0, 13.0);
            case "minecraft:large_fern" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:large_fern#upper" -> Block.column(14.0, 0.0, 13.0);
            case "calcium:barley" -> Block.column(16.0, 0.0, 16.0);
            case "calcium:barley#upper" -> Block.column(16.0, 0.0, 15.0);
            case "calcium:sea_oats" -> Block.column(14.0, 0.0, 16.0);
            case "calcium:sea_oats#upper" -> Block.column(14.0, 0.0, 17.0);
            case "calcium:pampas" -> Block.column(16.0, 0.0, 16.0);
            case "calcium:pampas#upper" -> Block.column(16.0, 0.0, 17.0);
            case "calcium:tall_icy_iris" -> Block.column(14.0, 0.0, 16.0);
            case "calcium:tall_icy_iris#upper" -> Block.column(14.0, 0.0, 13.0);
            case "calcium:lavender" -> Block.column(14.0, 0.0, 16.0);
            case "calcium:lavender#upper" -> Block.column(14.0, 0.0, 4.0);
            case "calcium:reeds" -> Block.column(14.0, 0.0, 16.0);
            case "calcium:reeds#upper" -> Block.column(14.0, 0.0, 14.0);

            case "calcium:wild_wheat" -> Block.column(16.0, 0.0, 17.0);
            case "calcium:wild_carrot" -> Block.column(14.0, 0.0, 16.0);
            case "calcium:wild_potato" -> Block.column(12.0, 0.0, 17.0);
            case "calcium:wild_beetroot" -> Block.column(14.0, 0.0, 15.0);

            case "minecraft:seagrass" -> Block.column(14.0, 0.0, 13.0);
            case "minecraft:tall_seagrass" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:tall_seagrass#upper" -> Block.column(14.0, 0.0, 16.0);

            case "minecraft:dandelion" -> Block.column(14.0, 0.0, 12.0);
            case "minecraft:golden_dandelion" -> Block.column(14.0, 0.0, 13.0);
            case "minecraft:poppy" -> Block.column(14.0, 0.0, 13.0);
            case "minecraft:cornflower" -> Block.column(12.0, 0.0, 13.0);
            case "minecraft:oxeye_daisy" -> Block.column(8.0, 0.0, 15.0);
            case "minecraft:azure_bluet" -> Block.column(14.0, 0.0, 15.0);
            case "minecraft:allium" -> Block.column(8.0, 0.0, 15.0);
            case "minecraft:blue_orchid" -> Block.column(12.0, 0.0, 13.0);
            case "minecraft:lily_of_the_valley" -> Block.column(10.0, 0.0, 13.0);
            case "minecraft:red_tulip" -> Block.column(8.0, 0.0, 14.0);
            case "minecraft:orange_tulip" -> Block.column(8.0, 0.0, 14.0);
            case "minecraft:pink_tulip" -> Block.column(8.0, 0.0, 14.0);
            case "minecraft:white_tulip" -> Block.column(8.0, 0.0, 14.0);
            case "calcium:pontederia" -> Block.column(8.0, 0.0, 17.0);
            case "calcium:hibiscus" -> Block.column(8.0, 0.0, 16.0);
            case "calcium:poker" -> Block.column(10.0, 0.0, 16.0);
            case "minecraft:closed_eyeblossom" -> Block.column(8.0, 0.0, 13.0);
            case "minecraft:open_eyeblossom" -> Block.column(6.0, 0.0, 10.0);
            case "minecraft:torchflower" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:wither_rose" -> Block.column(8.0, 0.0, 12.0);
            case "minecraft:red_mushroom" -> Block.column(10.0, 0.0, 11.0);
            case "minecraft:brown_mushroom" -> Block.column(10.0, 0.0, 8.0);
            case "calcium:black_stinkhorn" -> Block.column(6.0, 0.0, 11.0);
            case "calcium:white_stinkhorn" -> Block.column(6.0, 0.0, 12.0);

            case "minecraft:lilac" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:lilac#upper" -> Block.column(14.0, 0.0, 15.0);
            case "minecraft:rose_bush" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:rose_bush#upper" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:peony" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:peony#upper" -> Block.column(14.0, 0.0, 13.0);
            case "minecraft:sunflower" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:sunflower#upper" -> Block.column(14.0, 0.0, 14.0);
            case "calcium:manedrop" -> Block.column(14.0, 0.0, 16.0);
            case "calcium:manedrop#upper" -> Block.column(14.0, 0.0, 16.0);
            case "calcium:guzmania" -> Block.column(14.0, 0.0, 16.0);
            case "calcium:guzmania#upper" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:pitcher_plant" -> Block.column(14.0, 0.0, 16.0);
            case "minecraft:pitcher_plant#upper" -> Block.column(14.0, 0.0, 12.0);
            case "minecraft:small_dripleaf" -> Block.column(12.0, 0.0, 16.0);
            case "minecraft:small_dripleaf#upper" -> Block.column(12.0, 0.0, 15.0);

            case "minecraft:cactus_flower" -> Block.column(14.0, 0.0, 5.0);
            case "minecraft:spore_blossom" -> Block.column(16.0, 10.0, 16.0);
            case "minecraft:hanging_roots" -> Block.column(14.0, 5.0, 16.0);
            case "minecraft:lily_pad" -> Block.column(14.0, -2.3, -0.3);
            case "minecraft:sugar_cane" -> Block.column(14.0, 0.0, 16.0);

            default -> null;
        };

        return Optional.ofNullable(shape);
    }

}