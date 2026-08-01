package dev.ravennest.client.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RavenNestConfigScreen {
	private RavenNestConfigScreen() {
	}

	public static Screen create(Screen parent) {
		OptionGroup.Builder features = OptionGroup.createBuilder()
			.name(Component.translatable("ravennest.config.group.features"));

		if (FeatureRegistry.getAll().isEmpty()) {
			features.option(LabelOption.create(Component.translatable("ravennest.config.no_features")));
		}

		for (Feature feature : FeatureRegistry.getAll()) {
			features.option(Option.<Boolean>createBuilder()
				.name(Component.literal(feature.getDisplayName()))
				.description(OptionDescription.of(Component.translatable("ravennest.config.feature.description", feature.getDisplayName())))
				.binding(
					feature.isEnabledByDefault(),
					() -> FeatureRegistry.isEnabled(feature),
					enabled -> FeatureRegistry.setEnabled(feature, enabled))
				.controller(TickBoxControllerBuilder::create)
				.build());
		}

		return YetAnotherConfigLib.createBuilder()
			.title(Component.translatable("ravennest.config.title"))
			.category(ConfigCategory.createBuilder()
				.name(Component.translatable("ravennest.config.category.general"))
				.group(features.build())
				.build())
			.save(RavenNestConfig.HANDLER::save)
			.build()
			.generateScreen(parent);
	}
}
