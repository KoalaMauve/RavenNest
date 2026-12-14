package dev.ravennest.client.feature.sellprice;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.rarity.ItemRarityAnalyzer;
import dev.ravennest.client.render.SlotTextRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ItemSellPriceRenderer {
	private ItemSellPriceRenderer() {
	}

	public static void renderDecorations(GuiGraphicsExtractor guiGraphics, Font font, ItemStack stack, int x, int y, String fallbackText) {
		if (stack.isEmpty() || !FeatureRegistry.isEnabled(ItemSellPriceFeature.INSTANCE) || isBlockedContainerOpen()) {
			guiGraphics.itemDecorations(font, stack, x, y, fallbackText);
			return;
		}

		// only real items have a rarity, menu buttons (ex: sell button) also have a price in their lore
		String price = ItemRarityAnalyzer.analyze(stack)
			.flatMap(rarity -> ItemSellPriceAnalyzer.analyze(stack))
			.orElse(null);
		SlotTextRenderer.renderTopRight(guiGraphics, font, stack, x, y, fallbackText, price, ItemSellPriceFeature.getTextColor());
	}

	private static boolean isBlockedContainerOpen() {
		String containerTitle = currentContainerTitle();
		if (containerTitle == null) {
			return false;
		}

		RavenNestConfig config = RavenNestConfig.HANDLER.instance();
		if (containsTitle(config.itemSellPriceContainerBlacklist, containerTitle)) {
			return true;
		}

		return config.itemSellPriceDisableInShops
			&& containsTitle(config.itemSellPriceShopContainerNames, containerTitle);
	}

	private static String currentContainerTitle() {
		Minecraft client = Minecraft.getInstance();
		if (client.gui == null) {
			return null;
		}

		Screen screen = client.gui.screen();
		if (screen == null) {
			return null;
		}

		return screen.getTitle().getString().trim();
	}

	private static boolean containsTitle(List<String> titles, String title) {
		if (titles == null || titles.isEmpty()) {
			return false;
		}

		String normalizedTitle = title.trim();
		for (String candidate : titles) {
			if (candidate == null) {
				continue;
			}

			String normalizedCandidate = candidate.trim();
			if (normalizedCandidate.isEmpty()) {
				continue;
			}

			if (normalizedTitle.toLowerCase().endsWith(normalizedCandidate.toLowerCase())) {
				return true;
			}
		}

		return false;
	}
}