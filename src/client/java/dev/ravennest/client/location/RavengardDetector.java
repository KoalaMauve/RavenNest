package dev.ravennest.client.location;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import dev.ravennest.client.RavenNestClient;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.hypixel.modapi.HypixelModAPI;
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket;

// tracks whether the player is in Ravengard, from the location the Hypixel server sends on each server change
public final class RavengardDetector {
	// the hub and the solo and trio instances
	private static final String MODE_PREFIX = "RAVENGARD_";
	private static final String HUB_MODE = "RAVENGARD_HUB";

	private static final Set<String> DUNGEON_MODES = Set.of("RAVENGARD_DUNGEON", "RAVENGARD_DUNGEON_TRIO");

	private static final List<Runnable> CHANGE_LISTENERS = new ArrayList<>();

	private static volatile boolean inRavengard;
	private static volatile boolean inHub;
	private static volatile boolean inDungeon;

	private RavengardDetector() {
	}

	public static void init() {
		HypixelModAPI api = HypixelModAPI.getInstance();
		api.subscribeToEventPacket(ClientboundLocationPacket.class);
		api.createHandler(ClientboundLocationPacket.class, packet -> {
				String mode = packet.getMode().orElse("");
				inRavengard = mode.startsWith(MODE_PREFIX);
				inHub = mode.equals(HUB_MODE);
				inDungeon = DUNGEON_MODES.contains(mode);
				CHANGE_LISTENERS.forEach(Runnable::run);
			})
			.onError(error -> {
				inRavengard = false;
				inHub = false;
				inDungeon = false;
				RavenNestClient.LOGGER.warn("Could not get the location from Hypixel: {}", error);
			});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			inRavengard = false;
			inHub = false;
			inDungeon = false;
			CHANGE_LISTENERS.forEach(Runnable::run);
		});
	}

	// called on each server change and on disconnect, possibly outside of the client thread
	public static void onLocationChange(Runnable listener) {
		CHANGE_LISTENERS.add(listener);
	}

	// to be checked when acting, the player changes server during a session
	public static boolean isInRavengard() {
		return inRavengard;
	}

	public static boolean isInHub() {
		return inHub;
	}

	public static boolean isInDungeon() {
		return inDungeon;
	}
}
