package dev.ravennest.client.config;

import com.google.gson.GsonBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import dev.ravennest.client.RavenNestClient;
import dev.ravennest.client.feature.dpm.DpsHudPosition;
import dev.ravennest.client.feature.rarity.ItemRarity;
import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RavenNestConfig {
	public static final ConfigClassHandler<RavenNestConfig> HANDLER =
		ConfigClassHandler.createBuilder(RavenNestConfig.class)
			.id(RavenNestClient.id("config"))
			.serializer(config -> GsonConfigSerializerBuilder.create(config)
				.setPath(FabricLoader.getInstance().getConfigDir().resolve(RavenNestClient.MOD_ID + ".json5"))
				.appendGsonBuilder(GsonBuilder::setPrettyPrinting)
				.setJson5(true)
				.build())
			.build();

	@SerialEntry
	public Map<String, Boolean> featureStates = new LinkedHashMap<>();

	@SerialEntry
	public boolean itemRarityHotbarEnabled = true;

	@SerialEntry
	public boolean itemRarityInventoryEnabled = true;

	@SerialEntry
	public int itemRarityCommonColor = ItemRarity.COMMON.getDefaultRgb();

	@SerialEntry
	public int itemRarityUncommonColor = ItemRarity.UNCOMMON.getDefaultRgb();

	@SerialEntry
	public int itemRarityRareColor = ItemRarity.RARE.getDefaultRgb();

	@SerialEntry
	public int itemRarityEpicColor = ItemRarity.EPIC.getDefaultRgb();

	@SerialEntry
	public int itemRarityLegendaryColor = ItemRarity.LEGENDARY.getDefaultRgb();

	@SerialEntry
	public int itemRarityMythicColor = ItemRarity.MYTHIC.getDefaultRgb();

	@SerialEntry
	public int itemSellPriceColor = 0xFFCE47;

	@SerialEntry
	public List<String> itemSellPriceContainerBlacklist = new ArrayList<>(List.of("Profiles"));

	@SerialEntry
	public boolean itemSellPriceDisableInShops = false;

	@SerialEntry
	public List<String> itemSellPriceShopContainerNames = new ArrayList<>(List.of("Blacksmith", "Armorer", "Alchemist"));

	@SerialEntry
	public boolean entityHitboxEnabled = false;

	@SerialEntry
	public boolean entitySupportingBlockEnabled = false;

	@SerialEntry
	public double dpsScanRadius = 4.0;

	@SerialEntry
	public double dpsMaxAngleDegrees = 90.0;

	@SerialEntry
	public double dpsWindowSeconds = 5.0;

	@SerialEntry
	public DpsHudPosition dpsHudPosition = DpsHudPosition.UPPER_LEFT;
}
