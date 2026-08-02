package dev.ravennest.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.ravennest.client.command.ConfigCommand;
import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.debug.DebugEntryAutoController;
import dev.ravennest.client.debug.DebugEntryHelper;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.dpm.DamageTrackerFeature;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import dev.ravennest.client.feature.sellprice.ItemSellPriceFeature;
import dev.ravennest.client.render.DpsHudRenderer;
import dev.ravennest.client.utils.ScoreboardUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public class RavenNestClient implements ClientModInitializer {
	public static final String MOD_ID = "ravennest";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		RavenNestConfig.HANDLER.load();
		ScoreboardUtils.init();
		DebugEntryAutoController.init();
		FeatureRegistry.register(ItemRarityFeature.INSTANCE);
		FeatureRegistry.register(ItemSellPriceFeature.INSTANCE);
		FeatureRegistry.register(DamageTrackerFeature.INSTANCE);
		FeatureRegistry.applyInitialStates();
		// debugEntries is null during <init>, defer until the client is fully started
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> DebugEntryHelper.applyFromConfig());

		ClientCommandRegistrationCallback.EVENT.register(ConfigCommand::register);

		HudElementRegistry.addLast(id("dps_hud"), DpsHudRenderer::render);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}