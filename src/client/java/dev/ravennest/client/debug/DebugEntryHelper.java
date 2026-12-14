package dev.ravennest.client.debug;

import dev.ravennest.client.config.RavenNestConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;

// easily toggle options from the Debug Screen (F3+F6)
public final class DebugEntryHelper {
	private DebugEntryHelper() {
	}

	// the type of DebugScreenEntries ids differs between Minecraft versions, so never name it here
	public static void setEntityHitbox(boolean enabled) {
		Minecraft.getInstance().debugEntries.setStatus(DebugScreenEntries.ENTITY_HITBOXES, status(enabled));
	}

	public static void setSupportingBlock(boolean enabled) {
		Minecraft.getInstance().debugEntries.setStatus(DebugScreenEntries.VISUALIZE_ENTITY_SUPPORTING_BLOCKS, status(enabled));
	}

	private static DebugScreenEntryStatus status(boolean enabled) {
		return enabled ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER;
	}

	public static void applyFromConfig() {
		RavenNestConfig config = RavenNestConfig.HANDLER.instance();
		setEntityHitbox(config.entityHitboxEnabled);
		setSupportingBlock(config.entitySupportingBlockEnabled);
	}
}
