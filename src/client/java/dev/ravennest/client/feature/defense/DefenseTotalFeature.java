package dev.ravennest.client.feature.defense;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

// total defense of the armor and of the accessories
public final class DefenseTotalFeature implements Feature {
	public static final DefenseTotalFeature INSTANCE = new DefenseTotalFeature();

	private static final List<EquipmentSlot> ARMOR =
		List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
	// the accessories are the 4 top left slots of the inventory
	private static final int FIRST_ACCESSORY = 9;
	private static final int LAST_ACCESSORY = 12;

	// updated each tick, the HUD reads them several times per frame
	private double total;
	private Style iconStyle;

	private DefenseTotalFeature() {
		ClientTickEvents.END_CLIENT_TICK.register(this::update);
	}

	@Override
	public String getId() {
		return "defense_total";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.defense_total";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}

	public boolean hasDefense() {
		return total > 0;
	}

	// "<icon> 123.4", the color only applies to the number, not to the icon
	public Component getText(int color) {
		String value = BigDecimal.valueOf(total).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
		// without any item to copy the style from (HUD editor), the icon is drawn with the default one
		Style style = iconStyle == null ? Style.EMPTY : iconStyle;
		return Component.empty()
			.append(DefenseAnalyzer.icon(style))
			.append(" ")
			.append(Component.literal(value).withColor(color));
	}

	private void update(Minecraft client) {
		total = 0;
		iconStyle = null;

		LocalPlayer player = client.player;
		if (player == null || !FeatureRegistry.isActive(this)) {
			return;
		}

		List<ItemStack> worn = new ArrayList<>();
		ARMOR.forEach(slot -> worn.add(player.getItemBySlot(slot)));
		for (int slot = FIRST_ACCESSORY; slot <= LAST_ACCESSORY; slot++) {
			worn.add(player.getInventory().getItem(slot));
		}

		double flat = 0;
		double percentage = 0;
		for (ItemStack stack : worn) {
			DefenseAnalyzer.ItemDefense defense = DefenseAnalyzer.analyze(stack);
			flat += defense.flat();
			percentage += defense.percentage();
			if (iconStyle == null) {
				iconStyle = defense.iconStyle();
			}
		}
		total = Math.max(0, flat * (1 + percentage / 100));
	}
}
