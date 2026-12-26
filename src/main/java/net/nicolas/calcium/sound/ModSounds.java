package net.nicolas.calcium.sound;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.nicolas.calcium.mixin.accessors.BlockBehaviourAccessor;

import java.util.Optional;

    // This class stores overrides for Vanilla sound group assignments.

public final class ModSounds {

    private ModSounds() {}

    public static void initialize() {
        setSoundGroup(Blocks.BRICKS, BlockSoundSets.NETHER_BRICKS);
        setSoundGroup(Blocks.BRICK_STAIRS, BlockSoundSets.NETHER_BRICKS);
        setSoundGroup(Blocks.BRICK_SLAB, BlockSoundSets.NETHER_BRICKS);
        setSoundGroup(Blocks.BRICK_WALL, BlockSoundSets.NETHER_BRICKS);

        setSoundGroup(Blocks.END_STONE, ModSoundGroups.END_STONE);
        setSoundGroup(Blocks.END_STONE_BRICKS, ModSoundGroups.END_STONE);
        setSoundGroup(Blocks.END_STONE_BRICK_STAIRS, ModSoundGroups.END_STONE);
        setSoundGroup(Blocks.END_STONE_BRICK_SLAB, ModSoundGroups.END_STONE);
        setSoundGroup(Blocks.END_STONE_BRICK_WALL, ModSoundGroups.END_STONE);

        setSoundGroup(Blocks.PURPUR_BLOCK, ModSoundGroups.PURPUR);
        setSoundGroup(Blocks.PURPUR_STAIRS, ModSoundGroups.PURPUR);
        setSoundGroup(Blocks.PURPUR_SLAB, ModSoundGroups.PURPUR);
        setSoundGroup(Blocks.PURPUR_PILLAR, ModSoundGroups.PURPUR);

        setSoundGroup(Blocks.DIRT, BlockSoundSets.ROOTED_DIRT);
        setSoundGroup(Blocks.COARSE_DIRT, BlockSoundSets.ROOTED_DIRT);
        setSoundGroup(Blocks.PODZOL, BlockSoundSets.ROOTED_DIRT);
        setSoundGroup(Blocks.FARMLAND, BlockSoundSets.ROOTED_DIRT);
        setSoundGroup(Blocks.DIRT_PATH, BlockSoundSets.ROOTED_DIRT);
        setSoundGroup(Blocks.CLAY, BlockSoundSets.ROOTED_DIRT);

        setSoundGroup(Blocks.OAK_LEAVES, BlockSoundSets.CHERRY_LEAVES);
        setSoundGroup(Blocks.SPRUCE_LEAVES, BlockSoundSets.CHERRY_LEAVES);
        setSoundGroup(Blocks.BIRCH_LEAVES, BlockSoundSets.CHERRY_LEAVES);
        setSoundGroup(Blocks.JUNGLE_LEAVES, BlockSoundSets.CHERRY_LEAVES);
        setSoundGroup(Blocks.ACACIA_LEAVES, BlockSoundSets.CHERRY_LEAVES);
        setSoundGroup(Blocks.DARK_OAK_LEAVES, BlockSoundSets.CHERRY_LEAVES);
        setSoundGroup(Blocks.MANGROVE_LEAVES, BlockSoundSets.CHERRY_LEAVES);
        setSoundGroup(Blocks.PALE_OAK_LEAVES, BlockSoundSets.CHERRY_LEAVES);

        setSoundGroup(Blocks.OAK_SAPLING, BlockSoundSets.CHERRY_SAPLING);
        setSoundGroup(Blocks.SPRUCE_SAPLING, BlockSoundSets.CHERRY_SAPLING);
        setSoundGroup(Blocks.BIRCH_SAPLING, BlockSoundSets.CHERRY_SAPLING);
        setSoundGroup(Blocks.JUNGLE_SAPLING, BlockSoundSets.CHERRY_SAPLING);
        setSoundGroup(Blocks.ACACIA_SAPLING, BlockSoundSets.CHERRY_SAPLING);
        setSoundGroup(Blocks.DARK_OAK_SAPLING, BlockSoundSets.CHERRY_SAPLING);
        setSoundGroup(Blocks.MANGROVE_PROPAGULE, BlockSoundSets.CHERRY_SAPLING);
        setSoundGroup(Blocks.PALE_OAK_SAPLING, BlockSoundSets.CHERRY_SAPLING);
        setSoundGroup(Blocks.POPLAR_SAPLING, BlockSoundSets.CHERRY_SAPLING);

        setSoundGroup(Blocks.RED_MUSHROOM_BLOCK, BlockSoundSets.WART_BLOCK);
        setSoundGroup(Blocks.BROWN_MUSHROOM_BLOCK, BlockSoundSets.WART_BLOCK);
        setSoundGroup(Blocks.MUSHROOM_STEM, BlockSoundSets.WART_BLOCK);

        setSoundGroup(Blocks.RAW_COPPER_BLOCK, BlockSoundSets.STONE);

        setSoundGroup(Blocks.SHORT_GRASS, BlockSoundSets.PINK_PETALS);
        setSoundGroup(Blocks.TALL_GRASS, BlockSoundSets.PINK_PETALS);
        setSoundGroup(Blocks.SHORT_DRY_GRASS, BlockSoundSets.PINK_PETALS);
        setSoundGroup(Blocks.TALL_DRY_GRASS, BlockSoundSets.PINK_PETALS);
        setSoundGroup(Blocks.FERN, BlockSoundSets.PINK_PETALS);
        setSoundGroup(Blocks.LARGE_FERN, BlockSoundSets.PINK_PETALS);
        setSoundGroup(Blocks.BUSH, BlockSoundSets.PINK_PETALS);
        setSoundGroup(Blocks.DEAD_BUSH, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.DANDELION, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.POPPY, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.BLUE_ORCHID, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.ALLIUM, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.AZURE_BLUET, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.RED_TULIP, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.ORANGE_TULIP, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.WHITE_TULIP, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.PINK_TULIP, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.OXEYE_DAISY, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.CORNFLOWER, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.LILY_OF_THE_VALLEY, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.TORCHFLOWER, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.CLOSED_EYEBLOSSOM, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.OPEN_EYEBLOSSOM, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.WITHER_ROSE, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.SUGAR_CANE, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.SUNFLOWER, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.LILAC, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.ROSE_BUSH, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.PEONY, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.GOLDEN_DANDELION, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.ATTACHED_PUMPKIN_STEM, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.PUMPKIN_STEM, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.ATTACHED_MELON_STEM, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.MELON_STEM, BlockSoundSets.AZALEA);
        setSoundGroup(Blocks.CACTUS, BlockSoundSets.SWEET_BERRY_BUSH);
        setSoundGroup(Blocks.GLOW_LICHEN, BlockSoundSets.VINE);
        setSoundGroup(Blocks.RED_MUSHROOM, BlockSoundSets.FUNGUS);
        setSoundGroup(Blocks.BROWN_MUSHROOM, BlockSoundSets.FUNGUS);

        setSoundGroup(Blocks.CHEST, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.TRAPPED_CHEST, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.BARREL, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.CRAFTING_TABLE, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.CARTOGRAPHY_TABLE, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.FLETCHING_TABLE, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.SMITHING_TABLE, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.LOOM, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.LECTERN, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.COMPOSTER, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.BEE_NEST, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.BEEHIVE, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.BOOKSHELF, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.NOTE_BLOCK, BlockSoundSets.SHELF);
        setSoundGroup(Blocks.JUKEBOX, BlockSoundSets.SHELF);
        Blocks.BED.forEach(bed -> setSoundGroup(bed, BlockSoundSets.SHELF));

        setSoundGroup(Blocks.CAULDRON, BlockSoundSets.METAL);
        setSoundGroup(Blocks.WATER_CAULDRON, BlockSoundSets.METAL);
        setSoundGroup(Blocks.LAVA_CAULDRON, BlockSoundSets.METAL);
        setSoundGroup(Blocks.POWDER_SNOW_CAULDRON, BlockSoundSets.METAL);
        setSoundGroup(Blocks.COAL_BLOCK, BlockSoundSets.METAL);
        setSoundGroup(Blocks.LAPIS_BLOCK, BlockSoundSets.METAL);

        setSoundGroup(Blocks.CHORUS_FLOWER, ModSoundGroups.CHORUS_FLOWER);
        setSoundGroup(Blocks.CHORUS_PLANT, ModSoundGroups.CHORUS_STALK);

        setSoundGroup(Blocks.END_PORTAL, ModSoundGroups.END_GATEWAY);
        setSoundGroup(Blocks.END_GATEWAY, ModSoundGroups.END_GATEWAY);
        setSoundGroup(Blocks.END_ROD, ModSoundGroups.END_ROD);

        setSoundGroup(Blocks.BLACKSTONE, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.BLACKSTONE_STAIRS, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.BLACKSTONE_SLAB, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.BLACKSTONE_WALL, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.CHISELED_POLISHED_BLACKSTONE, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.POLISHED_BLACKSTONE, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.POLISHED_BLACKSTONE_STAIRS, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.POLISHED_BLACKSTONE_SLAB, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.POLISHED_BLACKSTONE_WALL, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.POLISHED_BLACKSTONE_BRICKS, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.POLISHED_BLACKSTONE_BRICK_WALL, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, ModSoundGroups.BLACKSTONE);
        setSoundGroup(Blocks.QUARTZ_BLOCK, ModSoundGroups.QUARTZ);
        setSoundGroup(Blocks.QUARTZ_STAIRS, ModSoundGroups.QUARTZ);
        setSoundGroup(Blocks.QUARTZ_SLAB, ModSoundGroups.QUARTZ);
        setSoundGroup(Blocks.SMOOTH_QUARTZ, ModSoundGroups.QUARTZ);
        setSoundGroup(Blocks.SMOOTH_QUARTZ_STAIRS, ModSoundGroups.QUARTZ);
        setSoundGroup(Blocks.SMOOTH_QUARTZ_SLAB, ModSoundGroups.QUARTZ);
        setSoundGroup(Blocks.QUARTZ_BRICKS, ModSoundGroups.QUARTZ);
        setSoundGroup(Blocks.CHISELED_QUARTZ_BLOCK, ModSoundGroups.QUARTZ);
        setSoundGroup(Blocks.QUARTZ_PILLAR, ModSoundGroups.QUARTZ);

        setSoundGroup(Blocks.OBSIDIAN, ModSoundGroups.OBSIDIAN);
        setSoundGroup(Blocks.CRYING_OBSIDIAN, ModSoundGroups.OBSIDIAN);
        setSoundGroup(Blocks.MAGMA_BLOCK, ModSoundGroups.MAGMA);
        setSoundGroup(Blocks.GLOWSTONE, ModSoundGroups.GLOWSTONE);

        setSoundGroup(Blocks.TNT, ModSoundGroups.TNT);
        setSoundGroup(Blocks.TRIPWIRE, BlockSoundSets.WOOL);
        setSoundGroup(Blocks.END_PORTAL_FRAME, ModSoundGroups.END_STONE);

        setSoundGroup(Blocks.REDSTONE_LAMP, ModSoundGroups.LAMP);
    }

    private static void setSoundGroup(Block block, ResourceKey<BlockSoundSet> sounds) {
        ((BlockBehaviourAccessor) block).calcium$setBlockSoundSet(Optional.of(sounds));
    }

}