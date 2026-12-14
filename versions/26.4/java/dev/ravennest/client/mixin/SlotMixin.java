package dev.ravennest.client.mixin;

import dev.ravennest.client.feature.rarity.ItemRarityBackgroundRenderer;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import dev.ravennest.client.feature.sellprice.ItemSellPriceRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// since 26.4, inventory slots are widgets
@Mixin(SlotWidget.class)
public abstract class SlotMixin {
	@Shadow
	@Final
	private Slot slot;

	// drawn over the back highlight and under the item, as in the previous versions
	@Inject(
		method = "extractWidgetRenderState",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;extractSlotHighlight(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;)V",
			ordinal = 0,
			shift = At.Shift.AFTER
		)
	)
	private void ravennest$renderRarityBackground(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
		if (ItemRarityFeature.isInventoryEnabled()) {
			SlotWidget widget = (SlotWidget) (Object) this;
			ItemRarityBackgroundRenderer.render(guiGraphics, widget.getX() + 1, widget.getY() + 1, this.slot.getItem());
		}
	}

	// redirect vanilla itemDecorations (stack numbers) to control & replace it by a custom text renderer
	@Redirect(
		method = "extractWidgetRenderState",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"
		)
	)
	private void ravennest$renderSellPriceAtVanillaLayer(
		GuiGraphicsExtractor guiGraphics,
		Font font,
		ItemStack stack,
		int x,
		int y,
		String text
	) {
		ItemSellPriceRenderer.renderDecorations(guiGraphics, font, stack, x, y, text);
	}
}
