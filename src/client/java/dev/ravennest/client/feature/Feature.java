package dev.ravennest.client.feature;

// Features that can be enabled/disabled with the config
public interface Feature {
	// Unique Id used as the config key
	String getId();

	// Name shown in YACL config screen
	String getDisplayName();

	default boolean isEnabledByDefault() {
		return true;
	}

	// Called when: user enables the feature, or when the mod is loaded and the feature is enabled
	void onEnable();

	// Called when: user disables the feature
	void onDisable();
}
