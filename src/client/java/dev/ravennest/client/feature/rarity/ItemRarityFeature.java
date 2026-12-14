package dev.ravennest.client.feature.rarity;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;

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
	public String getNameKey() {
		return "ravennest.feature.item_rarity_background";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}

	public static boolean isHotbarEnabled() {
		return FeatureRegistry.isEnabled(INSTANCE)
			&& RavenNestConfig.HANDLER.instance().itemRarityHotbarEnabled;
	}

	public static boolean isInventoryEnabled() {
		return FeatureRegistry.isEnabled(INSTANCE)
			&& RavenNestConfig.HANDLER.instance().itemRarityInventoryEnabled;
	}
}
