package dev.ravennest.client.feature.rarity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;

// determine item rarity from the item id (rarity is the first string)
// if item no longer contain the rarity in the future, use lore unicode character linked to the rarity
public final class ItemRarityAnalyzer {
	private ItemRarityAnalyzer() {
	}

	public static Optional<ItemRarity> analyze(ItemStack stack) {
		if (stack.isEmpty()) {
			return Optional.empty();
		}

		CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
		if (customData == null) {
			return Optional.empty();
		}

		return customData.copyTag().getString("id")
			.map(id -> id.split("_", 2)[0])
			.flatMap(ItemRarity::byId);
	}
}
