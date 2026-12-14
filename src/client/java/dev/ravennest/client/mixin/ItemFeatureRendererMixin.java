package dev.ravennest.client.mixin;

import com.mojang.blaze3d.vertex.QuadInstance;
import dev.ravennest.client.feature.outline.OccludedOutline;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// draws the silhouette of trinkets, mimics, chests and lootbags with the depth tested outline instead of the vanilla one
@Mixin(ItemFeatureRenderer.class)
public abstract class ItemFeatureRendererMixin extends RenderTypeFeatureRenderer<ItemFeatureRenderer.Submit> {
	@Shadow
	@Final
	private QuadInstance quadInstance;

	@Inject(method = "prepareOutlineSubmit", at = @At("HEAD"), cancellable = true)
	private void ravennest$occludedOutline(ItemFeatureRenderer.Submit submit, CallbackInfo ci) {
		if (!OccludedOutline.isOccludedColor(submit.outlineColor())) {
			return;
		}

		this.quadInstance.setColor(submit.outlineColor());
		for (BakedQuad quad : submit.quads()) {
			this.getVertexBuilder(OccludedOutline.renderType(quad.materialInfo().sprite().atlasLocation()))
				.putBakedQuad(submit.pose(), quad, this.quadInstance);
		}
		ci.cancel();
	}
}
