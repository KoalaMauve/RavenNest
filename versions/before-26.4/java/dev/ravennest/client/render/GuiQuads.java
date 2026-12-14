package dev.ravennest.client.render;

import dev.ravennest.client.RavenNestClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

// Solid rectangles, to use instead of GuiGraphicsExtractor.fill. Since 26.3 the whole GUI shares one
// vertex buffer: the smaller vertices of fill shift the ones drawn after it, which breaks the resource
// pack shaders of Ravengard that rely on the vertex index (health bar). Textured quads keep the alignment.
public final class GuiQuads {
	private static final Identifier WHITE = RavenNestClient.id("white");

	private GuiQuads() {
	}

	public static void fill(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, int color) {
		guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, WHITE, x, y, width, height, color);
	}
}
