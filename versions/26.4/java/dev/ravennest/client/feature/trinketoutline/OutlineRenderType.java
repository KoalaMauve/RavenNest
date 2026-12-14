package dev.ravennest.client.feature.trinketoutline;

import java.nio.file.Path;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

final class OutlineRenderType {
	private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET)
		.withLocation(TrinketOutline.PIPELINE_ID)
		.withFragmentShader(TrinketOutline.SHADER)
		.withBindGroupLayout(BindGroupLayouts.SAMPLER1)
		.withCull(false)
		.build();

	static {
		// lets the shader read the depth of the world, which changes when the window is resized
		Minecraft.getInstance().getTextureManager().registerProvider(TrinketOutline.WORLD_DEPTH_ID,
			new TextureProvider<TextureProvider.IntermediaryResources, TextureHandle>() {
				@Override
				public TextureProvider.IntermediaryResources prepareState(ResourceManager manager, Identifier id) {
					return missingState();
				}

				@Override
				public TextureProvider.IntermediaryResources missingState() {
					return () -> {
					};
				}

				@Override
				public TextureHandle createTexture(TextureProvider.IntermediaryResources resources, Identifier id) {
					return new WorldDepth();
				}

				@Override
				public void dumpContents(Identifier id, Path directory, TextureHandle texture) {
				}

				@Override
				public void releaseTexture(TextureHandle texture) {
				}
			});
	}

	private OutlineRenderType() {
	}

	private static final class WorldDepth implements TextureHandle {
		@Override
		public GpuTextureView textureView() {
			return Minecraft.getInstance().gameRenderer.mainRenderTarget().getDepthTextureView();
		}

		@Override
		public GpuSampler sampler() {
			return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
		}
	}

	static RenderType create(Identifier texture) {
		return RenderType.create(
			"ravennest_occluded_outline",
			RenderSetup.nonOitBuilder(PIPELINE)
				.withTexture("Sampler0", texture)
				.withTexture("Sampler1", TrinketOutline.WORLD_DEPTH_ID)
				.setOutline(RenderSetup.OutlineProperty.IS_OUTLINE)
				.createRenderSetup());
	}
}
