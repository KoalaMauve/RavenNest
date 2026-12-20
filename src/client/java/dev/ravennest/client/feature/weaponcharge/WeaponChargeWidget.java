package dev.ravennest.client.feature.weaponcharge;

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

// "<icon>---" : the charge of the held weapon, filling up
public final class WeaponChargeWidget implements KeyedHudWidget {
	// icons of the server resource pack, 7x7: ranged damage for the bow, another one for the recharge
	private static final Component BOW_ICON = icon("\uE230");
	private static final Component RECHARGE_ICON = icon("\uE232");
	private static final int ICON_SIZE = 7;

	// the bar starts after the icon, level with its middle
	private static final int BAR_X = ICON_SIZE + 4;
	private static final int BAR_Y = ICON_SIZE / 2;
	private static final int BAR_WIDTH = 30;
	private static final int BAR_HEIGHT = 1;

	// where the vanilla attack indicator is, below the center of the screen
	private static final int DEFAULT_OFFSET_Y = 9;

	private static final int GRAY = 0xFF808080;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int RED = 0xFFFF5555;

	// what to draw, whatever the weapon: progress goes from 0 to 1, fillColor covers this part of the bar
	private record Charge(Component icon, float progress, int iconColor, int barColor, int fillColor) {
	}

	@Override
	public String id() {
		return "bow_charge";
	}

	// in place of the attack indicator, hidden while holding a weapon using the bar. The placement is a fraction of the free space, computed for the current
	// screen height
	@Override
	public HudPlacement defaultPlacement() {
		int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
		float y = (screenHeight / 2 + DEFAULT_OFFSET_Y) / (float) (screenHeight - ICON_SIZE);
		return new HudPlacement(0.5F, y);
	}

	// only with a bow, staff, orb or tome in hand, except in the editor to be able to place it
	@Override
	public boolean isVisible() {
		if (Minecraft.getInstance().gui.screen() instanceof HudEditorScreen) {
			return FeatureRegistry.isEnabled(BowChargeFeature.INSTANCE)
				|| FeatureRegistry.isEnabled(MagicReloadFeature.INSTANCE);
		}
		return isInUse();
	}

	// whether the bar replaces the attack indicator
	public static boolean isInUse() {
		return BowChargeFeature.INSTANCE.isHoldingBow() || MagicReloadFeature.INSTANCE.isHoldingMagicWeapon();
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
		Charge charge = currentCharge(Minecraft.getInstance().player);

		guiGraphics.text(font, charge.icon(), 0, 0, charge.iconColor(), true);
		GuiQuads.fill(guiGraphics, BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT, charge.barColor());

		int filled = Math.round(BAR_WIDTH * charge.progress());
		if (filled > 0) {
			GuiQuads.fill(guiGraphics, BAR_X, BAR_Y, filled, BAR_HEIGHT, charge.fillColor());
		}
	}

	// the player is null when the editor is open outside of a world
	private static Charge currentCharge(LocalPlayer player) {
		boolean bow = FeatureRegistry.isEnabled(BowChargeFeature.INSTANCE);
		boolean magic = FeatureRegistry.isEnabled(MagicReloadFeature.INSTANCE);

		if (player != null) {
			// a bow being drawn comes before the orb of the other hand
			if (bow && player.isUsingItem() && player.getUseItem().is(Items.BOW)) {
				return bowCharge(Math.min(1.0F, (float) player.getTicksUsingItem() / BowItem.MAX_DRAW_DURATION));
			}
			if (magic && !WeaponRecharge.heldWeapon(player).isEmpty()) {
				return recharge(WeaponRecharge.progress());
			}
		}
		// a bow at rest, or the preview of the editor
		return bow ? bowCharge(0) : recharge(1);
	}

	// white while drawing, all red once fully drawn
	private static Charge bowCharge(float progress) {
		return progress >= 1
			? new Charge(BOW_ICON, progress, RED, RED, RED)
			: new Charge(BOW_ICON, progress, WHITE, GRAY, WHITE);
	}

	// red while recharging, all white once ready
	private static Charge recharge(float progress) {
		return progress >= 1
			? new Charge(RECHARGE_ICON, progress, WHITE, WHITE, WHITE)
			: new Charge(RECHARGE_ICON, progress, RED, RED, WHITE);
	}

	private static Component icon(String glyph) {
		return Component.literal(glyph).withStyle(Style.EMPTY.withFont(
			new FontDescription.Resource(Identifier.fromNamespaceAndPath("hypixel_ravengard", "ravengard"))));
	}
}
