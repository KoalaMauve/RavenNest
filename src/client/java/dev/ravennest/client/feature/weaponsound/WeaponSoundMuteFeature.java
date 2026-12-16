package dev.ravennest.client.feature.weaponsound;

import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.location.RavengardDetector;
import dev.ravennest.client.location.SidebarWatcher;
import net.minecraft.resources.Identifier;

// mutes the weapon swing sounds in the hub, except in the training grounds
public final class WeaponSoundMuteFeature implements Feature {
	public static final WeaponSoundMuteFeature INSTANCE = new WeaponSoundMuteFeature();

	private static final String NAMESPACE = "hypixel_ravengard";

	private WeaponSoundMuteFeature() {
	}

	@Override
	public String getId() {
		return "hub_weapon_sound_mute";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.hub_weapon_sound_mute";
	}

	@Override
	public boolean isEnabledByDefault() {
		return false;
	}

	// only the swings: drawing, sheathing and bow sounds stay audible
	public static boolean isSwing(Identifier sound) {
		return sound.getNamespace().equals(NAMESPACE)
			&& sound.getPath().startsWith("item.")
			&& sound.getPath().endsWith(".swing");
	}

	public boolean shouldMute(Identifier sound) {
		return isSwing(sound) && FeatureRegistry.isActive(this)
			&& RavengardDetector.isInHub() && !SidebarWatcher.isInTrainingGrounds();
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}
}
