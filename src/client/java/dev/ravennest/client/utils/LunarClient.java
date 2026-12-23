package dev.ravennest.client.utils;

// detects if the game runs in Lunar Client
public final class LunarClient {
	// classes of its launcher whose names are not obfuscated, looked up without loading them
	private static final String[] MARKERS = {
		"com/moonsworth/lunar/genesis/Genesis.class",
		"com/moonsworth/lunar/ichor/api/IchorAPI.class"
	};

	private static final boolean RUNNING = detect();

	private LunarClient() {
	}

	public static boolean isRunning() {
		return RUNNING;
	}

	private static boolean detect() {
		ClassLoader loader = LunarClient.class.getClassLoader();
		for (String marker : MARKERS) {
			if (loader.getResource(marker) != null || ClassLoader.getSystemResource(marker) != null) {
				return true;
			}
		}
		return false;
	}
}
