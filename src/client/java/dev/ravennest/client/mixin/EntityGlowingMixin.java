package dev.ravennest.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.ravennest.client.feature.outline.OccludedOutline;
import dev.ravennest.client.utils.LunarClient;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * In Lunar Client only, outlined displays count as glowing. Lunar bakes the entities that stay still and do not glow
 * into cached geometry ("turbo entities"), then stops rendering them as entities: their outline would vanish, or
 * only show on some pieces. ItemDisplayRendererMixin still picks the outline color.
 */
@Mixin(Entity.class)
public abstract class EntityGlowingMixin {
	@ModifyReturnValue(method = "isCurrentlyGlowing", at = @At("RETURN"))
	private boolean ravennest$outlinedDisplayGlows(boolean glowing) {
		return glowing || LunarClient.isRunning() && (Object) this instanceof Display.ItemDisplay display
			&& display.level().isClientSide() && OccludedOutline.colorFor(display) != 0;
	}
}
