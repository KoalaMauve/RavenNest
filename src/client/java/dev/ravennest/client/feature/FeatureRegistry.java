package dev.ravennest.client.feature;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.utils.RavengardUtils;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

// track features states (enable/disable)
public final class FeatureRegistry {
	private static final Map<String, Feature> FEATURES = new LinkedHashMap<>();

	private FeatureRegistry() {
	}

	public static void register(Feature feature) {
		FEATURES.put(feature.getId(), feature);
	}

	public static Collection<Feature> getAll() {
		return FEATURES.values();
	}

	public static boolean isEnabled(Feature feature) {
		return RavenNestConfig.HANDLER.instance().featureStates
			.getOrDefault(feature.getId(), feature.isEnabledByDefault());
	}

	public static boolean isActive(Feature feature) {
		return isEnabled(feature) && RavengardUtils.isInRavengard();
	}

	public static void setEnabled(Feature feature, boolean enabled) {
		boolean wasEnabled = isEnabled(feature);
		RavenNestConfig.HANDLER.instance().featureStates.put(feature.getId(), enabled);

		if (enabled && !wasEnabled) {
			feature.onEnable();
		} else if (!enabled && wasEnabled) {
			feature.onDisable();
		}
	}

	// apply persisted feature state (from config/default features)
	public static void applyInitialStates() {
		for (Feature feature : FEATURES.values()) {
			if (isEnabled(feature)) {
				feature.onEnable();
			}
		}
	}
}
