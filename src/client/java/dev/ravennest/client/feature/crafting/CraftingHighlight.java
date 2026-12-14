package dev.ravennest.client.feature.crafting;

import dev.ravennest.client.config.RavenNestConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.OptionalInt;

// highlight the recipes that can't be crafted, in the crafting menu
public final class CraftingHighlight {
	private static final String CONTAINER_TITLE = "Crafting";
	// last lore line of the recipes that can't be crafted
	private static final String NOT_CRAFTABLE_LINE = "Not enough materials!";

	private CraftingHighlight() {
	}

	// the background color of the slot, if it is highlighted
	public static OptionalInt colorFor(Slot slot) {
		// the player inventory keeps its rarity background
		boolean highlighted = CraftingHighlightFeature.isEnabled() && !(slot.container instanceof Inventory)
			&& isNotCraftable(slot.getItem()) && isCraftingMenuOpen();
		return highlighted
			? OptionalInt.of(RavenNestConfig.HANDLER.instance().craftingNotCraftableColor)
			: OptionalInt.empty();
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
