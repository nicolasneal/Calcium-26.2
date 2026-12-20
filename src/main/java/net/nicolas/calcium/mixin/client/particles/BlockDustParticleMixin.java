package net.nicolas.calcium.mixin.client.particles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.component.DamageResistant;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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
    @Unique private static final Map<BlockStateModel, TextureAtlasSprite[]> SPLIT_SPRITES = new WeakHashMap<>();
    @Unique private static final TextureAtlasSprite[] NO_SPLIT = new TextureAtlasSprite[0];
    @Unique private static final String SPLIT_SPRITE_FOLDER = "block/plants/";

    @Shadow @Final private float uo;
    @Shadow @Final private float vo;

    @Unique private boolean calcium$burns;

    protected BlockDustParticleMixin(ClientLevel world, double x, double y, double z, TextureAtlasSprite sprite) {
        super(world, x, y, z, sprite);
    }

    @Inject(method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V", at = @At("TAIL"))
    private void calcium$adjustParticleColor(ClientLevel level, double x, double y, double z, double xa, double ya, double za, BlockState blockState, BlockPos pos, CallbackInfo ci) {
        DamageResistant resistance = blockState.getBlock().asItem().components().get(DataComponents.DAMAGE_RESISTANT);
        this.calcium$burns = resistance == null || !resistance.isResistantTo(level.damageSources().inFire());

        calcium$applySplitSprite(level, blockState, pos);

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

    @Unique private void calcium$applySplitSprite(ClientLevel level, BlockState state, BlockPos pos) {
        if (state.getBlock() instanceof FlowerPotBlock) {
            return;
        }
        BlockTintSource particleTint = Minecraft.getInstance().getBlockColors().getTintSource(state, 0);
        if (particleTint != null && (particleTint.colorAsTerrainParticle(state, level, pos) & 0xFFFFFF) != 0xFFFFFF) {
            return;
        }
        BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
        TextureAtlasSprite[] split = SPLIT_SPRITES.computeIfAbsent(model, key -> calcium$findSplitSprites(key));
        if (split.length == 0) {
            return;
        }
        TextureAtlasSprite stem = split[0];
        TextureAtlasSprite flower = split[1];
        int stemPixels = calcium$countOpaque(stem);
        int flowerPixels = flower == null ? -1 : calcium$countOpaque(flower);
        if (stemPixels >= flowerPixels) {
            this.sprite = stem;
            BlockTintSource tint = Minecraft.getInstance().getBlockColors().getTintSource(state, 0);
            if (tint != null) {
                int color = tint.colorInWorld(state, level, pos);
                this.rCol *= (color >> 16 & 0xFF) / 255.0F;
                this.gCol *= (color >> 8 & 0xFF) / 255.0F;
                this.bCol *= (color & 0xFF) / 255.0F;
            }
        } else {
            this.sprite = flower;
        }
    }

    @Unique private int calcium$countOpaque(TextureAtlasSprite sprite) {
        SpriteContents contents = sprite.contents();
        int size = contents.width();
        int region = Math.max(1, size / 4);
        int x0 = Math.min(size - region, (int) (size * this.uo / 4.0F));
        int y0 = Math.min(contents.height() - region, (int) (contents.height() * this.vo / 4.0F));
        int count = 0;
        for (int x = x0; x < x0 + region; x++) {
            for (int y = y0; y < y0 + region; y++) {
                if (!contents.isTransparent(0, x, y)) {
                    count++;
                }
            }
        }
        return count;
    }

    @Unique private static TextureAtlasSprite[] calcium$findSplitSprites(BlockStateModel model) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);
        TextureAtlasSprite stem = null;
        TextureAtlasSprite flower = null;
        for (BlockStateModelPart part : parts) {
            for (Direction side : QUAD_SIDES) {
                for (BakedQuad quad : part.getQuads(side)) {
                    BakedQuad.MaterialInfo info = quad.materialInfo();
                    if (!info.sprite().contents().name().getPath().startsWith(SPLIT_SPRITE_FOLDER)) {
                        continue;
                    }
                    if (info.tintIndex() == 0) {
                        stem = info.sprite();
                    } else if (info.tintIndex() == -1) {
                        flower = info.sprite();
                    }
                }
            }
        }
        if (stem == null) {
            return NO_SPLIT;
        }
        return new TextureAtlasSprite[]{stem, flower};
    }

    @Override public void tick() {
        if (this.calcium$burns && calcium$isTouchingFire()) {
            this.level.addParticle(ParticleTypes.SMOKE, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            this.remove();
            return;
        }
        super.tick();
    }

    @Unique private boolean calcium$isTouchingFire() {
        BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
        BlockState state = this.level.getBlockState(pos);
        FluidState fluid = state.getFluidState();
        if (fluid.is(FluidTags.LAVA)) {
            return pos.getY() + fluid.getHeight(this.level, pos) >= this.y;
        }
        if (!state.is(BlockTags.FIRE)) {
            return false;
        }
        VoxelShape shape = state.getShape(this.level, pos);
        return !shape.isEmpty() && shape.bounds().move(pos).contains(this.x, this.y, this.z);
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