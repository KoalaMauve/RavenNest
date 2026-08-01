package dev.ravennest.client.feature.rarity;

import dev.ravennest.client.feature.Feature;

// toggle item rarity background
public final class ItemRarityFeature implements Feature {
	public static final ItemRarityFeature INSTANCE = new ItemRarityFeature();

	private ItemRarityFeature() {
	}

	@Override
	public String getId() {
		return "item_rarity_background";
	}

	@Override
	public String getDisplayName() {
		return "Item Rarity Background";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
