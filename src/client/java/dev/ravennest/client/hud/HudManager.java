package dev.ravennest.client.hud;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.ravennest.client.RavenNestClient;
import dev.ravennest.client.location.RavengardDetector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

// Draws the HUD elements and computes where they are
public final class HudManager {
	private static final List<HudWidget> WIDGETS = new ArrayList<>();
	private static final Set<HudWidget> BROKEN = new HashSet<>();

	private HudManager() {
	}

	// area covered by an element on the screen
	public record Bounds(int x, int y, int width, int height) {
		public boolean contains(double pointX, double pointY) {
			return pointX >= x && pointX < x + width && pointY >= y && pointY < y + height;
		}
	}

	public static void init() {
		HudHooks.addLast(RavenNestClient.id("hud"), HudManager::renderInGame);
	}

	public static void register(HudWidget widget) {
		WIDGETS.add(widget);
	}

	// against the right edge, one below the other in the order of registration, with a gap of one element
	// height. The first two are centered vertically
	static HudPlacement stackedPlacement(HudWidget widget) {
		Minecraft client = Minecraft.getInstance();
		int screenHeight = client.getWindow().getGuiScaledHeight();
		int height = widget.height(client.font);
		int y = (screenHeight - 3 * height) / 2 + 2 * height * Math.max(0, WIDGETS.indexOf(widget));
		return new HudPlacement(1.0F, y / (float) (screenHeight - height));
	}

	// every visible element, the last one is drawn on top
	public static List<HudWidget> enabledWidgets() {
		List<HudWidget> widgets = new ArrayList<>();

		for (HudWidget widget : WIDGETS) {
			if (!BROKEN.contains(widget)) {
				safely(widget, () -> {
					if (widget.isVisible()) {
						widgets.add(widget);
					}
				});
			}
		}
		return widgets;
	}

	// a failing widget is logged once, then hidden until the game restarts
	static void safely(HudWidget widget, Runnable action) {
		try {
			action.run();
		} catch (Exception e) {
			BROKEN.add(widget);
			RavenNestClient.LOGGER.error("HUD widget {} disabled", widget.getClass().getName(), e);
		}
	}

	public static Bounds bounds(HudWidget widget, Font font, int screenWidth, int screenHeight) {
		HudPlacement placement = widget.placement();
		int width = Math.round(widget.width(font) * placement.scale);
		int height = Math.round(widget.height(font) * placement.scale);
		int x = Math.round(placement.x * Math.max(0, screenWidth - width));
		int y = Math.round(placement.y * Math.max(0, screenHeight - height));
		return new Bounds(x, y, width, height);
	}

	static void draw(GuiGraphicsExtractor guiGraphics, Font font, HudWidget widget, Bounds bounds) {
		float scale = widget.placement().scale;

		Matrix3x2fStack pose = guiGraphics.pose();
		pose.pushMatrix();
		try {
			pose.translate(bounds.x(), bounds.y());
			pose.scale(scale, scale);
			widget.render(guiGraphics, font);
		} finally {
			pose.popMatrix();
		}
	}

	private static void renderInGame(GuiGraphicsExtractor guiGraphics) {
		Minecraft client = Minecraft.getInstance();
		// only in Ravengard, hidden with F1, and the editor draws the elements itself
		if (!RavengardDetector.isInRavengard() || client.gui.hud.isHidden() || client.gui.screen() instanceof HudEditorScreen) {
			return;
		}

		for (HudWidget widget : enabledWidgets()) {
			safely(widget, () -> draw(guiGraphics, client.font, widget,
				bounds(widget, client.font, guiGraphics.guiWidth(), guiGraphics.guiHeight())));
		}
	}
}
