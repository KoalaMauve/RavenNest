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
import dev.ravennest.client.feature.weaponcharge.BowChargeFeature;
import dev.ravennest.client.feature.weaponcharge.MagicReloadFeature;
import dev.ravennest.client.feature.chestoutline.ChestOutlineFeature;
import dev.ravennest.client.feature.crafting.CraftingHighlightFeature;
import dev.ravennest.client.feature.crowntotal.CrownTotalFeature;
import dev.ravennest.client.feature.defense.DefenseTotalFeature;
import dev.ravennest.client.feature.doorhitbox.DoorHitboxFeature;
import dev.ravennest.client.feature.lootbaghitbox.LootbagHitboxFeature;
import dev.ravennest.client.feature.lootbagoutline.LootbagOutlineFeature;
import dev.ravennest.client.feature.mimicoutline.MimicOutlineFeature;
import dev.ravennest.client.feature.minigoldmimicoutline.MiniGoldMimicOutlineFeature;
import dev.ravennest.client.feature.nugginsoutline.NugginsOutlineFeature;
import dev.ravennest.client.feature.spikehitbox.SpikeHitboxFeature;
import dev.ravennest.client.feature.spikeoutline.SpikeOutlineFeature;
import dev.ravennest.client.feature.rarity.ItemRarity;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import dev.ravennest.client.feature.sellprice.ItemSellPriceFeature;
import dev.ravennest.client.feature.trinketoutline.TrinketOutlineFeature;
import dev.ravennest.client.feature.trinketsell.TrinketSellHighlightFeature;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public final class RavenNestConfigScreen {
	private RavenNestConfigScreen() {
	}

	public static Screen create(Screen parent) {
		ConfigCategory.Builder general = ConfigCategory.createBuilder()
			.name(Component.translatable("ravennest.config.category.general"));

		ConfigCategory.Builder hud = ConfigCategory.createBuilder()
			.name(Component.translatable("ravennest.config.category.hud"))
			.tooltip(Component.translatable("ravennest.config.category.hud.description"));

		ConfigCategory.Builder outlines = ConfigCategory.createBuilder()
			.name(Component.translatable("ravennest.config.category.outlines"));

		ConfigCategory.Builder projectiles = ConfigCategory.createBuilder()
			.name(Component.translatable("ravennest.config.category.projectile_hitboxes"))
			.tooltip(Component.translatable("ravennest.config.category.projectile_hitboxes.description"));

		// shared by all the hitboxes, so at the head of their tab
		projectiles.option(Option.<Boolean>createBuilder()
			.name(Component.translatable("ravennest.config.projectile_hitboxes.always_show"))
			.description(OptionDescription.of(Component.translatable("ravennest.config.projectile_hitboxes.always_show.description")))
			.binding(
				false,
				() -> RavenNestConfig.HANDLER.instance().projectileHitboxAlwaysShow,
				enabled -> RavenNestConfig.HANDLER.instance().projectileHitboxAlwaysShow = enabled)
			.controller(TickBoxControllerBuilder::create)
			.build());

		ConfigCategory.Builder elusive = ConfigCategory.createBuilder()
			.name(Component.translatable("ravennest.config.category.elusive_mobs"))
			.tooltip(Component.translatable("ravennest.config.category.elusive_mobs.description"));

		OptionGroup.Builder features =OptionGroup.createBuilder()
			.name(Component.translatable("ravennest.config.group.features"));
		boolean hasGeneralFeatures = false;

		if (FeatureRegistry.getAll().isEmpty()) {
			general.option(LabelOption.create(Component.translatable("ravennest.config.no_features")));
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

						for (Option<Color> colorOption : colorOptions) {
							colorOption.setAvailable(option.pendingValue());
						}
					}
				});

				OptionGroup.Builder itemRarityGroup = OptionGroup.createBuilder()
					.name(Component.translatable("ravennest.config.group.item_rarity"))
					.option(itemRarityOption);

				for (Option<Color> colorOption : colorOptions) {
					itemRarityGroup.option(colorOption);
				}

				general.group(itemRarityGroup.build());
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

				general.group(OptionGroup.createBuilder()
					.name(Component.translatable("ravennest.config.group.item_sell_price"))
					.option(itemSellPriceOption)
					.option(itemSellPriceColorOption)
					.option(itemSellPriceDisableInShopsOption)
					.build());
				continue;
			}

			if (feature == TrinketOutlineFeature.INSTANCE) {
				outlines.group(colorGroup(feature, "trinket_outline",
					RavenNestConfig.DEFAULT_TRINKET_OUTLINE_COLOR,
					() -> RavenNestConfig.HANDLER.instance().trinketOutlineColor,
					rgb -> RavenNestConfig.HANDLER.instance().trinketOutlineColor = rgb));
				continue;
			}

			if (feature == MimicOutlineFeature.INSTANCE) {
				outlines.group(colorGroup(feature, "mimic_outline",
					RavenNestConfig.DEFAULT_MIMIC_OUTLINE_COLOR,
					() -> RavenNestConfig.HANDLER.instance().mimicOutlineColor,
					rgb -> RavenNestConfig.HANDLER.instance().mimicOutlineColor = rgb));
				continue;
			}

			if (feature == MiniGoldMimicOutlineFeature.INSTANCE) {
				elusive.group(colorGroup(feature, "mini_gold_mimic_outline",
					RavenNestConfig.DEFAULT_MINI_GOLD_MIMIC_OUTLINE_COLOR,
					() -> RavenNestConfig.HANDLER.instance().miniGoldMimicOutlineColor,
					rgb -> RavenNestConfig.HANDLER.instance().miniGoldMimicOutlineColor = rgb));
				continue;
			}

			if (feature == NugginsOutlineFeature.INSTANCE) {
				elusive.group(colorGroup(feature, "nuggins_outline",
					RavenNestConfig.DEFAULT_NUGGINS_OUTLINE_COLOR,
					() -> RavenNestConfig.HANDLER.instance().nugginsOutlineColor,
					rgb -> RavenNestConfig.HANDLER.instance().nugginsOutlineColor = rgb));
				continue;
			}

			if (feature == SpikeOutlineFeature.INSTANCE) {
				outlines.group(colorGroup(feature, "spike_outline",
					RavenNestConfig.DEFAULT_SPIKE_OUTLINE_COLOR,
					() -> RavenNestConfig.HANDLER.instance().spikeOutlineColor,
					rgb -> RavenNestConfig.HANDLER.instance().spikeOutlineColor = rgb));
				continue;
			}

			if (feature == ChestOutlineFeature.INSTANCE) {
				Option<Boolean> openedOption = subOption(feature, "chest_outline.opened",
					() -> RavenNestConfig.HANDLER.instance().chestOutlineOpened,
					enabled -> RavenNestConfig.HANDLER.instance().chestOutlineOpened = enabled);

				outlines.group(colorGroup(feature, "chest_outline",
					RavenNestConfig.DEFAULT_CHEST_OUTLINE_COLOR,
					() -> RavenNestConfig.HANDLER.instance().chestOutlineColor,
					rgb -> RavenNestConfig.HANDLER.instance().chestOutlineColor = rgb,
					openedOption));
				continue;
			}

			if (feature == LootbagOutlineFeature.INSTANCE) {
				Option<Boolean> openedOption = subOption(feature, "lootbag_outline.opened",
					() -> RavenNestConfig.HANDLER.instance().lootbagOutlineOpened,
					enabled -> RavenNestConfig.HANDLER.instance().lootbagOutlineOpened = enabled);

				outlines.group(colorGroup(feature, "lootbag_outline",
					RavenNestConfig.DEFAULT_LOOTBAG_OUTLINE_COLOR,
					() -> RavenNestConfig.HANDLER.instance().lootbagOutlineColor,
					rgb -> RavenNestConfig.HANDLER.instance().lootbagOutlineColor = rgb,
					openedOption));
				continue;
			}

			if (feature == DoorHitboxFeature.INSTANCE) {
				Option<Boolean> solidOption = subOption(feature, "door_hitbox.solid",
					() -> RavenNestConfig.HANDLER.instance().doorHitboxSolid,
					enabled -> RavenNestConfig.HANDLER.instance().doorHitboxSolid = enabled);

				projectiles.group(colorGroup(feature, "door_hitbox",
					RavenNestConfig.DEFAULT_DOOR_HITBOX_COLOR,
					() -> RavenNestConfig.HANDLER.instance().doorHitboxOutlineColor,
					rgb -> RavenNestConfig.HANDLER.instance().doorHitboxOutlineColor = rgb,
					solidOption));
				continue;
			}

			if (feature == SpikeHitboxFeature.INSTANCE) {
				Option<Boolean> solidOption = subOption(feature, "spike_hitbox.solid",
					() -> RavenNestConfig.HANDLER.instance().spikeHitboxSolid,
					enabled -> RavenNestConfig.HANDLER.instance().spikeHitboxSolid = enabled);

				projectiles.group(colorGroup(feature, "spike_hitbox",
					RavenNestConfig.DEFAULT_SPIKE_HITBOX_COLOR,
					() -> RavenNestConfig.HANDLER.instance().spikeHitboxColor,
					rgb -> RavenNestConfig.HANDLER.instance().spikeHitboxColor = rgb,
					solidOption));
				continue;
			}

			if (feature == LootbagHitboxFeature.INSTANCE) {
				Option<Boolean> solidOption = subOption(feature, "lootbag_hitbox.solid",
					() -> RavenNestConfig.HANDLER.instance().lootbagHitboxSolid,
					enabled -> RavenNestConfig.HANDLER.instance().lootbagHitboxSolid = enabled);

				projectiles.group(colorGroup(feature, "lootbag_hitbox",
					RavenNestConfig.DEFAULT_LOOTBAG_HITBOX_COLOR,
					() -> RavenNestConfig.HANDLER.instance().lootbagHitboxColor,
					rgb -> RavenNestConfig.HANDLER.instance().lootbagHitboxColor = rgb,
					solidOption));
				continue;
			}

			if (feature == CraftingHighlightFeature.INSTANCE) {
				Option<Boolean> craftingOption = Option.<Boolean>createBuilder()
					.name(Component.translatable(feature.getNameKey()))
					.description(OptionDescription.of(Component.translatable(feature.getDescriptionKey())))
					.binding(
						feature.isEnabledByDefault(),
						() -> FeatureRegistry.isEnabled(feature),
						enabled -> FeatureRegistry.setEnabled(feature, enabled))
					.controller(TickBoxControllerBuilder::create)
					.build();

				Option<Color> notCraftableColorOption = Option.<Color>createBuilder()
					.name(Component.translatable("ravennest.config.crafting_highlight.not_craftable_color"))
					.description(OptionDescription.of(Component.translatable("ravennest.config.crafting_highlight.not_craftable_color.description")))
					.binding(
						new Color(RavenNestConfig.DEFAULT_NOT_CRAFTABLE_COLOR),
						() -> new Color(RavenNestConfig.HANDLER.instance().craftingNotCraftableColor),
						color -> RavenNestConfig.HANDLER.instance().craftingNotCraftableColor = color.getRGB() & 0xFFFFFF)
					.available(craftingOption.pendingValue())
					.controller(option -> ColorControllerBuilder.create(option).allowAlpha(false))
					.build();

				craftingOption.addEventListener((option, event) -> {
					if (event == OptionEventListener.Event.STATE_CHANGE) {
						notCraftableColorOption.setAvailable(option.pendingValue());
					}
				});

				general.group(OptionGroup.createBuilder()
					.name(Component.translatable("ravennest.config.group.crafting_highlight"))
					.option(craftingOption)
					.option(notCraftableColorOption)
					.build());
				continue;
			}

			if (feature == TrinketSellHighlightFeature.INSTANCE) {
				general.group(colorGroup(feature, "trinket_sell_highlight",
					RavenNestConfig.DEFAULT_TRINKET_SELL_HIGHLIGHT_COLOR,
					() -> RavenNestConfig.HANDLER.instance().trinketSellHighlightColor,
					rgb -> RavenNestConfig.HANDLER.instance().trinketSellHighlightColor = rgb));
				continue;
			}

			if (feature == DefenseTotalFeature.INSTANCE) {
				hud.group(colorGroup(feature, "defense_total",
					RavenNestConfig.DEFAULT_DEFENSE_TOTAL_COLOR,
					() -> RavenNestConfig.HANDLER.instance().defenseTotalColor,
					rgb -> RavenNestConfig.HANDLER.instance().defenseTotalColor = rgb));
				continue;
			}

			if (feature == CrownTotalFeature.INSTANCE) {
				hud.group(colorGroup(feature, "crown_total",
					RavenNestConfig.DEFAULT_CROWN_TOTAL_COLOR,
					() -> RavenNestConfig.HANDLER.instance().crownTotalColor,
					rgb -> RavenNestConfig.HANDLER.instance().crownTotalColor = rgb));
				continue;
			}

			// in the group of the bow, they share the same bar
			if (feature == MagicReloadFeature.INSTANCE) {
				continue;
			}

			if (feature == BowChargeFeature.INSTANCE) {
				hud.group(OptionGroup.createBuilder()
					.name(Component.translatable("ravennest.config.group.bow_charge"))
					.option(toggleOption(feature))
					.option(toggleOption(MagicReloadFeature.INSTANCE))
					.build());
				continue;
			}

			hasGeneralFeatures = true;
			features.option(toggleOption(feature));
		}

		if (hasGeneralFeatures) {
			general.group(features.build());
		}

		return YetAnotherConfigLib.createBuilder()
			.title(Component.translatable("ravennest.config.title"))
			.category(general.build())
			.category(hud.build())
			.category(outlines.build())
			.category(projectiles.build())
			.category(elusive.build())
			.save(RavenNestConfig.HANDLER::save)
			.build()
			.generateScreen(parent);
	}

	// the toggle of a feature, its color and its other options
	private static OptionGroup colorGroup(Feature feature, String key, int defaultColor,
		IntSupplier color, IntConsumer setColor, Option<?>... extraOptions) {
		Option<Boolean> featureOption = toggleOption(feature);

		Option<Color> colorOption = Option.<Color>createBuilder()
			.name(Component.translatable("ravennest.config." + key + ".color"))
			.description(OptionDescription.of(Component.translatable("ravennest.config." + key + ".color.description")))
			.binding(
				new Color(defaultColor),
				() -> new Color(color.getAsInt()),
				value -> setColor.accept(value.getRGB() & 0xFFFFFF))
			.available(featureOption.pendingValue())
			.controller(option -> ColorControllerBuilder.create(option).allowAlpha(false))
			.build();

		featureOption.addEventListener((option, event) -> {
			if (event == OptionEventListener.Event.STATE_CHANGE) {
				colorOption.setAvailable(option.pendingValue());
				for (Option<?> extraOption : extraOptions) {
					extraOption.setAvailable(option.pendingValue());
				}
			}
		});

		OptionGroup.Builder group = OptionGroup.createBuilder()
			.name(Component.translatable("ravennest.config.group." + key))
			.option(featureOption)
			.option(colorOption);
		for (Option<?> extraOption : extraOptions) {
			group.option(extraOption);
		}
		return group.build();
	}

	private static Option<Boolean> toggleOption(Feature feature) {
		return Option.<Boolean>createBuilder()
			.name(Component.translatable(feature.getNameKey()))
			.description(OptionDescription.of(Component.translatable(feature.getDescriptionKey())))
			.binding(
				feature.isEnabledByDefault(),
				() -> FeatureRegistry.isEnabled(feature),
				enabled -> FeatureRegistry.setEnabled(feature, enabled))
			.controller(TickBoxControllerBuilder::create)
			.build();
	}

	// a tick box refining a feature
	private static Option<Boolean> subOption(Feature feature, String key,
		BooleanSupplier value, Consumer<Boolean> setValue) {
		return Option.<Boolean>createBuilder()
			.name(Component.translatable("ravennest.config." + key))
			.description(OptionDescription.of(Component.translatable("ravennest.config." + key + ".description")))
			.binding(false, value::getAsBoolean, setValue)
			.available(FeatureRegistry.isEnabled(feature))
			.controller(TickBoxControllerBuilder::create)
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
