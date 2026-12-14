package dev.ravennest.client.feature.crafting;

import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;

// toggle the not craftable background in the crafting menu
public final class CraftingHighlightFeature implements Feature {
	public static final CraftingHighlightFeature INSTANCE = new CraftingHighlightFeature();

	private CraftingHighlightFeature() {
	}

	@Override
	public String getId() {
		return "crafting_highlight";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.crafting_highlight";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}

	public static boolean isEnabled() {
		return FeatureRegistry.isEnabled(INSTANCE);
	}
}
