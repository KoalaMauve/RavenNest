package dev.ravennest.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.ravennest.client.feature.weaponcharge.WeaponChargeWidget;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// hides the vanilla attack indicator, under the crosshair or next to the hotbar, when the weapon charge bar replaces it
@Mixin(Hud.class)
public abstract class AttackIndicatorMixin {
	// matches every option read by these methods, only the attack indicator one is changed
	@ModifyExpressionValue(
		method = {"extractCrosshair", "extractItemHotbar"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
	private Object ravennest$hideAttackIndicator(Object value) {
		if (value instanceof AttackIndicatorStatus && WeaponChargeWidget.isInUse()) {
			return AttackIndicatorStatus.OFF;
		}
		return value;
	}
}
