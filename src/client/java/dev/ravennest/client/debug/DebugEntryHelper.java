package dev.ravennest.client.debug;

import dev.ravennest.client.config.RavenNestConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.resources.Identifier;

// easily toggle options from the Debug Screen (F3+F6)
public final class DebugEntryHelper {
	private DebugEntryHelper() {
	}

	public static void set(Identifier entry, boolean enabled) {
		Minecraft.getInstance().debugEntries.setStatus(
			entry,
			enabled ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER
		);
	}

	public static void setEntityHitboxesEnabled(boolean enabled) {
		set(DebugScreenEntries.ENTITY_HITBOXES, enabled);
	}

	public static void applyFromConfig() {
		RavenNestConfig config = RavenNestConfig.HANDLER.instance();
		set(DebugScreenEntries.VISUALIZE_ENTITY_SUPPORTING_BLOCKS, config.entitySupportingBlockEnabled);
	}
}
