package dev.ravennest.client.feature.sellprice;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// way to much code to just analyze the last lore line and detect the sell price
// TODO: factor out this into a generic lore parser
public final class ItemSellPriceAnalyzer {
	private static final Pattern NUMERIC_TEXT = Pattern.compile("\\d[\\d,.]*");

	// the menu buttons and icons use models under this path
	private static final String UI_MODELS = "hypixel_ravengard:ui/";

	private ItemSellPriceAnalyzer() {
	}

	public static Optional<String> analyze(ItemStack stack) {
		if (stack.isEmpty() || !isRealItem(stack)) {
			return Optional.empty();
		}

		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return Optional.empty();
		}

		if (!lore.lines().isEmpty()) {
			Component lastLine = lore.lines().get(lore.lines().size() - 1);
			Optional<String> fromLastLineJson = extractFromLastLoreLineJson(lastLine);
			if (fromLastLineJson.isPresent()) {
				return fromLastLineJson;
			}
		}

		for (Component line : lore.lines()) {
			Optional<String> extracted = extractFromComponentTree(line);
			if (extracted.isPresent()) {
				return extracted;
			}
		}

		return Optional.empty();
	}

	// menu buttons (ex: sell button) also have a price in their lore
	private static boolean isRealItem(ItemStack stack) {
		Identifier model = stack.get(DataComponents.ITEM_MODEL);
		if (model != null && model.toString().startsWith(UI_MODELS)) {
			return false;
		}

		CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
		return customData != null && customData.copyTag().contains("uuid");
	}

	private static Optional<String> extractFromLastLoreLineJson(Component line) {
		return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, line)
			.result()
			.flatMap(ItemSellPriceAnalyzer::extractPriceFromJsonElement);
	}

	private static Optional<String> extractPriceFromJsonElement(JsonElement element) {
		if (element == null || element.isJsonNull()) {
			return Optional.empty();
		}

		if (element.isJsonObject()) {
			JsonObject object = element.getAsJsonObject();

			if (object.has("text") && object.has("extra")) {
				String text = object.get("text").getAsString();
				boolean isExactlyOne = isExactlyOne(text);
				if (NUMERIC_TEXT.matcher(text).matches() && containsCrowns(object.get("extra"), isExactlyOne)) {
					return Optional.of(text);
				}
			}

			for (String key : object.keySet()) {
				Optional<String> found = extractPriceFromJsonElement(object.get(key));
				if (found.isPresent()) {
					return found;
				}
			}
		}

		if (element.isJsonArray()) {
			JsonArray array = element.getAsJsonArray();

			for (JsonElement child : array) {
				Optional<String> found = extractPriceFromJsonElement(child);
				if (found.isPresent()) {
					return found;
				}
			}
		}

		return Optional.empty();
	}

	private static boolean containsCrowns(JsonElement element, boolean allowSingularCrown) {
		if (element == null || element.isJsonNull()) {
			return false;
		}

		if (element.isJsonPrimitive()) {
			String text = element.getAsString();
			return text.equalsIgnoreCase("Crowns") || (allowSingularCrown && text.equalsIgnoreCase("Crown"));
		}

		if (element.isJsonObject()) {
			JsonObject object = element.getAsJsonObject();

			if (object.has("text")) {
				String text = object.get("text").getAsString();
				if (text.equalsIgnoreCase("Crowns") || (allowSingularCrown && text.equalsIgnoreCase("Crown"))) {
					return true;
				}
			}

			for (String key : object.keySet()) {
				if (containsCrowns(object.get(key), allowSingularCrown)) {
					return true;
				}
			}
		}

		if (element.isJsonArray()) {
			for (JsonElement child : element.getAsJsonArray()) {
				if (containsCrowns(child, allowSingularCrown)) {
					return true;
				}
			}
		}

		return false;
	}

	private static boolean isExactlyOne(String numberText) {
		String normalized = numberText.replace(",", "").trim();
		return normalized.equals("1");
	}

	private static Optional<String> extractFromComponentTree(Component component) {
		String componentText = component.getString();
		Matcher matcher = NUMERIC_TEXT.matcher(componentText);
		if (matcher.find()) {
			String amount = matcher.group();
			boolean hasPlural = componentText.contains("Crowns");
			boolean hasSingular = componentText.contains("Crown");
			if (hasPlural || (hasSingular && isExactlyOne(amount))) {
				return Optional.of(amount);
			}
		}

		for (Component sibling : component.getSiblings()) {
			Optional<String> extracted = extractFromComponentTree(sibling);
			if (extracted.isPresent()) {
				return extracted;
			}
		}

		return Optional.empty();
	}
}