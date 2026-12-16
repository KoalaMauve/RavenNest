package dev.ravennest.client.hud;

import java.util.function.Consumer;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

// Registration of a HUD renderer, whose signature depends on the Minecraft version
final class HudHooks {
	private HudHooks() {
	}

	static void addLast(Identifier id, Consumer<GuiGraphicsExtractor> renderer) {
		HudElementRegistry.addLast(id, (guiGraphics, deltaTracker) -> renderer.accept(guiGraphics));
	}
}
