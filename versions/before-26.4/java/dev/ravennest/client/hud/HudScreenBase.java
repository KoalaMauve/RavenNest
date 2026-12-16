package dev.ravennest.client.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

// Screen without the vanilla background. The rendering signatures depend on the Minecraft version.
abstract class HudScreenBase extends Screen {
	protected HudScreenBase(Component title) {
		super(title);
	}

	// drawn below the buttons
	protected abstract void extractHud(GuiGraphicsExtractor guiGraphics);

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		extractHud(guiGraphics);
		super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
	}

	// the vanilla one uses fill, see GuiQuads
	@Override
	public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
	}
}
