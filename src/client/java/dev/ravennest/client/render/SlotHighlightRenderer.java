package dev.ravennest.client.render;

import dev.ravennest.client.feature.crafting.CraftingHighlight;
import dev.ravennest.client.feature.rarity.ItemRarityAnalyzer;
import dev.ravennest.client.feature.trinketsell.TrinketSellHighlight;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

// replace the rarity background of the slots highlighted by a feature
public final class SlotHighlightRenderer {
	private static final int SLOT_SIZE = 16;
	private static final int BACKGROUND_ALPHA = 0xE0;

	private SlotHighlightRenderer() {
	}

	// returns true if the background was drawn, replacing the rarity one
	public static boolean render(GuiGraphicsExtractor guiGraphics, int x, int y, Slot slot) {
		OptionalInt color = colorFor(slot);
		color.ifPresent(rgb ->
			GuiQuads.fill(guiGraphics, x, y, SLOT_SIZE, SLOT_SIZE, (BACKGROUND_ALPHA << 24) | rgb));
		return color.isPresent();
	}

	// stack to render in the slot: the resource pack draws a rarity layer with the item, which would cover
	// our background, so the highlighted items are rendered without it
	public static ItemStack getDisplayStack(Slot slot) {
		ItemStack stack = slot.getItem();
		if (colorFor(slot).isEmpty() || ItemRarityAnalyzer.analyzeModelData(stack).isEmpty()) {
			return stack;
		}

		CustomModelData modelData = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		List<String> strings = new ArrayList<>(modelData.strings());
		strings.set(0, "");

		ItemStack copy = stack.copy();
		copy.set(DataComponents.CUSTOM_MODEL_DATA,
			new CustomModelData(modelData.floats(), modelData.flags(), strings, modelData.colors()));
		return copy;
	}

	private static OptionalInt colorFor(Slot slot) {
		OptionalInt color = CraftingHighlight.colorFor(slot);
		return color.isPresent() ? color : TrinketSellHighlight.colorFor(slot);
	}
}
