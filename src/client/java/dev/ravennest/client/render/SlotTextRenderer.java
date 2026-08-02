package dev.ravennest.client.render;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class SlotTextRenderer {
	private SlotTextRenderer() {
	}

	public static void renderTopRight(GuiGraphicsExtractor guiGraphics, Font font, ItemStack stack, int x, int y, String fallbackText, String overlayText, int color) {
		if (overlayText == null || overlayText.isEmpty()) {
			guiGraphics.itemDecorations(font, stack, x, y, fallbackText);
			return;
		}

		guiGraphics.itemDecorations(font, stack, x, y, "");
		guiGraphics.text(font, overlayText, x + 17 - font.width(overlayText), y + 1, color, true);
	}
}