package dev.ravennest.client.render;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.weaponcharge.WeaponRecharge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;

// the box of an interaction entity, depth tested against the world, shown to who can shoot at it
public final class HitboxRenderer {
	// see-through, so what stands behind a filled hitbox stays visible
	private static final int FILL_ALPHA = 0x59000000;

	private HitboxRenderer() {
	}

	// a bow, staff, orb or tome, in either hand
	private static boolean isHoldingRangedWeapon() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && (player.isHolding(Items.BOW) || player.isHolding(WeaponRecharge::isRechargeWeapon));
	}

	/**
	 * Draws the hitbox widened by the margin the game gives to the targets of projectiles. Call it every tick.
	 * Nothing is drawn without a ranged weapon in hand, unless the player asked to always show the hitboxes.
	 */
	public static void draw(Interaction interaction, int rgb, boolean solid) {
		if (!RavenNestConfig.HANDLER.instance().projectileHitboxAlwaysShow && !isHoldingRangedWeapon()) {
			return;
		}

		GizmoStyle style = GizmoStyle.stroke(0xFF000000 | rgb);
		if (solid) {
			style = GizmoStyle.strokeAndFill(style.stroke(), style.strokeWidth(), FILL_ALPHA | rgb);
		}
		Gizmos.cuboid(interaction.getBoundingBox().inflate(ProjectileUtil.DEFAULT_ENTITY_HIT_RESULT_MARGIN), style);
	}
}
