package dev.ravennest.client.feature.trinketoutline;

import java.util.function.Function;

import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;

import dev.ravennest.client.RavenNestClient;
import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.FeatureRegistry;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

/**
 * The vanilla glowing outline, except that the silhouette is depth tested against the world,
 * so that nothing hidden behind blocks gets outlined. Vanilla glowing entities are not affected.
 */
public final class TrinketOutline {
	private static final String NAMESPACE = "hypixel_ravengard";
	private static final String TRINKET_PATH = "item/gameplay/trinkets/";

	// the outline shader ignores the vertex alpha, so it can tag our submits; vanilla uses 0xFF
	private static final int MARKER_ALPHA = 0xFE;

	// same settings as the vanilla outline, plus a read-only depth test biased toward the camera
	private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.OUTLINE_SNIPPET)
		.withLocation(RavenNestClient.id("pipeline/occluded_outline"))
		.withCull(false)
		.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 1.0F, 10.0F))
		.build();

	private static final Function<Identifier, RenderType> RENDER_TYPE = Util.memoize(
		texture -> RenderType.create(
			"ravennest_occluded_outline",
			RenderSetup.builder(PIPELINE)
				.withTexture("Sampler0", texture)
				.setOutputTarget(OutputTarget.OUTLINE_TARGET)
				.setOutline(RenderSetup.OutlineProperty.IS_OUTLINE)
				.createRenderSetup()));

	private TrinketOutline() {
	}

	/** The outline color to give to an item display showing this stack, or 0 for no outline. */
	public static int colorFor(ItemStack stack) {
		if (!FeatureRegistry.isEnabled(TrinketOutlineFeature.INSTANCE) || !isTrinket(stack)) {
			return 0;
		}
		return MARKER_ALPHA << 24 | RavenNestConfig.HANDLER.instance().trinketOutlineColor & 0xFFFFFF;
	}

	public static boolean isTrinketColor(int outlineColor) {
		return outlineColor >>> 24 == MARKER_ALPHA;
	}

	public static RenderType renderType(Identifier texture) {
		return RENDER_TYPE.apply(texture);
	}

	public static boolean isTrinket(ItemStack stack) {
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		return model != null
			&& model.getNamespace().equals(NAMESPACE)
			&& model.getPath().startsWith(TRINKET_PATH);
	}
}
