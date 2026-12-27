package dev.ravennest.client.feature.doorhitbox;

import java.util.HashSet;
import java.util.Set;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.Blocks;

// shows the area around the open doors that stops arrows, given by their tall interaction entities
public final class DoorHitboxFeature implements Feature {
	public static final DoorHitboxFeature INSTANCE = new DoorHitboxFeature();

	private static final String NAMESPACE = "hypixel_ravengard";
	private static final String DOOR_PATH = "item/gameplay/doors/";

	// how far from a door its interaction can be, and its minimum height: chests and trinkets have smaller ones
	private static final double INTERACTION_DISTANCE = 1.5;
	private static final double INTERACTION_HEIGHT_DIFFERENCE = 2.0;
	private static final float INTERACTION_HEIGHT = 2.0F;
	// only the doors this close to the player are drawn
	private static final double DRAW_DISTANCE = 32.0;

	// see-through, so what stands behind a filled hitbox stays visible
	private static final int FILL_ALPHA = 0x59000000;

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
		GizmoStyle style = style();
		for (Entity entity : level.entitiesForRendering()) {
			if (entity instanceof Interaction interaction && interaction.getBbHeight() >= INTERACTION_HEIGHT
				&& !isClosed(interaction) && nearby.stream().anyMatch(door -> isNextTo(interaction, door))) {
				// arrows stop before reaching the interaction: the game widens the targets of projectiles
				Gizmos.cuboid(interaction.getBoundingBox().inflate(ProjectileUtil.DEFAULT_ENTITY_HIT_RESULT_MARGIN), style);
			}
		}
	}

	private static GizmoStyle style() {
		RavenNestConfig config = RavenNestConfig.HANDLER.instance();
		GizmoStyle outline = GizmoStyle.stroke(0xFF000000 | config.doorHitboxOutlineColor);
		if (!config.doorHitboxSolid) {
			return outline;
		}
		return GizmoStyle.strokeAndFill(outline.stroke(), outline.strokeWidth(), FILL_ALPHA | config.doorHitboxOutlineColor);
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
