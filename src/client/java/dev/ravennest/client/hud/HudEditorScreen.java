package dev.ravennest.client.hud;

import static dev.ravennest.client.hud.HudPlacement.MAX_SCALE;
import static dev.ravennest.client.hud.HudPlacement.MIN_SCALE;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import dev.ravennest.client.config.RavenNestConfig;
import dev.ravennest.client.render.GuiQuads;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

// Move the HUD elements by drag and drop, resize them with the mouse wheel
public class HudEditorScreen extends HudScreenBase {
	private static final float SCALE_STEP = 0.1F;

	private HudWidget selected;
	// where the mouse grabbed the element, relative to its top left corner
	private double grabX;
	private double grabY;

	public HudEditorScreen() {
		super(Component.translatable("ravennest.hud.title"));
	}

	@Override
	protected void init() {
		int buttonWidth = 80;
		int left = width / 2 - buttonWidth - 2;
		int top = height - 26;

		addRenderableWidget(Button.builder(Component.translatable("ravennest.hud.reset"), button -> resetAll())
			.bounds(left, top, buttonWidth, 20)
			.build());
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
			.bounds(left + buttonWidth + 4, top, buttonWidth, 20)
			.build());
	}

	@Override
	protected void extractHud(GuiGraphicsExtractor guiGraphics) {
		GuiQuads.fill(guiGraphics, 0, 0, width, height, 0x60000000);
		guiGraphics.centeredText(font, Component.translatable("ravennest.hud.help"), width / 2, height - 40, 0xFFFFFFFF);

		for (HudWidget widget : HudManager.enabledWidgets()) {
			HudManager.safely(widget, () -> {
				HudManager.Bounds bounds = HudManager.bounds(widget, font, width, height);
				HudManager.draw(guiGraphics, font, widget, bounds);
				renderFrame(guiGraphics, bounds, widget == selected ? 0xFFFFFF55 : 0x80FFFFFF);
			});
		}
	}

	// drawn with GuiQuads, see its comment
	private static void renderFrame(GuiGraphicsExtractor guiGraphics, HudManager.Bounds bounds, int color) {
		int left = bounds.x() - 1;
		int top = bounds.y() - 1;
		int right = bounds.x() + bounds.width();
		int bottom = bounds.y() + bounds.height();

		GuiQuads.fill(guiGraphics, left, top, right - left + 1, 1, color);
		GuiQuads.fill(guiGraphics, left, bottom, right - left + 1, 1, color);
		GuiQuads.fill(guiGraphics, left, top + 1, 1, bottom - top - 1, color);
		GuiQuads.fill(guiGraphics, right, top + 1, 1, bottom - top - 1, color);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
			return false;
		}

		HudWidget widget = widgetAt(event.x(), event.y());
		if (widget == null) {
			return false;
		}

		HudManager.safely(widget, () -> {
			HudManager.Bounds bounds = HudManager.bounds(widget, font, width, height);
			selected = widget;
			grabX = event.x() - bounds.x();
			grabY = event.y() - bounds.y();
		});
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (selected == null) {
			return super.mouseDragged(event, dragX, dragY);
		}

		HudWidget widget = selected;
		HudManager.safely(widget, () -> moveTo(widget, event.x() - grabX, event.y() - grabY));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		selected = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		HudWidget widget = widgetAt(mouseX, mouseY);
		if (widget == null || vertical == 0) {
			return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
		}

		HudManager.safely(widget, () -> {
			HudManager.Bounds bounds = HudManager.bounds(widget, font, width, height);
			HudPlacement placement = widget.placement();
			placement.scale = Math.clamp(
				placement.scale + (float) Math.signum(vertical) * SCALE_STEP, MIN_SCALE, MAX_SCALE);
			// saved first: moveTo reads it again to get the new size
			widget.savePlacement(placement);
			// keeps the top left corner in place
			moveTo(widget, bounds.x(), bounds.y());
		});
		return true;
	}

	@Override
	public void removed() {
		RavenNestConfig.HANDLER.save();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	// the topmost element under the mouse, or null
	private HudWidget widgetAt(double mouseX, double mouseY) {
		List<HudWidget> widgets = HudManager.enabledWidgets();
		HudWidget[] found = new HudWidget[1];

		// the last one is drawn on top
		for (int i = widgets.size() - 1; i >= 0 && found[0] == null; i--) {
			HudWidget widget = widgets.get(i);
			HudManager.safely(widget, () -> {
				if (HudManager.bounds(widget, font, width, height).contains(mouseX, mouseY)) {
					found[0] = widget;
				}
			});
		}
		return found[0];
	}

	// move the top left corner of the element, kept on screen
	private void moveTo(HudWidget widget, double x, double y) {
		HudManager.Bounds bounds = HudManager.bounds(widget, font, width, height);
		HudPlacement placement = widget.placement();
		placement.x = fraction(x, width - bounds.width());
		placement.y = fraction(y, height - bounds.height());
		widget.savePlacement(placement);
	}

	private static float fraction(double position, int freeSpace) {
		return freeSpace <= 0 ? 0.0F : (float) Math.clamp(position / freeSpace, 0.0, 1.0);
	}

	private void resetAll() {
		HudManager.enabledWidgets().forEach(HudWidget::resetPlacement);
	}
}
