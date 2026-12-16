package dev.ravennest.client.feature.defense;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.hud.HudEditorScreen;
import dev.ravennest.client.hud.KeyedHudWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class DefenseTotalWidget implements KeyedHudWidget {
	@Override
	public String id() {
		return "defense_total";
	}

	// hidden without defense, except in the editor to be able to place it
	@Override
	public boolean isVisible() {
		DefenseTotalFeature feature = DefenseTotalFeature.INSTANCE;
		return FeatureRegistry.isEnabled(feature)
			&& (feature.hasDefense() || Minecraft.getInstance().gui.screen() instanceof HudEditorScreen);
	}

	@Override
	public int width(Font font) {
		return font.width(text());
	}

	@Override
	public int height(Font font) {
		return font.lineHeight;
	}

	@Override
	public void render(GuiGraphicsExtractor guiGraphics, Font font) {
		guiGraphics.text(font, text(), 0, 0, 0xFFFFFFFF, true);
	}

	private static Component text() {
		return DefenseTotalFeature.INSTANCE.getText(RavenNestConfig.HANDLER.instance().defenseTotalColor);
	}
}
