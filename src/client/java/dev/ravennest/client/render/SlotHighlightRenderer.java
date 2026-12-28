package dev.ravennest.client.render;

import dev.ravennest.client.feature.crafting.CraftingHighlight;
import dev.ravennest.client.feature.trinketsell.TrinketSellHighlight;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

// draw the background of the slots highlighted by a feature
public final class SlotHighlightRenderer {
	private static final int SLOT_SIZE = 16;
	private static final int BACKGROUND_ALPHA = 0xE0;

	// first model data string of the items on which the resource pack draws a rarity layer
	private static final Set<String> RARITIES = Set.of("COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC");

	private SlotHighlightRenderer() {
	}

	public static void render(GuiGraphicsExtractor guiGraphics, int x, int y, Slot slot) {
		OptionalInt color = colorFor(slot);
		color.ifPresent(rgb ->
			GuiQuads.fill(guiGraphics, x, y, SLOT_SIZE, SLOT_SIZE, (BACKGROUND_ALPHA << 24) | rgb));
	}

	// stack to render in the slot: the resource pack draws a rarity layer with the item, which would cover
	// our background, so the highlighted items are rendered without it
	public static ItemStack getDisplayStack(Slot slot) {
		ItemStack stack = slot.getItem();
		CustomModelData modelData = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		if (colorFor(slot).isEmpty() || modelData == null || !hasRarityLayer(modelData)) {
			return stack;
		}

		List<String> strings = new ArrayList<>(modelData.strings());
		strings.set(0, "");

		ItemStack copy = stack.copy();
		copy.set(DataComponents.CUSTOM_MODEL_DATA,
			new CustomModelData(modelData.floats(), modelData.flags(), strings, modelData.colors()));
		return copy;
	}

	private static boolean hasRarityLayer(CustomModelData modelData) {
		String rarity = modelData.getString(0);
		// Set.of does not accept null
		return rarity != null && RARITIES.contains(rarity);
	}

	private static OptionalInt colorFor(Slot slot) {
		OptionalInt color = CraftingHighlight.colorFor(slot);
		return color.isPresent() ? color : TrinketSellHighlight.colorFor(slot);
	}
}
