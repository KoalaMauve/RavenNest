package dev.ravennest.client.feature.doorhitbox;

import java.util.HashSet;
import java.util.Set;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.render.HitboxRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.level.block.Blocks;

// shows the area around the open doors that stops arrows, given by their interaction entities
public final class DoorHitboxFeature implements Feature {
	public static final DoorHitboxFeature INSTANCE = new DoorHitboxFeature();

	private static final String NAMESPACE = "hypixel_ravengard";
	private static final String DOOR_PATH = "item/gameplay/doors/";

	// how far from a door its interaction can be
	private static final double INTERACTION_DISTANCE = 1.5;
	private static final double INTERACTION_HEIGHT_DIFFERENCE = 2.0;
	private static final float INTERACTION_WIDTH = 1.05F;
	private static final float INTERACTION_HEIGHT = 3.0F;
	private static final float SIZE_TOLERANCE = 0.01F;
	// only the doors this close to the player are drawn
	private static final double DRAW_DISTANCE = 32.0;

	// positions of the doors seen in the current level, kept in case opening a door removes its display
	private final Set<BlockPos> doors = new HashSet<>();
	private ClientLevel level;

	private DoorHitboxFeature() {
		ClientTickEvents.END_CLIENT_TICK.register(this::draw);
	}

	@Override
	public String getId() {
		return "door_hitbox";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.door_hitbox";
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
		doors.clear();
	}

	private void draw(Minecraft client) {
		if (client.level != level) {
			level = client.level;
			doors.clear();
		}
		if (level == null || client.player == null || !FeatureRegistry.isActive(this)) {
			return;
		}

		for (Entity entity : level.entitiesForRendering()) {
			if (entity instanceof Display.ItemDisplay display && isDoor(display)) {
				doors.add(display.blockPosition());
			}
		}

		Set<BlockPos> nearby = new HashSet<>();
		for (BlockPos door : doors) {
			if (door.closerToCenterThan(client.player.position(), DRAW_DISTANCE)) {
				nearby.add(door);
			}
		}
		drawHitboxes(nearby);
	}

	private void drawHitboxes(Set<BlockPos> nearby) {
		RavenNestConfig config = RavenNestConfig.HANDLER.instance();
		for (Entity entity : level.entitiesForRendering()) {
			if (entity instanceof Interaction interaction && isDoorInteraction(interaction)
				&& !isClosed(interaction) && nearby.stream().anyMatch(door -> isNextTo(interaction, door))) {
				// with the margin: arrows stop before reaching the interaction
				HitboxRenderer.draw(interaction, config.doorHitboxOutlineColor, config.doorHitboxSolid);
			}
		}
	}

	// mobs walking through a door have interactions too: theirs ride another entity and have another size
	private static boolean isDoorInteraction(Interaction interaction) {
		return !interaction.isPassenger()
			&& Math.abs(interaction.getBbWidth() - INTERACTION_WIDTH) < SIZE_TOLERANCE
			&& Math.abs(interaction.getBbHeight() - INTERACTION_HEIGHT) < SIZE_TOLERANCE;
	}

	// a closed door is filled with barrier blocks where its interactions stand, opening it removes them
	private boolean isClosed(Interaction interaction) {
		return level.getBlockState(interaction.blockPosition()).is(Blocks.BARRIER);
	}

	private static boolean isNextTo(Interaction interaction, BlockPos door) {
		double x = interaction.getX() - (door.getX() + 0.5);
		double z = interaction.getZ() - (door.getZ() + 0.5);
		return x * x + z * z <= INTERACTION_DISTANCE * INTERACTION_DISTANCE
			&& Math.abs(interaction.getY() - door.getY()) <= INTERACTION_HEIGHT_DIFFERENCE;
	}

	private static boolean isDoor(Display.ItemDisplay display) {
		Identifier model = display.getItemStack().get(DataComponents.ITEM_MODEL);
		return model != null && model.getNamespace().equals(NAMESPACE) && model.getPath().startsWith(DOOR_PATH);
	}
}
