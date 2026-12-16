package dev.ravennest.client.hud;

import dev.ravennest.client.config.RavenNestConfig;

// a widget whose placement is saved under a fixed id
public interface KeyedHudWidget extends HudWidget {
	// unique and stable: changing it loses the saved placement
	String id();

	// a new object on each call, the editor modifies it
	default HudPlacement defaultPlacement() {
		return HudManager.stackedPlacement(this);
	}

	@Override
	default HudPlacement placement() {
		return RavenNestConfig.HANDLER.instance().hudPlacements
			.computeIfAbsent(id(), key -> defaultPlacement());
	}

	@Override
	default void resetPlacement() {
		RavenNestConfig.HANDLER.instance().hudPlacements.remove(id());
	}
}
