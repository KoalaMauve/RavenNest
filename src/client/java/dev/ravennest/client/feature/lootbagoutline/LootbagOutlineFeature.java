package dev.ravennest.client.feature.lootbagoutline;

import dev.ravennest.client.feature.Feature;

// toggle the outline of lootbags
public final class LootbagOutlineFeature implements Feature {
	public static final LootbagOutlineFeature INSTANCE = new LootbagOutlineFeature();

	private LootbagOutlineFeature() {
	}

	@Override
	public String getId() {
		return "lootbag_outline";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.lootbag_outline";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
