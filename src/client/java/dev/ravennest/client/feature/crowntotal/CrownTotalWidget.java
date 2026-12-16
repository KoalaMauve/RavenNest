package dev.ravennest.client.feature.crowntotal;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.hud.HudEditorScreen;
import dev.ravennest.client.hud.KeyedHudWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class CrownTotalWidget implements KeyedHudWidget {
	@Override
	public String id() {
		return "crown_total";
	}

	// hidden without crowns, except in the editor to be able to place it
	@Override
	public boolean isVisible() {
		CrownTotalFeature feature = CrownTotalFeature.INSTANCE;
		return FeatureRegistry.isEnabled(feature)
			&& (feature.hasCrowns() || Minecraft.getInstance().gui.screen() instanceof HudEditorScreen);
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
		return CrownTotalFeature.INSTANCE.getText(RavenNestConfig.HANDLER.instance().crownTotalColor);
	}
}
