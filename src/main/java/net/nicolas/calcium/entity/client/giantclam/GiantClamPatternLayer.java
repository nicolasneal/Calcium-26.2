package net.nicolas.calcium.entity.client.giantclam;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.item.component.FireworkExplosion;
import net.nicolas.calcium.entity.custom.GiantClamVariant;

import java.util.Map;

public class GiantClamPatternLayer extends RenderLayer<GiantClamRenderState, GiantClamModel> {

    private static final Map<GiantClamVariant.Pattern, Identifier> TEXTURES = Util.makeEnumMap(GiantClamVariant.Pattern.class, pattern -> Identifier.fromNamespaceAndPath("calcium", "textures/entity/clam/giant_clam_" + pattern.patternName() + ".png"));

    private final GiantClamModel model;

    public GiantClamPatternLayer(RenderLayerParent<GiantClamRenderState, GiantClamModel> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new GiantClamModel(modelSet.bakeLayer(GiantClamRenderer.LAYER));
    }

    @Override public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, GiantClamRenderState state, float yRot, float xRot) {
        if (state.pattern == GiantClamVariant.Pattern.NO_PATTERN) {
            return;
        }

        int fireworkColor = FireworkExplosion.defaultFireworkTint(state.dyeColor);
        this.model.setupAnim(state);
        coloredCutoutModelCopyLayerRender(this.model, TEXTURES.get(state.pattern), poseStack, submitNodeCollector, lightCoords, state, ARGB.opaque(fireworkColor), 1);
    }

}