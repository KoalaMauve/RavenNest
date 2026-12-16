package dev.ravennest.client.feature.bowcharge;

import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.hud.HudEditorScreen;
import dev.ravennest.client.hud.HudPlacement;
import dev.ravennest.client.hud.KeyedHudWidget;
import dev.ravennest.client.render.GuiQuads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Items;

// "<icon>---" : a bar filling up while the bow is drawn, red once fully drawn
public final class BowChargeWidget implements KeyedHudWidget {
	// the ranged damage icon of the server resource pack, 7x7
	private static final Component ICON = Component.literal("").withStyle(Style.EMPTY.withFont(
		new FontDescription.Resource(Identifier.fromNamespaceAndPath("hypixel_ravengard", "ravengard"))));
	private static final int ICON_SIZE = 7;

	// the bar starts after the icon, level with its middle
	private static final int BAR_X = ICON_SIZE + 4;
	private static final int BAR_Y = ICON_SIZE / 2;
	private static final int BAR_WIDTH = 30;
	private static final int BAR_HEIGHT = 1;

	// the vanilla attack indicator ends 13 pixels below the center of the screen
	private static final int DEFAULT_OFFSET_Y = 15;

	private static final int BACKGROUND_COLOR = 0xFF808080;
	private static final int CHARGE_COLOR = 0xFFFFFFFF;
	private static final int FULL_COLOR = 0xFFFF5555;

	@Override
	public String id() {
		return "bow_charge";
	}

	// just below the attack indicator. The placement is a fraction of the free space, computed for the current
	// screen height
	@Override
	public HudPlacement defaultPlacement() {
		int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
		float y = (screenHeight / 2 + DEFAULT_OFFSET_Y) / (float) (screenHeight - ICON_SIZE);
		return new HudPlacement(0.5F, y);
	}

	// only with a bow in hand, except in the editor to be able to place it
	@Override
	public boolean isVisible() {
		if (!FeatureRegistry.isEnabled(BowChargeFeature.INSTANCE)) {
			return false;
		}
		Minecraft client = Minecraft.getInstance();
		return client.gui.screen() instanceof HudEditorScreen
			|| client.player != null && client.player.isHolding(Items.BOW);
	}

	@Override
	public int width(Font font) {
		return BAR_X + BAR_WIDTH;
	}

	@Override
	public int height(Font font) {
		return ICON_SIZE;
	}

	@Override
	public void render(GuiGraphicsExtractor guiGraphics, Font font) {
		float charge = charge(Minecraft.getInstance().player);
		boolean full = charge >= 1;

		guiGraphics.text(font, ICON, 0, 0, full ? FULL_COLOR : CHARGE_COLOR, true);
		GuiQuads.fill(guiGraphics, BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT, full ? FULL_COLOR : BACKGROUND_COLOR);

		int filled = Math.round(BAR_WIDTH * charge);
		if (!full && filled > 0) {
			GuiQuads.fill(guiGraphics, BAR_X, BAR_Y, filled, BAR_HEIGHT, CHARGE_COLOR);
		}
	}

	// from 0 (not drawn) to 1 (fully drawn)
	private static float charge(LocalPlayer player) {
		if (player == null || !player.isUsingItem() || !player.getUseItem().is(Items.BOW)) {
			return 0;
		}
		return Math.min(1.0F, (float) player.getTicksUsingItem() / BowItem.MAX_DRAW_DURATION);
	}
}
