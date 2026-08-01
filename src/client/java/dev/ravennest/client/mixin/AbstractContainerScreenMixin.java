package dev.ravennest.client.mixin;

import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.rarity.ItemRarityBackgroundRenderer;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
	@Inject(method = "extractSlot", at = @At("HEAD"))
	private void ravennest$renderRarityBackground(GuiGraphicsExtractor guiGraphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
		if (FeatureRegistry.isEnabled(ItemRarityFeature.INSTANCE)) {
			ItemRarityBackgroundRenderer.render(guiGraphics, slot);
		}
	}
}
