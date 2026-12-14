package dev.ravennest.client.feature.trinketoutline;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

final class OutlineRenderType {
	private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET)
		.withLocation(TrinketOutline.PIPELINE_ID)
		.withFragmentShader(TrinketOutline.SHADER)
		.withBindGroupLayout(BindGroupLayouts.SAMPLER1)
		.withCull(false)
		.build();

	static {
		// lets the shader read the depth of the world, which changes when the window is resized
		Minecraft.getInstance().getTextureManager().register(TrinketOutline.WORLD_DEPTH_ID, new AbstractTexture() {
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
		return RenderType.create(
			"ravennest_occluded_outline",
			RenderSetup.builder(PIPELINE)
				.withTexture("Sampler0", texture)
				.withTexture("Sampler1", TrinketOutline.WORLD_DEPTH_ID)
				.setOutputTarget(OutputTarget.OUTLINE_TARGET)
				.setOutline(RenderSetup.OutlineProperty.IS_OUTLINE)
				.createRenderSetup());
	}
}
