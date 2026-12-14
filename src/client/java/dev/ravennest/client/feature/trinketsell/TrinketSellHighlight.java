package dev.ravennest.client.feature.trinketsell;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.outline.OccludedOutline;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.OptionalInt;

// highlight the trinkets of the player inventory in the sell screens
public final class TrinketSellHighlight {
	// the sell screens have a button with this name, and this last lore line when it is the current one
	private static final String SELL_BUTTON_NAME = "Sell";
	private static final String CURRENT_BUTTON_LINE = "You are here!";

	private TrinketSellHighlight() {
	}

	// the background color of the slot, if it is highlighted
	public static OptionalInt colorFor(Slot slot) {
		// the items of the container are not highlighted
		boolean highlighted = TrinketSellHighlightFeature.isEnabled() && slot.container instanceof Inventory
			&& OccludedOutline.isTrinket(slot.getItem()) && isSellScreenOpen();
		return highlighted
			? OptionalInt.of(RavenNestConfig.HANDLER.instance().trinketSellHighlightColor)
			: OptionalInt.empty();
	}

	private static boolean isSellScreenOpen() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || !(client.player.containerMenu instanceof ChestMenu menu)) {
			return false;
		}

		// the button is in the container, not in the player inventory
		return menu.slots.stream()
			.anyMatch(slot -> !(slot.container instanceof Inventory) && isCurrentSellButton(slot.getItem()));
	}

	private static boolean isCurrentSellButton(ItemStack stack) {
		// endsWith: the name can be prefixed by resource pack characters
		if (!stack.getHoverName().getString().trim().endsWith(SELL_BUTTON_NAME)) {
			return false;
		}

		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null || lore.lines().isEmpty()) {
			return false;
		}

		return lore.lines().get(lore.lines().size() - 1).getString().contains(CURRENT_BUTTON_LINE);
	}
}
