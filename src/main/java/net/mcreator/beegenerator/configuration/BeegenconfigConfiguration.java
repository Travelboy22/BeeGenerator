package net.mcreator.beegenerator.configuration;

import net.minecraftforge.common.ForgeConfigSpec;

public class BeegenconfigConfiguration {
	public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.ConfigValue<Double> POWER_PER_BEE;
	static {
		POWER_PER_BEE = BUILDER.define("power_per_bee", (double) 1);
		SPEC = BUILDER.build();
	}
}
