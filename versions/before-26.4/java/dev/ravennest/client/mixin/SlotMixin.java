package dev.ravennest.client.mixin;

import dev.ravennest.client.feature.crafting.CraftingBackgroundRenderer;
import dev.ravennest.client.feature.rarity.ItemRarityBackgroundRenderer;
import dev.ravennest.client.feature.rarity.ItemRarityFeature;
import dev.ravennest.client.feature.sellprice.ItemSellPriceRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class SlotMixin {
	@Inject(method = "extractSlot", at = @At("HEAD"))
	private void ravennest$renderRarityBackground(GuiGraphicsExtractor guiGraphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
		if (!CraftingBackgroundRenderer.render(guiGraphics, slot.x, slot.y, slot) && ItemRarityFeature.isEnabled()) {
			ItemRarityBackgroundRenderer.render(guiGraphics, slot);
		}
	}

	// render the item without the rarity layer of the resource pack when the background is replaced
	@Redirect(
		method = "extractSlot",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/inventory/Slot;getItem()Lnet/minecraft/world/item/ItemStack;",
			ordinal = 0
		)
	)
	private ItemStack ravennest$getDisplayStack(Slot slot) {
		return CraftingBackgroundRenderer.getDisplayStack(slot);
	}

	// redirect vanilla itemDecorations (stack numbers) to control & replace it by a custom text renderer
	@Redirect(
		method = "extractSlot",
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
