package dev.ravennest.client.feature.weaponcharge;

import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Items;

// charge of the held bow, drawn by WeaponChargeWidget
public final class BowChargeFeature implements Feature {
	public static final BowChargeFeature INSTANCE = new BowChargeFeature();

	private BowChargeFeature() {
	}

	@Override
	public String getId() {
		return "bow_charge";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.bow_charge";
	}

	// whether the bar is in use: enabled, in Ravengard, with a bow in either hand
	public boolean isHoldingBow() {
		LocalPlayer player = Minecraft.getInstance().player;
		return FeatureRegistry.isActive(this) && player != null && player.isHolding(Items.BOW);
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
