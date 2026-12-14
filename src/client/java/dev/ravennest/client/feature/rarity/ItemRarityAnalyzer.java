package dev.ravennest.client.feature.rarity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;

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

	// rarity used by the resource pack to draw its own rarity layer, some menu items only have this one
	public static Optional<ItemRarity> analyzeModelData(ItemStack stack) {
		CustomModelData modelData = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		if (modelData == null) {
			return Optional.empty();
		}

		return Optional.ofNullable(modelData.getString(0)).flatMap(ItemRarity::byId);
	}
}
