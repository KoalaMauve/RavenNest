package dev.ravennest.client.feature.trinketoutline;

import dev.ravennest.client.feature.Feature;

// toggle the outline of trinkets on the ground
public final class TrinketOutlineFeature implements Feature {
	public static final TrinketOutlineFeature INSTANCE = new TrinketOutlineFeature();

	private TrinketOutlineFeature() {
	}

	@Override
	public String getId() {
		return "trinket_outline";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.trinket_outline";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
