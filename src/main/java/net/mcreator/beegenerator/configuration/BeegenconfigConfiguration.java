package net.mcreator.beegenerator.configuration;

import net.neoforged.neoforge.common.ModConfigSpec;

public class BeegenconfigConfiguration {
	public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
	public static final ModConfigSpec SPEC;
	public static final ModConfigSpec.ConfigValue<Double> POWER_PER_BEE;
	static {
		POWER_PER_BEE = BUILDER.define("power_per_bee", (double) 1);

		SPEC = BUILDER.build();
	}

}