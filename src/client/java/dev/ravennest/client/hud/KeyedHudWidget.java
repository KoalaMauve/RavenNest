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

	// the default one is not saved, so that it follows the size of the screen
	@Override
	default HudPlacement placement() {
		HudPlacement saved = RavenNestConfig.HANDLER.instance().hudPlacements.get(id());
		return saved != null ? saved : defaultPlacement();
	}

	@Override
	default void savePlacement(HudPlacement placement) {
		RavenNestConfig.HANDLER.instance().hudPlacements.put(id(), placement);
	}

	@Override
	default void resetPlacement() {
		RavenNestConfig.HANDLER.instance().hudPlacements.remove(id());
	}
}
