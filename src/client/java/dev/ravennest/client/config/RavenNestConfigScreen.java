package dev.ravennest.client.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionEventListener;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.rarity.ItemRarity;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import dev.ravennest.client.feature.sellprice.ItemSellPriceFeature;
import dev.ravennest.client.feature.trinketoutline.TrinketOutlineFeature;
import dev.ravennest.client.debug.DebugEntryHelper;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public final class RavenNestConfigScreen {
	private RavenNestConfigScreen() {
	}

	public static Screen create(Screen parent) {
		ConfigCategory.Builder category = ConfigCategory.createBuilder()
			.name(Component.translatable("ravennest.config.category.general"));

		OptionGroup.Builder features = OptionGroup.createBuilder()
			.name(Component.translatable("ravennest.config.group.features"));
		boolean hasGeneralFeatures = false;

		if (FeatureRegistry.getAll().isEmpty()) {
			category.option(LabelOption.create(Component.translatable("ravennest.config.no_features")));
		}

		for (Feature feature : FeatureRegistry.getAll()) {
			if (feature == ItemRarityFeature.INSTANCE) {
				Option<Boolean> itemRarityOption = Option.<Boolean>createBuilder()
					.name(Component.translatable(feature.getNameKey()))
					.description(OptionDescription.of(Component.translatable(feature.getDescriptionKey())))
					.binding(
						feature.isEnabledByDefault(),
						() -> FeatureRegistry.isEnabled(feature),
						enabled -> FeatureRegistry.setEnabled(feature, enabled))
					.controller(TickBoxControllerBuilder::create)
					.build();

				Option<Boolean> hotbarOption = Option.<Boolean>createBuilder()
					.name(Component.translatable("ravennest.config.item_rarity.hotbar"))
					.description(OptionDescription.of(Component.translatable("ravennest.config.item_rarity.hotbar.description")))
					.binding(
						true,
						() -> RavenNestConfig.HANDLER.instance().itemRarityHotbarEnabled,
						enabled -> RavenNestConfig.HANDLER.instance().itemRarityHotbarEnabled = enabled)
					.available(itemRarityOption.pendingValue())
					.controller(TickBoxControllerBuilder::create)
					.build();

				Option<Boolean> inventoryOption = Option.<Boolean>createBuilder()
					.name(Component.translatable("ravennest.config.item_rarity.inventory"))
					.description(OptionDescription.of(Component.translatable("ravennest.config.item_rarity.inventory.description")))
					.binding(
						true,
						() -> RavenNestConfig.HANDLER.instance().itemRarityInventoryEnabled,
						enabled -> RavenNestConfig.HANDLER.instance().itemRarityInventoryEnabled = enabled)
					.available(itemRarityOption.pendingValue())
					.controller(TickBoxControllerBuilder::create)
					.build();

				List<Option<Color>> colorOptions = new ArrayList<>();

				for (ItemRarity rarity : ItemRarity.values()) {
					Option<Color> colorOption = Option.<Color>createBuilder()
						.name(Component.translatable(rarity.getNameKey()))
						.description(OptionDescription.of(Component.translatable("ravennest.config.item_rarity.color.description", Component.translatable(rarity.getNameKey()))))
						.binding(
							new Color(rarity.getDefaultRgb()),
							() -> new Color(rarity.getRgb()),
							color -> setRarityColor(rarity, color.getRGB() & 0xFFFFFF))
						.available(itemRarityOption.pendingValue())
						.controller(option -> ColorControllerBuilder.create(option).allowAlpha(false))
						.build();

					colorOptions.add(colorOption);
				}

				itemRarityOption.addEventListener((option, event) -> {
					if (event == OptionEventListener.Event.STATE_CHANGE) {
						hotbarOption.setAvailable(option.pendingValue());
						inventoryOption.setAvailable(option.pendingValue());

						for (Option<Color> colorOption : colorOptions) {
							colorOption.setAvailable(option.pendingValue());
						}
					}
				});

				OptionGroup.Builder itemRarityGroup = OptionGroup.createBuilder()
					.name(Component.translatable("ravennest.config.group.item_rarity"))
					.option(itemRarityOption)
					.option(hotbarOption)
					.option(inventoryOption);

				for (Option<Color> colorOption : colorOptions) {
					itemRarityGroup.option(colorOption);
				}

				category.group(itemRarityGroup.build());
				continue;
			}

			if (feature == ItemSellPriceFeature.INSTANCE) {
				Option<Boolean> itemSellPriceOption = Option.<Boolean>createBuilder()
					.name(Component.translatable(feature.getNameKey()))
					.description(OptionDescription.of(Component.translatable(feature.getDescriptionKey())))
					.binding(
						feature.isEnabledByDefault(),
						() -> FeatureRegistry.isEnabled(feature),
						enabled -> FeatureRegistry.setEnabled(feature, enabled))
					.controller(TickBoxControllerBuilder::create)
					.build();

				Option<Color> itemSellPriceColorOption = Option.<Color>createBuilder()
					.name(Component.translatable("ravennest.config.item_sell_price.color"))
					.description(OptionDescription.of(Component.translatable("ravennest.config.item_sell_price.color.description")))
					.binding(
						new Color(0xFFCE47),
						() -> new Color(RavenNestConfig.HANDLER.instance().itemSellPriceColor),
						color -> RavenNestConfig.HANDLER.instance().itemSellPriceColor = color.getRGB() & 0xFFFFFF)
					.available(itemSellPriceOption.pendingValue())
					.controller(option -> ColorControllerBuilder.create(option).allowAlpha(false))
					.build();

				Option<Boolean> itemSellPriceDisableInShopsOption = Option.<Boolean>createBuilder()
					.name(Component.translatable("ravennest.config.item_sell_price.disable_in_shops"))
					.description(OptionDescription.of(Component.translatable("ravennest.config.item_sell_price.disable_in_shops.description")))
					.binding(
						false,
						() -> RavenNestConfig.HANDLER.instance().itemSellPriceDisableInShops,
						enabled -> RavenNestConfig.HANDLER.instance().itemSellPriceDisableInShops = enabled)
					.available(itemSellPriceOption.pendingValue())
					.controller(TickBoxControllerBuilder::create)
					.build();

				itemSellPriceOption.addEventListener((option, event) -> {
					if (event == OptionEventListener.Event.STATE_CHANGE) {
						itemSellPriceColorOption.setAvailable(option.pendingValue());
						itemSellPriceDisableInShopsOption.setAvailable(option.pendingValue());
					}
				});

				category.group(OptionGroup.createBuilder()
					.name(Component.translatable("ravennest.config.group.item_sell_price"))
					.option(itemSellPriceOption)
					.option(itemSellPriceColorOption)
					.option(itemSellPriceDisableInShopsOption)
					.build());
				continue;
			}

			if (feature == TrinketOutlineFeature.INSTANCE) {
				Option<Boolean> trinketOutlineOption = Option.<Boolean>createBuilder()
					.name(Component.translatable(feature.getNameKey()))
					.description(OptionDescription.of(Component.translatable(feature.getDescriptionKey())))
					.binding(
						feature.isEnabledByDefault(),
						() -> FeatureRegistry.isEnabled(feature),
						enabled -> FeatureRegistry.setEnabled(feature, enabled))
					.controller(TickBoxControllerBuilder::create)
					.build();

				Option<Color> trinketOutlineColorOption = Option.<Color>createBuilder()
					.name(Component.translatable("ravennest.config.trinket_outline.color"))
					.description(OptionDescription.of(Component.translatable("ravennest.config.trinket_outline.color.description")))
					.binding(
						new Color(RavenNestConfig.DEFAULT_TRINKET_OUTLINE_COLOR),
						() -> new Color(RavenNestConfig.HANDLER.instance().trinketOutlineColor),
						color -> RavenNestConfig.HANDLER.instance().trinketOutlineColor = color.getRGB() & 0xFFFFFF)
					.available(trinketOutlineOption.pendingValue())
					.controller(option -> ColorControllerBuilder.create(option).allowAlpha(false))
					.build();

				trinketOutlineOption.addEventListener((option, event) -> {
					if (event == OptionEventListener.Event.STATE_CHANGE) {
						trinketOutlineColorOption.setAvailable(option.pendingValue());
					}
				});

				category.group(OptionGroup.createBuilder()
					.name(Component.translatable("ravennest.config.group.trinket_outline"))
					.option(trinketOutlineOption)
					.option(trinketOutlineColorOption)
					.build());
				continue;
			}

			hasGeneralFeatures = true;
			features.option(Option.<Boolean>createBuilder()
				.name(Component.translatable(feature.getNameKey()))
				.description(OptionDescription.of(Component.translatable(feature.getDescriptionKey())))
				.binding(
					feature.isEnabledByDefault(),
					() -> FeatureRegistry.isEnabled(feature),
					enabled -> FeatureRegistry.setEnabled(feature, enabled))
				.controller(TickBoxControllerBuilder::create)
				.build());
		}

		if (hasGeneralFeatures) {
			category.group(features.build());
		}

		category.group(OptionGroup.createBuilder()
			.name(Component.translatable("ravennest.config.group.entity_hitbox"))
			.option(Option.<Boolean>createBuilder()
				.name(Component.translatable("ravennest.config.entity_hitbox.hitbox"))
				.description(OptionDescription.of(Component.translatable("ravennest.config.entity_hitbox.hitbox.description")))
				.binding(
					false,
					() -> RavenNestConfig.HANDLER.instance().entityHitboxEnabled,
					enabled -> {
						RavenNestConfig.HANDLER.instance().entityHitboxEnabled = enabled;
						DebugEntryHelper.set(DebugScreenEntries.ENTITY_HITBOXES, enabled);
					})
				.controller(TickBoxControllerBuilder::create)
				.build())
			.option(Option.<Boolean>createBuilder()
				.name(Component.translatable("ravennest.config.entity_hitbox.supporting_block"))
				.description(OptionDescription.of(Component.translatable("ravennest.config.entity_hitbox.supporting_block.description")))
				.binding(
					false,
					() -> RavenNestConfig.HANDLER.instance().entitySupportingBlockEnabled,
					enabled -> {
						RavenNestConfig.HANDLER.instance().entitySupportingBlockEnabled = enabled;
						DebugEntryHelper.set(DebugScreenEntries.VISUALIZE_ENTITY_SUPPORTING_BLOCKS, enabled);
					})
				.controller(TickBoxControllerBuilder::create)
				.build())
			.build());

		return YetAnotherConfigLib.createBuilder()
			.title(Component.translatable("ravennest.config.title"))
			.category(category.build())
			.save(RavenNestConfig.HANDLER::save)
			.build()
			.generateScreen(parent);
	}

	private static void setRarityColor(ItemRarity rarity, int rgb) {
		switch (rarity) {
			case COMMON -> RavenNestConfig.HANDLER.instance().itemRarityCommonColor = rgb;
			case UNCOMMON -> RavenNestConfig.HANDLER.instance().itemRarityUncommonColor = rgb;
			case RARE -> RavenNestConfig.HANDLER.instance().itemRarityRareColor = rgb;
			case EPIC -> RavenNestConfig.HANDLER.instance().itemRarityEpicColor = rgb;
			case LEGENDARY -> RavenNestConfig.HANDLER.instance().itemRarityLegendaryColor = rgb;
			case MYTHIC -> RavenNestConfig.HANDLER.instance().itemRarityMythicColor = rgb;
		}
	}
}
