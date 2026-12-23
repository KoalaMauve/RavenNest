package dev.ravennest.client.mixin;

import dev.ravennest.client.feature.hideeffects.HideEffectsFeature;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

// the effects stay applied (hasEffect, getEffect: jump boost, night vision...), only the lists read to display them are emptied.
// on the client, these lists are only read by the HUD, the inventory and mods like Lunar's potion effects
@Mixin(LivingEntity.class)
public abstract class HideEffectsMixin {
	@Inject(method = "getActiveEffects", at = @At("HEAD"), cancellable = true)
	private void ravennest$hideEffects(CallbackInfoReturnable<Collection<MobEffectInstance>> cir) {
		if (ravennest$shouldHide()) {
			cir.setReturnValue(List.of());
		}
	}

	@Inject(method = "getActiveEffectsMap", at = @At("HEAD"), cancellable = true)
	private void ravennest$hideEffectsMap(CallbackInfoReturnable<Map<Holder<MobEffect>, MobEffectInstance>> cir) {
		if (ravennest$shouldHide()) {
			cir.setReturnValue(Map.of());
		}
	}

	private boolean ravennest$shouldHide() {
		return (Object) this instanceof LocalPlayer && HideEffectsFeature.INSTANCE.shouldHide();
	}
}
