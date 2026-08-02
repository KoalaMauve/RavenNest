package dev.ravennest.client.debug;

import dev.ravennest.client.utils.RavengardUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public final class DebugEntryAutoController {
	private static boolean initialized;
	private static boolean wasInRavengard;

	private DebugEntryAutoController() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(DebugEntryAutoController::onClientTick);
	}

	private static void onClientTick(Minecraft client) {
		if (client.debugEntries == null) {
			return;
		}

		boolean isInRavengard = RavengardUtils.isInRavengard();

		if (!initialized) {
			initialized = true;
			wasInRavengard = isInRavengard;
			DebugEntryHelper.setEntityHitboxesEnabled(isInRavengard);
			return;
		}

		if (isInRavengard != wasInRavengard) {
			wasInRavengard = isInRavengard;
			DebugEntryHelper.setEntityHitboxesEnabled(isInRavengard);
		}
	}
}