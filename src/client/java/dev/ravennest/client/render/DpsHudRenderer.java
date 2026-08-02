package dev.ravennest.client.render;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.dpm.DamageTrackerFeature;
import dev.ravennest.client.feature.dpm.DpsHudPosition;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

// display the current DPS on the HUD, either in the top-left corner or centered below the crosshair
public final class DpsHudRenderer {
	private static final int MARGIN_X = 4;
	private static final int MARGIN_Y = 4;
	// below the crosshair (7px) and the attack indicator sprite (16px) drawn under it
	private static final int CROSSHAIR_OFFSET_Y = 30;
	private static final int TEXT_ALPHA_MASK = 0xFF000000;

	private DpsHudRenderer() {
	}

	public static void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
		if (!FeatureRegistry.isEnabled(DamageTrackerFeature.INSTANCE)) return;

		Minecraft client = Minecraft.getInstance();
		double dps = DamageTrackerFeature.getCurrentDps();

		Component text = Component.literal(String.format("DPS: %.1f", dps))
			.withStyle(ChatFormatting.RED, ChatFormatting.BOLD);

		int color = TEXT_ALPHA_MASK | 0xFFFFFF;
		DpsHudPosition position = RavenNestConfig.HANDLER.instance().dpsHudPosition;

		if (position == DpsHudPosition.CENTER_BELOW_CROSSHAIR) {
			int x = guiGraphics.guiWidth() / 2;
			int y = guiGraphics.guiHeight() / 2 + CROSSHAIR_OFFSET_Y;
			guiGraphics.centeredText(client.font, text, x, y, color);
		} else {
			guiGraphics.text(client.font, text, MARGIN_X, MARGIN_Y, color, true);
		}
	}
}
