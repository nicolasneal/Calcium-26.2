package net.nicolas.calcium.mixin.client.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

@Mixin(TerrainParticle.class)
public abstract class BlockDustParticleMixin extends SingleQuadParticle {

    @Unique private static final float VANILLA_MULTIPLIER = 0.6F;
    @Unique private static final float UNSHADED_MULTIPLIER = 1.0F;
    @Unique private static final float SHADED_MULTIPLIER = 0.8F;
    @Unique private static final Direction[] QUAD_SIDES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null};
    @Unique private static final Map<BlockStateModel, Boolean> UNSHADED_MODELS = new WeakHashMap<>();

    protected BlockDustParticleMixin(ClientLevel world, double x, double y, double z, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);
    }

    @Inject(method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V", at = @At("TAIL"))
    private void calcium$adjustParticleColor(ClientLevel level, double x, double y, double z, double xa, double ya, double za, BlockState blockState, BlockPos pos, CallbackInfo ci) {
        float multiplier = calcium$isUnshaded(blockState) ? UNSHADED_MULTIPLIER : SHADED_MULTIPLIER;
        if (blockState.is(Blocks.WATER_CAULDRON)) {
            this.rCol = multiplier;
            this.gCol = multiplier;
            this.bCol = multiplier;
        } else {
            float scale = multiplier / VANILLA_MULTIPLIER;
            this.rCol *= scale;
            this.gCol *= scale;
            this.bCol *= scale;
        }
    }

    @Unique private static boolean calcium$isUnshaded(BlockState state) {
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        return UNSHADED_MODELS.computeIfAbsent(model, key -> calcium$computeUnshaded(key));
    }

    @Unique private static boolean calcium$computeUnshaded(BlockStateModel model) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        if (parts.isEmpty()) {
            return false;
        }
        for (BlockStateModelPart part : parts) {
            if (part.useAmbientOcclusion() || !calcium$allQuadsUnshaded(part)) {
                return false;
            }
        }
        return true;
    }

    @Unique private static boolean calcium$allQuadsUnshaded(BlockStateModelPart part) {
        boolean anyQuad = false;
        for (Direction side : QUAD_SIDES) {
            for (BakedQuad quad : part.getQuads(side)) {
                if (quad.materialInfo().shadeDirectionOverride() == null) {
                    return false;
                }
                anyQuad = true;
            }
        }
        return anyQuad;
    }

}