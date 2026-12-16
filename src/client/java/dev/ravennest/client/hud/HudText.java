package dev.ravennest.client.hud;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.function.Supplier;

// a text of the HUD, defined by the mod
public record HudText(String id, Supplier<String> content) implements KeyedHudWidget {
	@Override
	public boolean isVisible() {
		return true;
	}

	@Override
	public int width(Font font) {
		return Math.max(8, font.width(content.get()));
	}

	@Override
	public int height(Font font) {
		return font.lineHeight;
	}

	@Override
	public void render(GuiGraphicsExtractor guiGraphics, Font font) {
		guiGraphics.text(font, content.get(), 0, 0, 0xFFFFFFFF, true);
	}
}
