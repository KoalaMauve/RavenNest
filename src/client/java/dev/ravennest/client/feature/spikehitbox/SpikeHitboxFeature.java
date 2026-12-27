package dev.ravennest.client.feature.spikehitbox;

import java.util.ArrayList;
import java.util.List;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.render.HitboxRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;

// shows the hitbox of the bone spikes of the skeleton warrior
public final class SpikeHitboxFeature implements Feature {
	public static final SpikeHitboxFeature INSTANCE = new SpikeHitboxFeature();

	private static final String NAMESPACE = "hypixel_ravengard";
	private static final String SPIKE_PATH = "item/gameplay/entity/splinter";

	// each spike gets an interaction under its model once it has come out of the ground
	private static final double HORIZONTAL_DISTANCE = 0.3;
	private static final double VERTICAL_DISTANCE = 1.0;

	private SpikeHitboxFeature() {
		ClientTickEvents.END_CLIENT_TICK.register(this::draw);
	}

	@Override
	public String getId() {
		return "spike_hitbox";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.spike_hitbox";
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

		List<Entity> spikes = new ArrayList<>();
		List<Interaction> interactions = new ArrayList<>();
		for (Entity entity : client.level.entitiesForRendering()) {
			if (entity instanceof Display.ItemDisplay display && isSpike(display)) {
				spikes.add(display);
			} else if (entity instanceof Interaction interaction) {
				interactions.add(interaction);
			}
		}

		RavenNestConfig config = RavenNestConfig.HANDLER.instance();
		for (Interaction interaction : interactions) {
			if (spikes.stream().anyMatch(spike -> isAbove(spike, interaction))) {
				HitboxRenderer.draw(interaction, config.spikeHitboxColor, config.spikeHitboxSolid);
			}
		}
	}

	private static boolean isAbove(Entity spike, Interaction interaction) {
		double x = spike.getX() - interaction.getX();
		double z = spike.getZ() - interaction.getZ();
		return x * x + z * z <= HORIZONTAL_DISTANCE * HORIZONTAL_DISTANCE
			&& Math.abs(spike.getY() - interaction.getY()) <= VERTICAL_DISTANCE;
	}

	private static boolean isSpike(Display.ItemDisplay display) {
		Identifier model = display.getItemStack().get(DataComponents.ITEM_MODEL);
		return model != null && model.getNamespace().equals(NAMESPACE) && model.getPath().equals(SPIKE_PATH);
	}
}
