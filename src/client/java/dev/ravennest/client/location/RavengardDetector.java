package dev.ravennest.client.location;

import dev.ravennest.client.RavenNestClient;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.hypixel.modapi.HypixelModAPI;
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket;

// tracks whether the player is in Ravengard, from the location the Hypixel server sends on each server change
public final class RavengardDetector {
	// the hub and the solo and trio instances
	private static final String MODE_PREFIX = "RAVENGARD_";
	private static final String HUB_MODE = "RAVENGARD_HUB";

	private static volatile boolean inRavengard;
	private static volatile boolean inHub;

	private RavengardDetector() {
	}

	public static void init() {
		HypixelModAPI api = HypixelModAPI.getInstance();
		api.subscribeToEventPacket(ClientboundLocationPacket.class);
		api.createHandler(ClientboundLocationPacket.class, packet -> {
				String mode = packet.getMode().orElse("");
				inRavengard = mode.startsWith(MODE_PREFIX);
				inHub = mode.equals(HUB_MODE);
			})
			.onError(error -> {
				inRavengard = false;
				inHub = false;
				RavenNestClient.LOGGER.warn("Could not get the location from Hypixel: {}", error);
			});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			inRavengard = false;
			inHub = false;
		});
	}

	// to be checked when acting, the player changes server during a session
	public static boolean isInRavengard() {
		return inRavengard;
	}

	public static boolean isInHub() {
		return inHub;
	}
}
