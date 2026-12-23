package dev.ravennest.client.feature.outline;

import java.util.function.Function;

import dev.ravennest.client.RavenNestClient;
import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.chestoutline.ChestOutlineFeature;
import dev.ravennest.client.feature.lootbagoutline.LootbagOutlineFeature;
import dev.ravennest.client.feature.mimicoutline.MimicOutlineFeature;
import dev.ravennest.client.feature.minigoldmimicoutline.MiniGoldMimicOutlineFeature;
import dev.ravennest.client.feature.nugginsoutline.NugginsOutlineFeature;
import dev.ravennest.client.feature.spikeoutline.SpikeOutlineFeature;
import dev.ravennest.client.feature.trinketoutline.TrinketOutlineFeature;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;

/**
 * The vanilla glowing outline, except that the silhouette is depth tested against the world,
 * so that nothing hidden behind blocks gets outlined. Vanilla glowing entities are not affected.
 * OutlineRenderType has one implementation per Minecraft version, in versions/&lt;version&gt;/java.
 */
public final class OccludedOutline {
	private static final String NAMESPACE = "hypixel_ravengard";
	private static final String TRINKET_PATH = "item/gameplay/trinkets/";
	// chest mimics do not match, they are handled by ChestOutlineFeature
	private static final String BOTTLE_MIMIC_PATH = "entity/bottle_mimic_";
	private static final String MINI_GOLD_MIMIC_PATH = "entity/mini_mimic/";
	private static final String NUGGINS_PATH = "entity/nuggins/";
	// the bone spikes (splinter) of the skeleton warrior
	private static final String SPIKE_PATH = "item/gameplay/entity/splinter";
	// the unnumbered bag, and the numbered ones which get the open suffix once opened
	private static final String LOOTBAG_PATH = "item/gameplay/lootbag";
	private static final String NUMBERED_LOOTBAG_PATH = "item/gameplay/lootbags/";
	private static final String OPENED_LOOTBAG_SUFFIX = "_open";

	// the outline shader ignores the vertex alpha, so it can tag our submits; vanilla uses 0xFF
	private static final int MARKER_ALPHA = 0xFE;

	// the vanilla outline shader, plus a test against the depth of the world
	public static final Identifier SHADER = RavenNestClient.id("core/occluded_outline");
	public static final Identifier PIPELINE_ID = RavenNestClient.id("pipeline/occluded_outline");
	// the same with a depth test, for Lunar Client versions whose outline pass has the depth of the world attached
	public static final Identifier LUNAR_PIPELINE_ID = RavenNestClient.id("pipeline/occluded_outline_lunar");
	public static final Identifier WORLD_DEPTH_ID = RavenNestClient.id("world_depth");

	private static final Function<Identifier, RenderType> RENDER_TYPE = Util.memoize(OutlineRenderType::create);

	private OccludedOutline() {
	}

	/** The outline color to give to this item display, or 0 for no outline. */
	public static int colorFor(Display.ItemDisplay entity) {
		ItemStack stack = entity.getItemStack();
		RavenNestConfig config = RavenNestConfig.HANDLER.instance();
		if (FeatureRegistry.isActive(TrinketOutlineFeature.INSTANCE) && isTrinket(stack)) {
			return marked(config.trinketOutlineColor);
		}
		// every piece of a mimic gets the same color, so they merge into a single silhouette
		if (FeatureRegistry.isActive(MimicOutlineFeature.INSTANCE) && isBottleMimic(stack)) {
			return marked(config.mimicOutlineColor);
		}
		if (FeatureRegistry.isActive(MiniGoldMimicOutlineFeature.INSTANCE) && isMiniGoldMimic(stack)) {
			return marked(config.miniGoldMimicOutlineColor);
		}
		if (FeatureRegistry.isActive(NugginsOutlineFeature.INSTANCE) && isNuggins(stack)) {
			return marked(config.nugginsOutlineColor);
		}
		if (FeatureRegistry.isActive(SpikeOutlineFeature.INSTANCE) && isSpike(stack)) {
			return marked(config.spikeOutlineColor);
		}
		if (FeatureRegistry.isActive(ChestOutlineFeature.INSTANCE) && ChestOutlineFeature.INSTANCE.shouldOutline(entity)) {
			return marked(config.chestOutlineColor);
		}
		if (FeatureRegistry.isActive(LootbagOutlineFeature.INSTANCE) && isLootbag(stack)
			&& (config.lootbagOutlineOpened || !isOpenedLootbag(stack))) {
			return marked(config.lootbagOutlineColor);
		}
		return 0;
	}

	public static boolean isOccludedColor(int outlineColor) {
		return outlineColor >>> 24 == MARKER_ALPHA;
	}

	public static RenderType renderType(Identifier texture) {
		return RENDER_TYPE.apply(texture);
	}

	public static boolean isTrinket(ItemStack stack) {
		return hasModel(stack, TRINKET_PATH);
	}

	public static boolean isBottleMimic(ItemStack stack) {
		return hasModel(stack, BOTTLE_MIMIC_PATH);
	}

	public static boolean isMiniGoldMimic(ItemStack stack) {
		return hasModel(stack, MINI_GOLD_MIMIC_PATH);
	}

	public static boolean isNuggins(ItemStack stack) {
		return hasModel(stack, NUGGINS_PATH);
	}

	public static boolean isSpike(ItemStack stack) {
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		return model != null && model.getNamespace().equals(NAMESPACE) && model.getPath().equals(SPIKE_PATH);
	}

	public static boolean isLootbag(ItemStack stack) {
		String path = modelPath(stack);
		return path != null && (path.equals(LOOTBAG_PATH) || path.startsWith(NUMBERED_LOOTBAG_PATH));
	}

	private static boolean isOpenedLootbag(ItemStack stack) {
		return isLootbag(stack) && modelPath(stack).endsWith(OPENED_LOOTBAG_SUFFIX);
	}

	private static boolean hasModel(ItemStack stack, String pathPrefix) {
		String path = modelPath(stack);
		return path != null && path.startsWith(pathPrefix);
	}

	// the model of the stack if it comes from Ravengard, null otherwise
	private static String modelPath(ItemStack stack) {
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		return model != null && model.getNamespace().equals(NAMESPACE) ? model.getPath() : null;
	}

	private static int marked(int rgb) {
		return MARKER_ALPHA << 24 | rgb & 0xFFFFFF;
	}
}
