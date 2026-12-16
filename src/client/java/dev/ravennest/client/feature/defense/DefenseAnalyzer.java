package dev.ravennest.client.feature.defense;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

// reads the defense of an item from its lore
// inspired by Ravengard-Plus (https://github.com/Senior-S/Ravengard-Plus, Apache 2.0)
public final class DefenseAnalyzer {
	// the defense icon of the server resource pack
	private static final String GLYPH = "";

	// "<icon> +12 Defense", the icon tells the stat of the item apart from the descriptions mentioning defense
	private static final Pattern FLAT = Pattern.compile(GLYPH + "[^0-9+\\-]*([+-]?\\d[\\d,]*(?:\\.\\d+)?)[^0-9A-Za-z%]*Defense\\b");

	// "+4% Defense", with or without the icon
	private static final Pattern PERCENTAGE = Pattern.compile("([+-]?\\d+(?:\\.\\d+)?)%[^0-9A-Za-z]*Defense\\b");

	private DefenseAnalyzer() {
	}

	// iconStyle is the style of the icon in the lore, needed to draw it with the same font, or null
	public record ItemDefense(double flat, double percentage, Style iconStyle) {
		public static final ItemDefense NONE = new ItemDefense(0, 0, null);
	}

	public static ItemDefense analyze(ItemStack stack) {
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return ItemDefense.NONE;
		}

		double flat = 0;
		double percentage = 0;
		Style iconStyle = null;

		for (Component line : lore.lines()) {
			String text = line.getString();

			Matcher percentageMatcher = PERCENTAGE.matcher(text);
			if (percentageMatcher.find()) {
				percentage += Double.parseDouble(percentageMatcher.group(1));
				continue;
			}

			// only the first flat value of an item counts
			Matcher flatMatcher = FLAT.matcher(text);
			if (iconStyle == null && flatMatcher.find()) {
				flat = Double.parseDouble(flatMatcher.group(1).replace(",", ""));
				iconStyle = findIconStyle(line, Style.EMPTY);
			}
		}

		return new ItemDefense(flat, percentage, iconStyle);
	}

	// the style of the deepest part holding the icon, inherited from its parents
	private static Style findIconStyle(Component component, Style parentStyle) {
		Style style = component.getStyle().applyTo(parentStyle);
		for (Component sibling : component.getSiblings()) {
			if (sibling.getString().contains(GLYPH)) {
				return findIconStyle(sibling, style);
			}
		}
		return style;
	}

	public static Component icon(Style style) {
		return Component.literal(GLYPH).withStyle(style);
	}
}
