package dev.ravennest.client.feature.outline;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.ravennest.client.utils.LunarClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

final class OutlineRenderType {
	private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET)
		.withLocation(OccludedOutline.PIPELINE_ID)
		.withFragmentShader(OccludedOutline.SHADER)
		.withBindGroupLayout(BindGroupLayouts.SAMPLER1)
		.withCull(false)
		.build();

	// Lunar Client gives the outline pass the depth of the world as its depth attachment, and sampling it there is
	// undefined: the vanilla outline gets a depth test instead, as Lunar does for its own outlines.
	// Depth is reversed (bigger is closer), the bias keeps a model from hiding its own outline
	private static final RenderPipeline LUNAR_PIPELINE = RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET)
		.withLocation(OccludedOutline.LUNAR_PIPELINE_ID)
		.withCull(false)
		.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 1.0F, 10.0F))
		.build();

	static {
		// lets the shader read the depth of the world, which changes when the window is resized
		Minecraft.getInstance().getTextureManager().register(OccludedOutline.WORLD_DEPTH_ID, new AbstractTexture() {
			@Override
			public GpuTextureView getTextureView() {
				return Minecraft.getInstance().gameRenderer.mainRenderTarget().getDepthTextureView();
			}

			@Override
			public GpuSampler getSampler() {
				return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
			}
		});
	}

	private OutlineRenderType() {
	}

	static RenderType create(Identifier texture) {
		if (LunarClient.isRunning()) {
			return RenderType.create(
				"ravennest_occluded_outline_lunar",
				RenderSetup.builder(LUNAR_PIPELINE)
					.withTexture("Sampler0", texture)
					.setOutline(RenderSetup.OutlineProperty.IS_OUTLINE)
					.createRenderSetup());
		}
		return RenderType.create(
			"ravennest_occluded_outline",
			RenderSetup.builder(PIPELINE)
				.withTexture("Sampler0", texture)
				.withTexture("Sampler1", OccludedOutline.WORLD_DEPTH_ID)
				.setOutline(RenderSetup.OutlineProperty.IS_OUTLINE)
				.createRenderSetup());
	}
}
