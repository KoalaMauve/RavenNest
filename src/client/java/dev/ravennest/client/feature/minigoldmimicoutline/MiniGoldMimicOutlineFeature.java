package dev.ravennest.client.feature.minigoldmimicoutline;

import dev.ravennest.client.feature.Feature;

// toggle the outline of mini gold mimics
public final class MiniGoldMimicOutlineFeature implements Feature {
	public static final MiniGoldMimicOutlineFeature INSTANCE = new MiniGoldMimicOutlineFeature();

	private MiniGoldMimicOutlineFeature() {
	}

	@Override
	public String getId() {
		return "mini_gold_mimic_outline";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.mini_gold_mimic_outline";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
