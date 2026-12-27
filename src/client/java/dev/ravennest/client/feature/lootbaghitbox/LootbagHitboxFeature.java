package dev.ravennest.client.feature.lootbaghitbox;

import java.util.ArrayList;
import java.util.List;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.outline.OccludedOutline;
import dev.ravennest.client.render.HitboxRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;

// shows the hitbox of the lootbags on the ground, closed or open
public final class LootbagHitboxFeature implements Feature {
	public static final LootbagHitboxFeature INSTANCE = new LootbagHitboxFeature();

	// a lootbag has its interaction under its model, half a block lower
	private static final double HORIZONTAL_DISTANCE = 0.1;
	private static final double VERTICAL_DISTANCE = 0.6;

	private LootbagHitboxFeature() {
		ClientTickEvents.END_CLIENT_TICK.register(this::draw);
	}

	@Override
	public String getId() {
		return "lootbag_hitbox";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.lootbag_hitbox";
	}

	@Override
	public boolean isEnabledByDefault() {
		return false;
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}

	private void draw(Minecraft client) {
		if (client.level == null || !FeatureRegistry.isActive(this)) {
			return;
		}

		List<Entity> lootbags = new ArrayList<>();
		List<Interaction> interactions = new ArrayList<>();
		for (Entity entity : client.level.entitiesForRendering()) {
			if (entity instanceof Display.ItemDisplay display && OccludedOutline.isLootbag(display.getItemStack())) {
				lootbags.add(display);
			} else if (entity instanceof Interaction interaction && !interaction.isPassenger()) {
				// the interactions riding another entity belong to mobs
				interactions.add(interaction);
			}
		}

		RavenNestConfig config = RavenNestConfig.HANDLER.instance();
		for (Interaction interaction : interactions) {
			if (lootbags.stream().anyMatch(lootbag -> isAbove(lootbag, interaction))) {
				HitboxRenderer.draw(interaction, config.lootbagHitboxColor, config.lootbagHitboxSolid);
			}
		}
	}

	private static boolean isAbove(Entity lootbag, Interaction interaction) {
		double x = lootbag.getX() - interaction.getX();
		double z = lootbag.getZ() - interaction.getZ();
		return x * x + z * z <= HORIZONTAL_DISTANCE * HORIZONTAL_DISTANCE
			&& Math.abs(lootbag.getY() - interaction.getY()) <= VERTICAL_DISTANCE;
	}
}
