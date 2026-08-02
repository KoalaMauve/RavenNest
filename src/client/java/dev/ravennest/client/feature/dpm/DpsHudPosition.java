package dev.ravennest.client.feature.dpm;

public enum DpsHudPosition {
	UPPER_LEFT("ravennest.config.dps_hud_position.upper_left"),
	CENTER_BELOW_CROSSHAIR("ravennest.config.dps_hud_position.center_below_crosshair");

	private final String nameKey;

	DpsHudPosition(String nameKey) {
		this.nameKey = nameKey;
	}

	public String getNameKey() {
		return nameKey;
	}
}
