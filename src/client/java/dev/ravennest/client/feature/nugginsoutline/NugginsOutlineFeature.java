package dev.ravennest.client.feature.nugginsoutline;

import dev.ravennest.client.feature.Feature;

// toggle the outline of nuggins (small goblins)
public final class NugginsOutlineFeature implements Feature {
	public static final NugginsOutlineFeature INSTANCE = new NugginsOutlineFeature();

	private NugginsOutlineFeature() {
	}

	@Override
	public String getId() {
		return "nuggins_outline";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.nuggins_outline";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
