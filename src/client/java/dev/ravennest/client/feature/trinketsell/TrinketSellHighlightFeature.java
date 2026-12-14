package dev.ravennest.client.feature.trinketsell;

import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;

// toggle the trinket background in the sell screens
public final class TrinketSellHighlightFeature implements Feature {
	public static final TrinketSellHighlightFeature INSTANCE = new TrinketSellHighlightFeature();

	private TrinketSellHighlightFeature() {
	}

	@Override
	public String getId() {
		return "trinket_sell_highlight";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.trinket_sell_highlight";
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
