package dev.ravennest.client.feature.mimicoutline;

import dev.ravennest.client.feature.Feature;

// toggle the outline of bottle mimics
public final class MimicOutlineFeature implements Feature {
	public static final MimicOutlineFeature INSTANCE = new MimicOutlineFeature();

	private MimicOutlineFeature() {
	}

	@Override
	public String getId() {
		return "mimic_outline";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.mimic_outline";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
