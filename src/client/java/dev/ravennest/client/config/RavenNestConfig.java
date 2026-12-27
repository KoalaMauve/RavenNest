package dev.ravennest.client.config;

import com.google.gson.GsonBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import dev.ravennest.client.RavenNestClient;
import dev.ravennest.client.feature.rarity.ItemRarity;
import dev.ravennest.client.hud.HudPlacement;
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

	public static final int DEFAULT_TRINKET_OUTLINE_COLOR = 0x40E0FF;

	public static final int DEFAULT_MIMIC_OUTLINE_COLOR = 0xFF0000;

	// the gold chat color of Minecraft
	public static final int DEFAULT_MINI_GOLD_MIMIC_OUTLINE_COLOR = 0xFFAA00;

	// same orange as the mini gold mimic
	public static final int DEFAULT_NUGGINS_OUTLINE_COLOR = DEFAULT_MINI_GOLD_MIMIC_OUTLINE_COLOR;

	public static final int DEFAULT_SPIKE_OUTLINE_COLOR = 0xFF0000;

	public static final int DEFAULT_CHEST_OUTLINE_COLOR = 0xFFE000;

	public static final int DEFAULT_LOOTBAG_OUTLINE_COLOR = 0xFFFFFF;

	public static final int DEFAULT_DOOR_HITBOX_COLOR = 0xFF0000;

	public static final int DEFAULT_SPIKE_HITBOX_COLOR = 0xFF0000;

	public static final int DEFAULT_LOOTBAG_HITBOX_COLOR = 0xFF0000;

	public static final int DEFAULT_NOT_CRAFTABLE_COLOR = 0xE03131;

	// the light purple (pink) chat color of Minecraft
	public static final int DEFAULT_TRINKET_SELL_HIGHLIGHT_COLOR = 0xFF55FF;

	// the green chat color of Minecraft
	public static final int DEFAULT_DEFENSE_TOTAL_COLOR = 0x55FF55;

	public static final int DEFAULT_CROWN_TOTAL_COLOR = 0xFFFFFF;

	@SerialEntry
	public Map<String, Boolean> featureStates = new LinkedHashMap<>();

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
	public List<String> itemSellPriceShopContainerNames = new ArrayList<>(List.of("Blacksmith", "Armorer", "Alchemist", "Free Gear"));

	@SerialEntry
	public int trinketOutlineColor = DEFAULT_TRINKET_OUTLINE_COLOR;

	@SerialEntry
	public int mimicOutlineColor = DEFAULT_MIMIC_OUTLINE_COLOR;

	@SerialEntry
	public int miniGoldMimicOutlineColor = DEFAULT_MINI_GOLD_MIMIC_OUTLINE_COLOR;

	@SerialEntry
	public int nugginsOutlineColor = DEFAULT_NUGGINS_OUTLINE_COLOR;

	@SerialEntry
	public int spikeOutlineColor = DEFAULT_SPIKE_OUTLINE_COLOR;

	@SerialEntry
	public int chestOutlineColor = DEFAULT_CHEST_OUTLINE_COLOR;

	@SerialEntry
	public boolean chestOutlineOpened = false;

	@SerialEntry
	public int lootbagOutlineColor = DEFAULT_LOOTBAG_OUTLINE_COLOR;

	@SerialEntry
	public boolean lootbagOutlineOpened = false;

	@SerialEntry
	public int doorHitboxOutlineColor = DEFAULT_DOOR_HITBOX_COLOR;

	@SerialEntry
	public boolean doorHitboxSolid = false;

	@SerialEntry
	public int spikeHitboxColor = DEFAULT_SPIKE_HITBOX_COLOR;

	@SerialEntry
	public boolean spikeHitboxSolid = false;

	@SerialEntry
	public int lootbagHitboxColor = DEFAULT_LOOTBAG_HITBOX_COLOR;

	@SerialEntry
	public boolean lootbagHitboxSolid = false;

	@SerialEntry
	public boolean projectileHitboxAlwaysShow = false;

	@SerialEntry
	public int craftingNotCraftableColor = DEFAULT_NOT_CRAFTABLE_COLOR;

	@SerialEntry
	public int trinketSellHighlightColor = DEFAULT_TRINKET_SELL_HIGHLIGHT_COLOR;

	@SerialEntry
	public int defenseTotalColor = DEFAULT_DEFENSE_TOTAL_COLOR;

	@SerialEntry
	public int crownTotalColor = DEFAULT_CROWN_TOTAL_COLOR;

	// position and scale of the HUD elements moved by the player, by id
	@SerialEntry
	public Map<String, HudPlacement> hudPlacements = new LinkedHashMap<>();
}
