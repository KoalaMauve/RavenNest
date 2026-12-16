package dev.ravennest.client.feature.bowcharge;

import dev.ravennest.client.feature.Feature;

// charge of the held bow, drawn by BowChargeWidget
public final class BowChargeFeature implements Feature {
	public static final BowChargeFeature INSTANCE = new BowChargeFeature();

	private BowChargeFeature() {
	}

	@Override
	public String getId() {
		return "bow_charge";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.bow_charge";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
