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
	private static final long BLINK_FROM_NANOS = 2_000_000_000L;
	private static final long BLINK_HALF_PERIOD_NANOS = 250_000_000L;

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
		if (!isBlinkedOff()) {
			guiGraphics.text(font, text(), 0, 0, 0xFFFFFFFF, true);
		}
	}

	// blinks at the end of an ability buff. Only the drawing is skipped, the size stays the same
	private static boolean isBlinkedOff() {
		DefenseBuff.Active buff = DefenseBuff.current();
		return buff != null && buff.remainingNanos() < BLINK_FROM_NANOS
			&& (buff.remainingNanos() / BLINK_HALF_PERIOD_NANOS) % 2 == 0;
	}

	private static Component text() {
		return DefenseTotalFeature.INSTANCE.getText(RavenNestConfig.HANDLER.instance().defenseTotalColor);
	}
}
