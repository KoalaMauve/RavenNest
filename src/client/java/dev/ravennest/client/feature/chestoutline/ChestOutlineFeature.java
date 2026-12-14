package dev.ravennest.client.feature.chestoutline;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

// toggle the outline of normal and silver chests, and of the chest mimics looking like them
public final class ChestOutlineFeature implements Feature {
	public static final ChestOutlineFeature INSTANCE = new ChestOutlineFeature();

	private static final String NAMESPACE = "hypixel_ravengard";

	// the two item displays of a chest, the other pieces of a mimic are ignored so it looks like a chest
	private record Kind(String base, String lid) {
	}

	// mimics get the same treatment as chests, telling them apart would be an unfair advantage
	private static final List<Kind> KINDS = List.of(
		new Kind("item/gameplay/chests/normal/normal_bottom", "item/gameplay/chests/normal/normal_top"),
		new Kind("item/gameplay/chests/silver/silver_bottom", "item/gameplay/chests/silver/silver_top"),
		new Kind("entity/normal_mimic/bottom", "entity/normal_mimic/top"),
		new Kind("entity/silver_mimic/bottom", "entity/silver_mimic/top"));

	// a chest is open when its lid moved away from its base, the direction depends on its orientation
	private static final double OPEN_DISTANCE = 0.1;
	private static final double PAIRING_DISTANCE = 1.5;

	// entity ids of the pieces of the open chests, updated every tick
	private final Set<Integer> openPieces = new HashSet<>();

	private ChestOutlineFeature() {
		ClientTickEvents.END_CLIENT_TICK.register(this::findOpenChests);
	}

	@Override
	public String getId() {
		return "chest_outline";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.chest_outline";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
		openPieces.clear();
	}

	/** Whether this item display is a piece of a chest that has to be outlined. */
	public boolean shouldOutline(Display.ItemDisplay entity) {
		String path = modelPath(entity.getItemStack());
		if (path == null || KINDS.stream().noneMatch(kind -> path.equals(kind.base()) || path.equals(kind.lid()))) {
			return false;
		}
		return RavenNestConfig.HANDLER.instance().chestOutlineOpened || !openPieces.contains(entity.getId());
	}

	private void findOpenChests(Minecraft client) {
		openPieces.clear();
		if (client.level == null || !FeatureRegistry.isEnabled(this)
			|| RavenNestConfig.HANDLER.instance().chestOutlineOpened) {
			return;
		}

		List<Display.ItemDisplay> displays = new ArrayList<>();
		for (Entity entity : client.level.entitiesForRendering()) {
			if (entity instanceof Display.ItemDisplay display && modelPath(display.getItemStack()) != null) {
				displays.add(display);
			}
		}

		for (Display.ItemDisplay base : displays) {
			String basePath = modelPath(base.getItemStack());
			for (Kind kind : KINDS) {
				if (!kind.base().equals(basePath)) {
					continue;
				}
				displays.stream()
					.filter(lid -> kind.lid().equals(modelPath(lid.getItemStack())))
					.min(Comparator.comparingDouble(base::distanceToSqr))
					.filter(lid -> base.distanceToSqr(lid) < PAIRING_DISTANCE * PAIRING_DISTANCE)
					.filter(lid -> base.distanceToSqr(lid) > OPEN_DISTANCE * OPEN_DISTANCE)
					.ifPresent(lid -> {
						openPieces.add(base.getId());
						openPieces.add(lid.getId());
					});
			}
		}
	}

	// the model of the stack if it comes from Ravengard, null otherwise
	private static String modelPath(ItemStack stack) {
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		return model != null && model.getNamespace().equals(NAMESPACE) ? model.getPath() : null;
	}
}
