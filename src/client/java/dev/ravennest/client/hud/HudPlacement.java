package dev.ravennest.client.hud;

// Position and scale of a HUD element. The position is a fraction (0 to 1) of the space left free by
// the element, so that it stays on screen when the window size or the GUI scale changes.
public class HudPlacement {
	public static final float MIN_SCALE = 0.5F;
	public static final float MAX_SCALE = 4.0F;

	public float x;
	public float y;
	public float scale = 1.0F;

	// for Gson
	public HudPlacement() {
	}

	public HudPlacement(float x, float y) {
		this.x = x;
		this.y = y;
	}
}
