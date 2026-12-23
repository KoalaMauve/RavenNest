package dev.ravennest.client.feature.hideeffects;

import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;

// hides the player's potion effects from the HUD, the inventory and Lunar Client's potion effects mod
public final class HideEffectsFeature implements Feature {
	public static final HideEffectsFeature INSTANCE = new HideEffectsFeature();

	private HideEffectsFeature() {
	}

	@Override
	public String getId() {
		return "hide_potion_effects";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.hide_potion_effects";
	}

	public boolean shouldHide() {
		return FeatureRegistry.isActive(this);
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
