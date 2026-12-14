package dev.ravennest.client.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// the outline target has an empty depth buffer: give it the world depth before outlines are drawn.
// vanilla outline pipelines ignore depth, so they are unaffected.
@Mixin(FeatureRenderDispatcher.PreparedFrame.class)
public abstract class PreparedFrameMixin {
	@Shadow
	public abstract boolean hasAnyOutline();

	@Inject(method = "executeOutline", at = @At("HEAD"))
	private void ravennest$copyWorldDepth(CallbackInfo ci) {
		Minecraft client = Minecraft.getInstance();
		RenderTarget outlineTarget = client.levelRenderer.entityOutlineTarget();
		if (outlineTarget != null && this.hasAnyOutline()) {
			outlineTarget.copyDepthFrom(client.gameRenderer.mainRenderTarget());
		}
	}
}
