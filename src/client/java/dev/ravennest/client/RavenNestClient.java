package dev.ravennest.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.ravennest.client.command.RavenNestCommand;
import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.weaponcharge.BowChargeFeature;
import dev.ravennest.client.feature.weaponcharge.MagicReloadFeature;
import dev.ravennest.client.feature.weaponcharge.WeaponChargeWidget;
import dev.ravennest.client.feature.chestoutline.ChestOutlineFeature;
import dev.ravennest.client.feature.crafting.CraftingHighlightFeature;
import dev.ravennest.client.feature.crowntotal.CrownTotalFeature;
import dev.ravennest.client.feature.crowntotal.CrownTotalWidget;
import dev.ravennest.client.feature.defense.DefenseTotalFeature;
import dev.ravennest.client.feature.defense.DefenseTotalWidget;
import dev.ravennest.client.feature.doorhitbox.DoorHitboxFeature;
import dev.ravennest.client.feature.hideeffects.HideEffectsFeature;
import dev.ravennest.client.feature.lootbaghitbox.LootbagHitboxFeature;
import dev.ravennest.client.feature.lootbagoutline.LootbagOutlineFeature;
import dev.ravennest.client.feature.mimicoutline.MimicOutlineFeature;
import dev.ravennest.client.feature.minigoldmimicoutline.MiniGoldMimicOutlineFeature;
import dev.ravennest.client.feature.nugginsoutline.NugginsOutlineFeature;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import dev.ravennest.client.feature.sellprice.ItemSellPriceFeature;
import dev.ravennest.client.feature.spikehitbox.SpikeHitboxFeature;
import dev.ravennest.client.feature.spikeoutline.SpikeOutlineFeature;
import dev.ravennest.client.feature.trinketoutline.TrinketOutlineFeature;
import dev.ravennest.client.feature.trinketsell.TrinketSellHighlightFeature;
import dev.ravennest.client.feature.weaponsound.WeaponSoundMuteFeature;
import dev.ravennest.client.hud.HudManager;
import dev.ravennest.client.location.RavengardDetector;
import dev.ravennest.client.location.SidebarWatcher;
import dev.ravennest.client.utils.LunarClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.resources.Identifier;

public class RavenNestClient implements ClientModInitializer {
	public static final String MOD_ID = "ravennest";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		RavenNestConfig.HANDLER.load();
		RavengardDetector.init();
		SidebarWatcher.init();
		FeatureRegistry.register(ItemRarityFeature.INSTANCE);
		FeatureRegistry.register(ItemSellPriceFeature.INSTANCE);
		FeatureRegistry.register(TrinketOutlineFeature.INSTANCE);
		FeatureRegistry.register(MimicOutlineFeature.INSTANCE);
		FeatureRegistry.register(MiniGoldMimicOutlineFeature.INSTANCE);
		FeatureRegistry.register(NugginsOutlineFeature.INSTANCE);
		FeatureRegistry.register(SpikeOutlineFeature.INSTANCE);
		FeatureRegistry.register(SpikeHitboxFeature.INSTANCE);
		FeatureRegistry.register(LootbagHitboxFeature.INSTANCE);
		FeatureRegistry.register(CraftingHighlightFeature.INSTANCE);
		FeatureRegistry.register(ChestOutlineFeature.INSTANCE);
		FeatureRegistry.register(LootbagOutlineFeature.INSTANCE);
		FeatureRegistry.register(DoorHitboxFeature.INSTANCE);
		FeatureRegistry.register(TrinketSellHighlightFeature.INSTANCE);
		FeatureRegistry.register(DefenseTotalFeature.INSTANCE);
		FeatureRegistry.register(WeaponSoundMuteFeature.INSTANCE);
		FeatureRegistry.register(HideEffectsFeature.INSTANCE);
		FeatureRegistry.register(CrownTotalFeature.INSTANCE);
		FeatureRegistry.register(BowChargeFeature.INSTANCE);
		FeatureRegistry.register(MagicReloadFeature.INSTANCE);
		FeatureRegistry.applyInitialStates();
		HudManager.init();
		HudManager.register(new DefenseTotalWidget());
		HudManager.register(new CrownTotalWidget());
		HudManager.register(new WeaponChargeWidget());

		ClientCommandRegistrationCallback.EVENT.register(RavenNestCommand::register);

		if (LunarClient.isRunning()) {
			LOGGER.info("Lunar Client detected, outlined displays count as glowing");
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}