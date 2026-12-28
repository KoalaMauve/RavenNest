package dev.ravennest.client.feature.crowntotal;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import dev.ravennest.client.feature.Feature;
import dev.ravennest.client.feature.FeatureRegistry;
import dev.ravennest.client.feature.sellprice.ItemSellPriceAnalyzer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

// total sell price of the items of the inventory
public final class CrownTotalFeature implements Feature {
	public static final CrownTotalFeature INSTANCE = new CrownTotalFeature();
	private static final String ICON = "👑";
	// the yellow chat color of Minecraft
	private static final int ICON_COLOR = 0xFFFF55;
	// the menu buttons and icons use models under this path
	private static final String UI_MODELS = "hypixel_ravengard:ui/";

	// updated each tick, the HUD reads it several times per frame
	private BigDecimal total = BigDecimal.ZERO;

	private CrownTotalFeature() {
		ClientTickEvents.END_CLIENT_TICK.register(this::update);
	}

	@Override
	public String getId() {
		return "crown_total";
	}

	@Override
	public String getNameKey() {
		return "ravennest.feature.crown_total";
	}

	@Override
	public void onEnable() {
	}

	@Override
	public void onDisable() {
	}

	public boolean hasCrowns() {
		return total.signum() > 0;
	}

	// "<icon>1,234", the color only applies to the number, the icon stays yellow
	public Component getText(int color) {
		String value = NumberFormat.getNumberInstance(Locale.US).format(total);
		return Component.empty()
			.append(Component.literal(ICON).withColor(ICON_COLOR))
			.append(Component.literal(value).withColor(color));
	}

	private void update(Minecraft client) {
		total = BigDecimal.ZERO;

		LocalPlayer player = client.player;
		if (player == null || !FeatureRegistry.isActive(this)) {
			return;
		}

		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			total = total.add(stackPrice(inventory.getItem(slot)));
		}
	}

	// the price in the lore is the one of a single item
	private static BigDecimal stackPrice(ItemStack stack) {
		if (!isRealItem(stack)) {
			return BigDecimal.ZERO;
		}

		return ItemSellPriceAnalyzer.analyze(stack)
			.map(price -> new BigDecimal(price.replace(",", "")).multiply(BigDecimal.valueOf(stack.getCount())))
			.orElse(BigDecimal.ZERO);
	}

	// menu buttons also have a price in their lore, they must not be counted
	private static boolean isRealItem(ItemStack stack) {
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model != null && model.toString().startsWith(UI_MODELS)) {
			return false;
		}

		CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
		return customData != null && customData.copyTag().contains("uuid");
	}
}
