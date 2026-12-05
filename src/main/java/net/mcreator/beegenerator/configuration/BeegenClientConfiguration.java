package net.mcreator.beegenerator.configuration;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client-only visual settings, saved as config/beegenerator-client.toml. These change nothing on the server.
 * Read by {@link net.mcreator.beegenerator.client.gui.PowerbeemenuScreen}.
 */
public class BeegenClientConfiguration {
	public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
	public static final ModConfigSpec SPEC;

	public static final ModConfigSpec.BooleanValue MENU_ANIMATIONS;
	public static final ModConfigSpec.IntValue MENU_BEES_SHOWN;

	static {
		BUILDER.comment("The generator menu.").push("menu");
		MENU_ANIMATIONS = BUILDER.comment("Animate the menu: the honey tank eases and bubbles, and little bees fly across the strip.",
				"When false the tank shows the exact level and the strip stays still.", "Default: true.")
				.define("menu_animations", true);
		MENU_BEES_SHOWN = BUILDER.comment("Most little bees drawn in the menu strip (one per working bee).", "Default: 6. Range: 0 to 6.")
				.defineInRange("menu_bees_shown", 6, 0, 6);
		BUILDER.pop();
		SPEC = BUILDER.build();
	}
}
