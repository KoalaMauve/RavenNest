package dev.ravennest.client.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionEventListener;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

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
					.description(OptionDescription.of(Component.translatable("ravennest.config.feature.description", Component.translatable(feature.getNameKey()))))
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

				itemRarityOption.addEventListener((option, event) -> {
					if (event == OptionEventListener.Event.STATE_CHANGE) {
						hotbarOption.setAvailable(option.pendingValue());
						inventoryOption.setAvailable(option.pendingValue());
					}
				});

				category.group(OptionGroup.createBuilder()
					.name(Component.translatable("ravennest.config.group.item_rarity"))
					.option(itemRarityOption)
					.option(hotbarOption)
					.option(inventoryOption)
					.build());
				continue;
			}

			hasGeneralFeatures = true;
			features.option(Option.<Boolean>createBuilder()
				.name(Component.translatable(feature.getNameKey()))
				.description(OptionDescription.of(Component.translatable("ravennest.config.feature.description", Component.translatable(feature.getNameKey()))))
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

		return YetAnotherConfigLib.createBuilder()
			.title(Component.translatable("ravennest.config.title"))
			.category(category.build())
			.save(RavenNestConfig.HANDLER::save)
			.build()
			.generateScreen(parent);
	}
}
