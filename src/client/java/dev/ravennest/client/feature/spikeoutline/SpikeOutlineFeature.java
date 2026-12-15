package dev.ravennest.client.feature.spikeoutline;

import dev.ravennest.client.feature.Feature;

// toggle the outline of the bone spikes of the skeleton warrior
public final class SpikeOutlineFeature implements Feature {
	public static final SpikeOutlineFeature INSTANCE = new SpikeOutlineFeature();

	private SpikeOutlineFeature() {
	}

	@Override
	public String getId() {
		return "spike_outline";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.spike_outline";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
