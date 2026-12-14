package dev.ravennest.client.feature.crafting;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.rarity.ItemRarityAnalyzer;
import dev.ravennest.client.render.GuiQuads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;

// replace the rarity background of the recipes that can't be crafted, in the crafting menu
public final class CraftingBackgroundRenderer {
	private static final String CONTAINER_TITLE = "Crafting";
	// last lore line of the recipes that can't be crafted
	private static final String NOT_CRAFTABLE_LINE = "Not enough materials!";
	private static final int SLOT_SIZE = 16;
	private static final int BACKGROUND_ALPHA = 0xE0;

	private CraftingBackgroundRenderer() {
	}

	// returns true if the background was drawn, replacing the rarity one
	public static boolean render(GuiGraphicsExtractor guiGraphics, int x, int y, Slot slot) {
		if (!isHighlighted(slot)) {
			return false;
		}

		int color = (BACKGROUND_ALPHA << 24) | RavenNestConfig.HANDLER.instance().craftingNotCraftableColor;
		GuiQuads.fill(guiGraphics, x, y, SLOT_SIZE, SLOT_SIZE, color);
		return true;
	}

	// stack to render in the slot: the resource pack draws a rarity layer with the item, which would cover
	// our background, so the highlighted items are rendered without it
	public static ItemStack getDisplayStack(Slot slot) {
		ItemStack stack = slot.getItem();
		if (!isHighlighted(slot) || ItemRarityAnalyzer.analyzeModelData(stack).isEmpty()) {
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

	private static boolean isHighlighted(Slot slot) {
		// the player inventory keeps its rarity background
		return CraftingHighlightFeature.isEnabled() && !(slot.container instanceof Inventory)
			&& isNotCraftable(slot.getItem()) && isCraftingMenuOpen();
	}

	private static boolean isNotCraftable(ItemStack stack) {
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null || lore.lines().isEmpty()) {
			return false;
		}

		return lore.lines().get(lore.lines().size() - 1).getString().contains(NOT_CRAFTABLE_LINE);
	}

	private static boolean isCraftingMenuOpen() {
		Minecraft client = Minecraft.getInstance();
		// the vanilla inventory screen is also named "Crafting", but it isn't a chest menu
		if (client.player == null || !(client.player.containerMenu instanceof ChestMenu)) {
			return false;
		}

		Screen screen = client.gui.screen();
		// endsWith: the title can be prefixed by resource pack characters
		return screen != null && screen.getTitle().getString().trim().endsWith(CONTAINER_TITLE);
	}
}
