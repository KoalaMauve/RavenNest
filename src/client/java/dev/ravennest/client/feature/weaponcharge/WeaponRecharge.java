package dev.ravennest.client.feature.weaponcharge;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.ravennest.client.feature.FeatureRegistry;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

// recharge of the staves, orbs and tomes after a shot, started by a right click. It is shared by all of them, none can
// shoot until it is over, and keeps running while none is held
public final class WeaponRecharge {
	private static final String NAMESPACE = "hypixel_ravengard";
	private static final String STAFF_PATH = "item/weapons/staves/";
	private static final String ORB_PATH = "item/weapons/orbs/";
	private static final String TOME_PATH = "item/weapons/spellbooks/";

	// "<icon>0.8 Ranged Attack Speed", in shots per second
	private static final Pattern ATTACK_SPEED = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*Ranged Attack Speed");

	private record Cooldown(long start, long duration) {
		float progress() {
			return Math.min(1.0F, (float) (System.nanoTime() - start) / duration);
		}
	}

	// the recharge of the last shot, or null before the first one
	private static Cooldown cooldown;

	private WeaponRecharge() {
	}

	static void init() {
		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (level.isClientSide()) {
				onUse(player.getItemInHand(hand));
			}
			return InteractionResult.PASS;
		});
	}

	public static boolean isRechargeWeapon(ItemStack stack) {
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		return model != null && model.getNamespace().equals(NAMESPACE)
			&& (model.getPath().startsWith(STAFF_PATH) || model.getPath().startsWith(ORB_PATH)
				|| model.getPath().startsWith(TOME_PATH));
	}

	// the staff, orb or tome held, the main hand first, or an empty stack
	static ItemStack heldWeapon(LocalPlayer player) {
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack stack = player.getItemInHand(hand);
			if (isRechargeWeapon(stack)) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	// from 0 (just shot) to 1 (ready)
	static float progress() {
		return cooldown == null ? 1 : cooldown.progress();
	}

	private static void onUse(ItemStack stack) {
		if (!FeatureRegistry.isActive(MagicReloadFeature.INSTANCE) || !isRechargeWeapon(stack)) {
			return;
		}

		// clicking during the recharge does not shoot, so does not restart it
		if (progress() < 1) {
			return;
		}

		double shotsPerSecond = attackSpeed(stack);
		if (shotsPerSecond > 0) {
			cooldown = new Cooldown(System.nanoTime(), (long) (1_000_000_000L / shotsPerSecond));
		}
	}

	// 0 if the lore does not give it
	private static double attackSpeed(ItemStack stack) {
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return 0;
		}

		for (Component line : lore.lines()) {
			Matcher matcher = ATTACK_SPEED.matcher(line.getString());
			if (matcher.find()) {
				return Double.parseDouble(matcher.group(1));
			}
		}
		return 0;
	}
}
