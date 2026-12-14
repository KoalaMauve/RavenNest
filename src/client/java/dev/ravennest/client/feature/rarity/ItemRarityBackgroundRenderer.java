package dev.ravennest.client.feature.rarity;

import dev.ravennest.client.render.GuiQuads;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

// draw rarity background behind the item render
public final class ItemRarityBackgroundRenderer {
	private static final int SLOT_SIZE = 16;
	private static final int BACKGROUND_ALPHA = 0xA0;

	private ItemRarityBackgroundRenderer() {
	}

	public static void render(GuiGraphicsExtractor guiGraphics, Slot slot) {
		render(guiGraphics, slot.x, slot.y, slot.getItem());
	}

	public static void render(GuiGraphicsExtractor guiGraphics, int x, int y, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}

		ItemRarityAnalyzer.analyze(stack)
			.or(() -> ItemRarityAnalyzer.analyzeModelData(stack))
			.ifPresent(rarity ->
			GuiQuads.fill(guiGraphics, x, y, SLOT_SIZE, SLOT_SIZE, rarity.getArgb(BACKGROUND_ALPHA)));
	}
}
