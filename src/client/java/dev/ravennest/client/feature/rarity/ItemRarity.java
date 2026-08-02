package dev.ravennest.client.feature.rarity;

import dev.ravennest.client.config.RavenNestConfig;

import java.util.Optional;

// Items rarities, colors matching the lore rarity background
public enum ItemRarity {
	COMMON(0x404752),
	UNCOMMON(0x1F9324),
	RARE(0x2D74DE),
	EPIC(0x7B48D3),
	LEGENDARY(0xCA7225),
	MYTHIC(0xC74EBD);

	private final int defaultRgb;

	ItemRarity(int defaultRgb) {
		this.defaultRgb = defaultRgb;
	}

	public int getRgb() {
		RavenNestConfig config = RavenNestConfig.HANDLER.instance();

		return switch (this) {
			case COMMON -> config.itemRarityCommonColor;
			case UNCOMMON -> config.itemRarityUncommonColor;
			case RARE -> config.itemRarityRareColor;
			case EPIC -> config.itemRarityEpicColor;
			case LEGENDARY -> config.itemRarityLegendaryColor;
			case MYTHIC -> config.itemRarityMythicColor;
		};
	}

	public int getDefaultRgb() {
		return defaultRgb;
	}

	public int getArgb(int alpha) {
		return (alpha << 24) | getRgb();
	}

	public String getNameKey() {
		return "ravennest.config.item_rarity.color." + name().toLowerCase();
	}

	public static Optional<ItemRarity> byId(String id) {
		try {
			return Optional.of(valueOf(id));
		} catch (IllegalArgumentException e) {
			return Optional.empty();
		}
	}
}
