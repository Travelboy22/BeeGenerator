package net.mcreator.beegenerator.configuration;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Client-only visual settings, saved as config/beegenerator-client.toml. These change nothing on the server.
 * Read by {@link net.mcreator.beegenerator.client.gui.PowerbeemenuScreen}.
 */
public class BeegenClientConfiguration {
	public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
	public static final ForgeConfigSpec SPEC;

	public static final ForgeConfigSpec.BooleanValue MENU_ANIMATIONS;
	public static final ForgeConfigSpec.IntValue MENU_BEES_SHOWN;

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
