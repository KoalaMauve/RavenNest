package dev.ravennest.client.render;

import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.projectile.ProjectileUtil;

// the box of an interaction entity, depth tested against the world
public final class HitboxRenderer {
	// see-through, so what stands behind a filled hitbox stays visible
	private static final int FILL_ALPHA = 0x59000000;

	private HitboxRenderer() {
	}

	/** Draws the hitbox widened by the margin the game gives to the targets of projectiles. Call it every tick. */
	public static void draw(Interaction interaction, int rgb, boolean solid) {
		GizmoStyle style = GizmoStyle.stroke(0xFF000000 | rgb);
		if (solid) {
			style = GizmoStyle.strokeAndFill(style.stroke(), style.strokeWidth(), FILL_ALPHA | rgb);
		}
		Gizmos.cuboid(interaction.getBoundingBox().inflate(ProjectileUtil.DEFAULT_ENTITY_HIT_RESULT_MARGIN), style);
	}
}
