package dev.ravennest.client.hud;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

// An element of the HUD that the player can move and resize
public interface HudWidget {
	default boolean isVisible() {
		return true;
	}

	// saved position and scale, modified by the editor
	HudPlacement placement();

	void resetPlacement();

	// size at scale 1
	int width(Font font);

	int height(Font font);

	// draw from (0, 0): HudManager applies the position and the scale
	void render(GuiGraphicsExtractor guiGraphics, Font font);
}
