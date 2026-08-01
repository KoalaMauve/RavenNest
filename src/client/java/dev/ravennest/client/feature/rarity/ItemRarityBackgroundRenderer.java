package dev.ravennest.client.feature.rarity;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;

// draw rarity background behind the item render
public final class ItemRarityBackgroundRenderer {
	private static final int SLOT_SIZE = 16;
	private static final int BACKGROUND_ALPHA = 0xA0;

	private ItemRarityBackgroundRenderer() {
	}

	public static void render(GuiGraphicsExtractor guiGraphics, Slot slot) {
		if (!slot.hasItem()) {
			return;
		}

		ItemRarityAnalyzer.analyze(slot.getItem()).ifPresent(rarity ->
			guiGraphics.fill(slot.x, slot.y, slot.x + SLOT_SIZE, slot.y + SLOT_SIZE, rarity.getArgb(BACKGROUND_ALPHA)));
	}
}
