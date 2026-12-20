package dev.ravennest.client.feature.weaponcharge;

import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

// recharge of the held staff, orb or tome, drawn by WeaponChargeWidget
public final class MagicReloadFeature implements Feature {
	public static final MagicReloadFeature INSTANCE = new MagicReloadFeature();

	private MagicReloadFeature() {
		WeaponRecharge.init();
	}

	@Override
	public String getId() {
		return "magic_weapon_reload";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.magic_weapon_reload";
	}

	// whether the bar is in use: enabled, in Ravengard, with a staff, orb or tome in either hand
	public boolean isHoldingMagicWeapon() {
		LocalPlayer player = Minecraft.getInstance().player;
		return FeatureRegistry.isActive(this) && player != null && player.isHolding(WeaponRecharge::isRechargeWeapon);
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
