package dev.ravennest.client.feature.sellprice;

import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.render.SlotTextRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class ItemSellPriceRenderer {
	private ItemSellPriceRenderer() {
	}

	public static void renderDecorations(GuiGraphicsExtractor guiGraphics, Font font, ItemStack stack, int x, int y, String fallbackText) {
		if (stack.isEmpty() || !FeatureRegistry.isEnabled(ItemSellPriceFeature.INSTANCE)) {
			guiGraphics.itemDecorations(font, stack, x, y, fallbackText);
			return;
		}

		String price = ItemSellPriceAnalyzer.analyze(stack).orElse(null);
		SlotTextRenderer.renderTopRight(guiGraphics, font, stack, x, y, fallbackText, price, ItemSellPriceFeature.getTextColor());
	}
}