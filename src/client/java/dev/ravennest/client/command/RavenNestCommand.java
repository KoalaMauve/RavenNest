package dev.ravennest.client.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import dev.ravennest.client.config.RavenNestConfigScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;

public class RavenNestCommand {
	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registryAccess) {
		dispatcher.register(rootCommand("ravennest"));
		dispatcher.register(rootCommand("rn"));
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> rootCommand(String name) {
		return ClientCommands.literal(name)
			.executes(ctx -> openConfigScreen())
			.then(ClientCommands.literal("config")
				.executes(ctx -> openConfigScreen()));
	}

	private static int openConfigScreen() {
		Minecraft client = Minecraft.getInstance();
		// add to queue to avoid insta close due to chat closing
		client.execute(() -> client.gui.setScreen(RavenNestConfigScreen.create(client.gui.screen())));
		return 1;
	}
}
