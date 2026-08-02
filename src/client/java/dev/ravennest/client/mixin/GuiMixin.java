package dev.ravennest.client.mixin;

import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.rarity.ItemRarityBackgroundRenderer;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class GuiMixin {
	@Inject(method = "extractSlot", at = @At("HEAD"))
	private void ravennest$renderHotbarRarityBackground(
		GuiGraphicsExtractor guiGraphics,
		int x,
		int y,
		DeltaTracker deltaTracker,
		Player player,
		ItemStack stack,
		int seed,
		CallbackInfo ci
	) {
		if (!FeatureRegistry.isEnabled(ItemRarityFeature.INSTANCE)) {
			return;
		}

		ItemRarityBackgroundRenderer.render(guiGraphics, x, y, stack);
	}
}