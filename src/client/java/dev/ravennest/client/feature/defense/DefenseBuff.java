package dev.ravennest.client.feature.defense;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import dev.ravennest.client.RavenNestClient;
import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.location.RavengardDetector;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

// temporary defense buff of the abilities, started by the chat message of the server, in dungeons only
public final class DefenseBuff {
	private static final Pattern USED = Pattern.compile("^You used your (.+) ability!$");
	private static final Pattern PERCENT =
		Pattern.compile("defense\\s+by\\s+(\\d+(?:\\.\\d+)?)%", Pattern.CASE_INSENSITIVE);
	private static final Pattern DURATION =
		Pattern.compile("\\bfor\\s+(\\d+(?:\\.\\d+)?)\\s*s(?:ec(?:ond)?s?)?\\b", Pattern.CASE_INSENSITIVE);
	// the item name starts with an invisible character of the resource pack, before "Ability: "
	private static final Pattern NAME_PREFIX = Pattern.compile("^[^\\p{L}]*(?:Ability:\\s*)?");

	// the slots of the inventory menu holding the abilities, used with the drop and swap keys
	private static final int[] ABILITY_SLOTS = {1, 4};

	// from the wiki, used when the lore can not be read
	private static final Map<String, Values> FALLBACK = Map.of(
		"Sentinel", new Values(30, 10),
		"Overcharge", new Values(20, 10));

	private record Values(double percent, double seconds) {
	}

	public record Active(double percent, long remainingNanos) {
		public long remainingSecondsRoundedUp() {
			return Math.ceilDiv(remainingNanos, 1_000_000_000L);
		}
	}

	// each ability belongs to a different class, so there is only one buff at a time
	// the ability of the running buff, or null
	private static String ability;
	private static double percent;
	private static long endNanos;

	private DefenseBuff() {
	}

	public static void init() {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> onMessage(message.getString()));
		RavengardDetector.onLocationChange(() -> Minecraft.getInstance().execute(DefenseBuff::clear));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			// a dead player may be turned into a spectator instead of dying
			LocalPlayer player = client.player;
			if (player == null || player.isDeadOrDying() || player.isSpectator()) {
				clear();
			}
		});
	}

	// the running buff, or null. The options are checked here, so that changing them applies to the running buff
	public static Active current() {
		if (ability == null || !isCounted(ability)) {
			return null;
		}
		long remaining = endNanos - System.nanoTime();
		if (remaining <= 0) {
			clear();
			return null;
		}
		return new Active(percent, remaining);
	}

	private static boolean isCounted(String name) {
		RavenNestConfig config = RavenNestConfig.HANDLER.instance();
		return name.equals("Sentinel") ? config.defenseSentinelBuff : config.defenseOverchargeBuff;
	}

	private static void clear() {
		ability = null;
	}

	private static void onMessage(String message) {
		if (!RavengardDetector.isInDungeon()) {
			return;
		}
		Matcher used = USED.matcher(ChatFormatting.stripFormatting(message));
		if (!used.matches()) {
			return;
		}

		String name = used.group(1);
		Values fallback = FALLBACK.get(name);
		if (fallback == null) {
			return;
		}

		// read on activation: the inventory may not be there when joining, and the ability may change
		String lore = abilityLore(name);

		percent = read(PERCENT, lore, fallback.percent(), name + " defense");
		double seconds = read(DURATION, lore, fallback.seconds(), name + " duration");
		endNanos = System.nanoTime() + (long) (seconds * 1_000_000_000L);
		ability = name;
	}

	// the lines are joined, so that a sentence cut between two of them can be read. Empty if the item is not found
	private static String abilityLore(String name) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return "";
		}
		for (int slot : ABILITY_SLOTS) {
			ItemStack stack = player.inventoryMenu.getSlot(slot).getItem();
			String itemName = ChatFormatting.stripFormatting(stack.getHoverName().getString());
			ItemLore lore = stack.get(DataComponents.LORE);
			if (lore != null && NAME_PREFIX.matcher(itemName).replaceFirst("").strip().equals(name)) {
				return lore.lines().stream()
					.map(line -> ChatFormatting.stripFormatting(line.getString()))
					.collect(Collectors.joining(" "));
			}
		}
		return "";
	}

	private static double read(Pattern pattern, String lore, double fallback, String what) {
		Matcher matcher = pattern.matcher(lore);
		if (matcher.find()) {
			return Double.parseDouble(matcher.group(1));
		}
		RavenNestClient.LOGGER.warn("Could not read the {} from the lore, using {}", what, fallback);
		return fallback;
	}
}
