package dev.ravennest.client.location;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

// reads the sidebar scoreboard, the only place telling that the player is in the training grounds
public final class SidebarWatcher {
	private static final String TRAINING_GROUNDS = "training grounds";

	private static boolean inTrainingGrounds;

	private SidebarWatcher() {
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(SidebarWatcher::read);
	}

	public static boolean isInTrainingGrounds() {
		return inTrainingGrounds;
	}

	private static void read(Minecraft client) {
		inTrainingGrounds = RavengardDetector.isInHub() && sidebarLines(client).stream()
			.anyMatch(line -> line.toLowerCase(Locale.ROOT).contains(TRAINING_GROUNDS));
	}

	// the title then the lines of the sidebar, without formatting
	private static List<String> sidebarLines(Minecraft client) {
		if (client.level == null) {
			return List.of();
		}
		Scoreboard scoreboard = client.level.getScoreboard();
		Objective objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
		if (objective == null) {
			return List.of();
		}

		List<String> lines = new ArrayList<>();
		lines.add(plain(objective.getDisplayName()));
		for (PlayerScoreEntry entry : scoreboard.listPlayerScores(objective)) {
			if (entry.isHidden()) {
				continue;
			}
			// the text of a line is usually in the team of its owner
			Component text = entry.display() != null ? entry.display()
				: PlayerTeam.formatNameForTeam(scoreboard.getPlayersTeam(entry.owner()), entry.ownerName());
			lines.add(plain(text));
		}
		return lines;
	}

	private static String plain(Component text) {
		return ChatFormatting.stripFormatting(text.getString());
	}
}
