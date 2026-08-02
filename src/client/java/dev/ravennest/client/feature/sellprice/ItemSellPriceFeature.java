package dev.ravennest.client.feature.sellprice;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.Feature;

public final class ItemSellPriceFeature implements Feature {
	public static final ItemSellPriceFeature INSTANCE = new ItemSellPriceFeature();
	private static final int TEXT_ALPHA_MASK = 0xFF000000;

	private ItemSellPriceFeature() {
	}

	@Override
	public String getId() {
		return "item_sell_price_overlay";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.item_sell_price_overlay";
	}

	@Override
	public boolean isEnabledByDefault() {
		return false;
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}

	public static int getTextColor() {
		return TEXT_ALPHA_MASK | RavenNestConfig.HANDLER.instance().itemSellPriceColor;
	}
}