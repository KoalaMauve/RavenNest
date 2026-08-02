package dev.ravennest.client.feature;

// Features that can be enabled/disabled with the config
public interface Feature {
	// Unique Id used as the config key
	String getId();

	// Translation key used in the config screen
	String getNameKey();

	// Translation key used for the config description
	default String getDescriptionKey() {
		return getNameKey() + ".description";
	}

	default boolean isEnabledByDefault() {
		return true;
	}

	// Called when: user enables the feature, or when the mod is loaded and the feature is enabled
	void onEnable();

	// Called when: user disables the feature
	void onDisable();
}
