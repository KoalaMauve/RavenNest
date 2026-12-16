package dev.ravennest.client.mixin;

import dev.ravennest.client.feature.weaponsound.WeaponSoundMuteFeature;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// drops the muted sounds sent by the server, injected once the handler is on the main thread
@Mixin(ClientPacketListener.class)
public abstract class SoundPacketMixin {
	private static final String MAIN_THREAD = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V";

	// the server sends the weapon swings as sounds played at a position
	@Inject(method = "handleSoundEvent", at = @At(value = "INVOKE", target = MAIN_THREAD, shift = At.Shift.AFTER), cancellable = true)
	private void ravennest$positionSound(ClientboundSoundPacket packet, CallbackInfo ci) {
		Identifier sound = packet.getSound().value().location();
		if (WeaponSoundMuteFeature.INSTANCE.shouldMute(sound)) {
			ci.cancel();
		}
	}
}
