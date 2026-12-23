package net.nicolas.calcium.mixin.worldgen;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.structures.OceanMonumentStructure;
import net.nicolas.calcium.mixin.accessors.MonumentBuildingAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

@Mixin(OceanMonumentStructure.class)
public abstract class OceanMonumentStructureMixin {

    @Inject(method = "generatePieces", at = @At("TAIL"))
    private static void calcium$sinkToOceanFloor(StructurePiecesBuilder builder, Structure.GenerationContext context, CallbackInfo ci) {
        StructurePiece monument = builder.build().pieces().getFirst();
        BoundingBox box = monument.getBoundingBox();
        int[][] columns = {
            {box.getCenter().getX(), box.getCenter().getZ()},
            {box.minX(), box.minZ()},
            {box.minX(), box.maxZ()},
            {box.maxX(), box.minZ()},
            {box.maxX(), box.maxZ()}
        };
        int[] floors = new int[columns.length];

        for (int i = 0; i < columns.length; i++) {
            floors[i] = context.chunkGenerator().getFirstFreeHeight(columns[i][0], columns[i][1], Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
        }

        Arrays.sort(floors);
        calcium$moveVertically(monument, Math.min(floors[columns.length / 2], box.minY()) - box.minY());
    }

    @Inject(method = "regeneratePiecesAfterLoad", at = @At("RETURN"))
    private static void calcium$keepSavedHeight(ChunkPos chunkPos, long seed, PiecesContainer savedPieces, CallbackInfoReturnable<PiecesContainer> cir) {
        if (!savedPieces.pieces().isEmpty()) {
            StructurePiece monument = cir.getReturnValue().pieces().getFirst();
            calcium$moveVertically(monument, savedPieces.pieces().getFirst().getBoundingBox().minY() - monument.getBoundingBox().minY());
        }
    }

    @Unique private static void calcium$moveVertically(StructurePiece monument, int offset) {
        monument.move(0, offset, 0);

        for (StructurePiece child : ((MonumentBuildingAccessor) monument).calcium$getChildPieces()) {
            child.move(0, offset, 0);
        }
    }

}