package dev.ravennest.client.feature.dpm;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

// tracks nearby damage text_display entities and computes a rolling DPS
public final class DamageTrackerFeature implements Feature {
	public static final DamageTrackerFeature INSTANCE = new DamageTrackerFeature();

	private static final Pattern NUMBER_PATTERN = Pattern.compile("-?\\d+(\\.\\d+)?");

	// entities currently tracked as nearby, mapped to the tick they first appeared
	private static final Map<Integer, Long> seenEntityIds = new HashMap<>();

	private record TimedDamage(long tick, double amount) {
	}

	// sliding 4s buffer of captured damage numbers
	private static final Deque<TimedDamage> damageBuffer = new ArrayDeque<>();

	static {
		ClientTickEvents.END_CLIENT_TICK.register(DamageTrackerFeature::onClientTick);
	}

	private DamageTrackerFeature() {
	}

	@Override
	public String getId() {
		return "damage_tracker_debug_log";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.damage_tracker_debug_log";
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
		seenEntityIds.clear();
		damageBuffer.clear();
	}

	public static double getCurrentDps() {
		double total = damageBuffer.stream().mapToDouble(TimedDamage::amount).sum();
		return total / windowSeconds();
	}

	private static void onClientTick(Minecraft client) {
		if (!FeatureRegistry.isActive(INSTANCE)) {
			seenEntityIds.clear();
			damageBuffer.clear();
			return;
		}

		Player player = client.player;
		if (player == null || client.level == null) return;

		long now = client.level.getGameTime();

		Vec3 eyePos = player.getEyePosition();
		Vec3 look = player.getLookAngle().normalize();

		double scanRadius = scanRadius();

		AABB searchBox = player.getBoundingBox().inflate(scanRadius);
		List<Display.TextDisplay> nearby = player.level().getEntitiesOfClass(
			Display.TextDisplay.class,
			searchBox,
			display -> player.distanceTo(display) <= scanRadius && isWithinLookCone(display, eyePos, look)
		);

		Set<Integer> currentIds = new HashSet<>();

		for (Display.TextDisplay display : nearby) {
			String text = textOf(display);
			if (!NUMBER_PATTERN.matcher(text).matches()) continue;

			int id = display.getId();
			currentIds.add(id);

			if (seenEntityIds.putIfAbsent(id, now) == null) {
				damageBuffer.addLast(new TimedDamage(now, Math.abs(Double.parseDouble(text))));
			}
		}

		// forget entities that left range so they can be logged again if they reappear
		seenEntityIds.keySet().retainAll(currentIds);

		// drop damage entries older than exactly the window, every tick
		long windowTicks = (long) (windowSeconds() * 20);
		while (!damageBuffer.isEmpty() && now - damageBuffer.peekFirst().tick() > windowTicks) {
			damageBuffer.pollFirst();
		}
	}

	private static boolean isWithinLookCone(Display.TextDisplay display, Vec3 eyePos, Vec3 look) {
		Vec3 toEntity = display.position().subtract(eyePos).normalize();
		double angleDeg = Math.toDegrees(Math.acos(Mth.clamp(look.dot(toEntity), -1.0, 1.0)));
		// config stores the full cone angle; detection uses the half-angle from the look vector
		return angleDeg <= maxAngleDegrees() / 2.0;
	}

	private static String textOf(Display.TextDisplay display) {
		Display.TextDisplay.TextRenderState state = display.textRenderState();
		return state != null ? state.text().getString() : "";
	}

	private static double scanRadius() {
		return RavenNestConfig.HANDLER.instance().dpsScanRadius;
	}

	private static double maxAngleDegrees() {
		return RavenNestConfig.HANDLER.instance().dpsMaxAngleDegrees;
	}

	private static double windowSeconds() {
		return RavenNestConfig.HANDLER.instance().dpsWindowSeconds;
	}
}
