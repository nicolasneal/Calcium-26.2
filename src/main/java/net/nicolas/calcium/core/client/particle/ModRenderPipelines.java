package net.nicolas.calcium.core.client.particle;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

public final class ModRenderPipelines {

    private static final BlendFunction ALPHA_SCALED_ADDITIVE = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE);

    private ModRenderPipelines() {}

    public static RenderPipeline additiveParticle(OitStage stage) {
        return RenderPipelines.dynamicPipeline(stage, "calcium_additive_particle", oitStage -> {
            RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withVertexShader("core/particle")
                .withFragmentShader("core/particle")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.PARTICLE)
                .withPrimitiveTopology(PrimitiveTopology.QUADS);
            return RenderPipelines.finishDynamicPipeline(
                builder,
                "calcium_additive_particle",
                true,
                oitStage,
                nonOit -> nonOit.withColorTargetState(new ColorTargetState(ALPHA_SCALED_ADDITIVE))
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER2),
                oit -> oit.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false)).withShaderDefine("OIT_ADDITIVE"),
                accumulate -> accumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER2),
                null
            );
        });
    }

}