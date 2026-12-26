package net.nicolas.calcium.mixin.performance.sodium;

import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.caffeinemc.mods.sodium.client.world.biome.LevelBiomeSlice;
import net.caffeinemc.mods.sodium.client.world.cloned.ChunkRenderContext;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = LevelBiomeSlice.class, remap = false)
public abstract class LevelBiomeSliceMixin {

    @Unique private static final int SECTION_COUNT = 27;

    @Shadow private int blockX;
    @Shadow private int blockY;
    @Shadow private int blockZ;

    @Unique private final PalettedContainerRO<Holder<Biome>>[] calcium$sections = new PalettedContainerRO[SECTION_COUNT];
    @Unique private final Holder<Biome>[] calcium$onlyBiomes = new Holder[SECTION_COUNT];
    @Unique private final boolean[] calcium$checked = new boolean[SECTION_COUNT];

    @Overwrite private void copySectionBiomeData(ChunkRenderContext context, int sectionX, int sectionY, int sectionZ, Holder<Biome> defaultBiome) {
        int index = LevelSlice.getLocalSectionIndex(sectionX, sectionY, sectionZ);
        PalettedContainerRO<Holder<Biome>> biomes = context.getSections()[index].getBiomeData();
        this.calcium$sections[index] = biomes;
        this.calcium$onlyBiomes[index] = biomes == null ? defaultBiome : null;
        this.calcium$checked[index] = biomes == null;
    }

    @Overwrite public Holder<Biome> getBiome(int x, int y, int z) {
        int localX = x - this.blockX;
        int localY = y - this.blockY;
        int localZ = z - this.blockZ;
        int index = LevelSlice.getLocalSectionIndex(localX >> 4, localY >> 4, localZ >> 4);

        if (!this.calcium$checked[index]) {
            this.calcium$onlyBiomes[index] = calcium$findOnlyBiome(this.calcium$sections[index]);
            this.calcium$checked[index] = true;
        }

        Holder<Biome> onlyBiome = this.calcium$onlyBiomes[index];
        return onlyBiome != null ? onlyBiome : this.calcium$sections[index].get(localX & 15, localY & 15, localZ & 15);
    }

    @Unique private static Holder<Biome> calcium$findOnlyBiome(PalettedContainerRO<Holder<Biome>> biomes) {
        Holder<Biome> first = biomes.get(0, 0, 0);
        return biomes.maybeHas(biome -> biome != first) ? null : first;
    }

}