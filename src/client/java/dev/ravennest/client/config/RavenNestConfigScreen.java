package dev.ravennest.client.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionEventListener;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.dpm.DamageTrackerFeature;
import dev.ravennest.client.feature.dpm.DpsHudPosition;
import dev.ravennest.client.feature.rarity.ItemRarity;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import dev.ravennest.client.feature.sellprice.ItemSellPriceFeature;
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

			if (feature == DamageTrackerFeature.INSTANCE) {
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

		Feature damageTrackerFeature = DamageTrackerFeature.INSTANCE;
		Option<Boolean> damageTrackerOption = Option.<Boolean>createBuilder()
			.name(Component.translatable(damageTrackerFeature.getNameKey()))
			.description(OptionDescription.of(Component.translatable(damageTrackerFeature.getDescriptionKey())))
			.binding(
				damageTrackerFeature.isEnabledByDefault(),
				() -> FeatureRegistry.isEnabled(damageTrackerFeature),
				enabled -> FeatureRegistry.setEnabled(damageTrackerFeature, enabled))
			.controller(TickBoxControllerBuilder::create)
			.build();

		Option<DpsHudPosition> dpsHudPositionOption = Option.<DpsHudPosition>createBuilder()
			.name(Component.translatable("ravennest.config.damage_tracking.hud_position"))
			.description(OptionDescription.of(Component.translatable("ravennest.config.damage_tracking.hud_position.description")))
			.binding(
				DpsHudPosition.UPPER_LEFT,
				() -> RavenNestConfig.HANDLER.instance().dpsHudPosition,
				value -> RavenNestConfig.HANDLER.instance().dpsHudPosition = value)
			.available(damageTrackerOption.pendingValue())
			.controller(option -> EnumControllerBuilder.create(option)
				.enumClass(DpsHudPosition.class)
				.formatValue(value -> Component.translatable(value.getNameKey())))
			.build();

		damageTrackerOption.addEventListener((option, event) -> {
			if (event == OptionEventListener.Event.STATE_CHANGE) {
				dpsHudPositionOption.setAvailable(option.pendingValue());
			}
		});

		category.group(OptionGroup.createBuilder()
			.name(Component.translatable("ravennest.config.group.damage_tracking"))
			.option(damageTrackerOption)
			.option(dpsHudPositionOption)
			.build());

		return YetAnotherConfigLib.createBuilder()
			.title(Component.translatable("ravennest.config.title"))
			.category(category.build())
			.category(buildExpertCategory())
			.save(RavenNestConfig.HANDLER::save)
			.build()
			.generateScreen(parent);
	}

	private static ConfigCategory buildExpertCategory() {
		return ConfigCategory.createBuilder()
			.name(Component.translatable("ravennest.config.category.expert"))
			.group(OptionGroup.createBuilder()
				.name(Component.translatable("ravennest.config.group.dps_detection"))
				.description(OptionDescription.of(Component.translatable("ravennest.config.group.dps_detection.description")))
				.option(Option.<Double>createBuilder()
					.name(Component.translatable("ravennest.config.dps_detection.scan_radius"))
					.description(OptionDescription.of(Component.translatable("ravennest.config.dps_detection.scan_radius.description")))
					.binding(
						4.0,
						() -> RavenNestConfig.HANDLER.instance().dpsScanRadius,
						value -> RavenNestConfig.HANDLER.instance().dpsScanRadius = value)
					.controller(option -> DoubleSliderControllerBuilder.create(option)
						.range(0.0, 10.0)
						.step(0.5))
					.build())
				.option(Option.<Double>createBuilder()
					.name(Component.translatable("ravennest.config.dps_detection.max_angle"))
					.description(OptionDescription.of(Component.translatable("ravennest.config.dps_detection.max_angle.description")))
					.binding(
						90.0,
						() -> RavenNestConfig.HANDLER.instance().dpsMaxAngleDegrees,
						value -> RavenNestConfig.HANDLER.instance().dpsMaxAngleDegrees = value)
					.controller(option -> DoubleSliderControllerBuilder.create(option)
						.range(0.0, 180.0)
						.step(1.0))
					.build())
				.option(Option.<Double>createBuilder()
					.name(Component.translatable("ravennest.config.dps_detection.window_seconds"))
					.description(OptionDescription.of(Component.translatable("ravennest.config.dps_detection.window_seconds.description")))
					.binding(
						5.0,
						() -> RavenNestConfig.HANDLER.instance().dpsWindowSeconds,
						value -> RavenNestConfig.HANDLER.instance().dpsWindowSeconds = value)
					.controller(option -> DoubleSliderControllerBuilder.create(option)
						.range(1.0, 10.0)
						.step(0.5))
					.build())
				.build())
			.build();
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
