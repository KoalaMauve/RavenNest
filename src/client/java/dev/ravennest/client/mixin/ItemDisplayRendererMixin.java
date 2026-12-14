package dev.ravennest.client.mixin;

import dev.ravennest.client.feature.outline.OccludedOutline;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// gives trinket, mimic, chest and lootbag displays an outline color, as the glowing effect would
@Mixin(DisplayRenderer.ItemDisplayRenderer.class)
public class ItemDisplayRendererMixin {
	@Inject(
		method = "extractRenderState(Lnet/minecraft/world/entity/Display$ItemDisplay;Lnet/minecraft/client/renderer/entity/state/ItemDisplayEntityRenderState;F)V",
		at = @At("TAIL"))
	private void ravennest$outlineDisplay(Display.ItemDisplay entity, ItemDisplayEntityRenderState state,
		float partialTicks, CallbackInfo ci) {
		int color = OccludedOutline.colorFor(entity);
		if (color != 0) {
			state.outlineColor = color;
		}
	}
}
