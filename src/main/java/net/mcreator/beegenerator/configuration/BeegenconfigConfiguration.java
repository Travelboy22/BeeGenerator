package net.mcreator.beegenerator.configuration;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Gameplay settings, saved as config/beegenconfig.toml (a COMMON config, so it applies to the whole game or server).
 *
 * The file name and the top-level power_per_bee key are the same as in 1.0.1, so existing configs keep working; the
 * other options are added to the file the first time the game starts with this version. Every value is read live by
 * {@link net.mcreator.beegenerator.logic.BeeGeneratorLogic} on each generator update, so edits made while the game is
 * running (or through the in-game config screen) apply right away.
 */
public class BeegenconfigConfiguration {
	/** How Pollen Processors combine. */
	public enum Stacking {
		/** Each processor multiplies the output again: multiplier ^ count (1.0.1 behaviour). */
		COMPOUND,
		/** Each processor adds the same bonus: 1 + (multiplier - 1) * count. */
		ADDITIVE
	}

	public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
	public static final ForgeConfigSpec SPEC;

	// generation
	public static final ForgeConfigSpec.ConfigValue<Double> POWER_PER_BEE;
	public static final ForgeConfigSpec.IntValue UPDATE_INTERVAL;
	public static final ForgeConfigSpec.IntValue BEE_SEARCH_RADIUS;
	public static final ForgeConfigSpec.IntValue MAX_BEES;

	// which entities are bees
	public static final ForgeConfigSpec.BooleanValue MATCH_BEES_BY_NAME;
	public static final ForgeConfigSpec.ConfigValue<String> BEE_NAME_MATCH;

	// upgrades
	public static final ForgeConfigSpec.DoubleValue POLLEN_MULTIPLIER;
	public static final ForgeConfigSpec.EnumValue<Stacking> POLLEN_STACKING;
	public static final ForgeConfigSpec.IntValue MAX_POLLEN_PROCESSORS;
	public static final ForgeConfigSpec.IntValue BASE_CAPACITY;
	public static final ForgeConfigSpec.IntValue CAPACITY_PER_NECTAR_CAPACITOR;
	public static final ForgeConfigSpec.IntValue MAX_NECTAR_CAPACITORS;

	// energy output
	public static final ForgeConfigSpec.IntValue OUTPUT_PER_SIDE;
	public static final ForgeConfigSpec.IntValue MAX_EXTRACT;
	public static final ForgeConfigSpec.IntValue MAX_INPUT;

	// orbit
	public static final ForgeConfigSpec.BooleanValue ORBIT_ENABLED;
	public static final ForgeConfigSpec.DoubleValue ORBIT_SPEED;
	public static final ForgeConfigSpec.DoubleValue ORBIT_RADIUS;
	public static final ForgeConfigSpec.DoubleValue ORBIT_PULL;
	public static final ForgeConfigSpec.DoubleValue ORBIT_HEIGHT;

	// effects
	public static final ForgeConfigSpec.BooleanValue PARTICLES_ENABLED;
	public static final ForgeConfigSpec.DoubleValue PARTICLE_CHANCE;

	static {
		// Kept at the top level, where 1.0.1 put it, so old config files still apply.
		POWER_PER_BEE = BUILDER.comment("Base Forge Energy each bee makes per tick, before Pollen Processors.", "Default: 1.0. Range: 0 to 1000000.")
				.defineInRange("power_per_bee", 1.0, 0.0, 1_000_000.0);

		BUILDER.comment("When and where the generator looks for bees.").push("generation");
		UPDATE_INTERVAL = BUILDER.comment("Ticks between generator updates. Each update pays out the energy for all ticks since the last one,",
				"so this changes how smooth the output and the bee orbit are, not how much power is made.", "Default: 4. Range: 1 to 40.")
				.defineInRange("update_interval", 4, 1, 40);
		BEE_SEARCH_RADIUS = BUILDER.comment("How far from the generator, in blocks, a leashed bee may be and still count.",
				"Vanilla leads break beyond 10 blocks, so values above 10 mostly matter for modded leads.", "Default: 10. Range: 1 to 64.")
				.defineInRange("bee_search_radius", 10, 1, 64);
		MAX_BEES = BUILDER.comment("Most bees one generator uses. Extra bees are ignored (they do not orbit or make power).", "0 means no limit.", "Default: 0. Range: 0 to 1024.")
				.defineInRange("max_bees", 0, 0, 1024);
		BUILDER.pop();

		BUILDER.comment("Which creatures count as bees. The entity type tag beegenerator:power_bees always counts and",
				"beegenerator:not_power_bees never counts; these options are the fallback for everything else.").push("bees");
		MATCH_BEES_BY_NAME = BUILDER.comment("Also accept any creature whose registry id contains bee_name_match (1.0.1 behaviour).",
				"This is how Productive Bees, Resourceful Bees and similar mods work without extra setup.", "Set to false to accept only the power_bees tag.", "Default: true.")
				.define("match_bees_by_name", true);
		BEE_NAME_MATCH = BUILDER.comment("Text the registry id (like minecraft:bee) must contain for the name fallback. Lower case.", "Default: \"bee\".")
				.define("bee_name_match", "bee");
		BUILDER.pop();

		BUILDER.comment("Pollen Processors (left slot, item tag beegenerator:generation_upgrades) and",
				"Nectar Capacitors (right slot, item tag beegenerator:capacity_upgrades).").push("upgrades");
		POLLEN_MULTIPLIER = BUILDER.comment("Output multiplier for each Pollen Processor.", "Default: 1.2. Range: 1.0 to 100.")
				.defineInRange("pollen_multiplier", 1.2, 1.0, 100.0);
		POLLEN_STACKING = BUILDER.comment("How Pollen Processors combine.", "COMPOUND: multiplier ^ count (4 processors at 1.2 give about 2.07x).",
				"ADDITIVE: 1 + (multiplier - 1) * count (4 processors at 1.2 give 1.8x).", "Default: COMPOUND.")
				.defineEnum("pollen_stacking", Stacking.COMPOUND);
		MAX_POLLEN_PROCESSORS = BUILDER.comment("Most Pollen Processors the slot holds.", "Default: 8. Range: 1 to 64.")
				.defineInRange("max_pollen_processors", 8, 1, 64);
		BASE_CAPACITY = BUILDER.comment("Energy the generator stores with no Nectar Capacitors, in FE.", "Default: 50000. Range: 1 to 1000000000.")
				.defineInRange("base_capacity", 50_000, 1, 1_000_000_000);
		CAPACITY_PER_NECTAR_CAPACITOR = BUILDER.comment("Extra storage for each Nectar Capacitor, in FE.", "Default: 50000. Range: 0 to 1000000000.")
				.defineInRange("capacity_per_nectar_capacitor", 50_000, 0, 1_000_000_000);
		MAX_NECTAR_CAPACITORS = BUILDER.comment("Most Nectar Capacitors the slot holds.", "Default: 8. Range: 1 to 64.")
				.defineInRange("max_nectar_capacitors", 8, 1, 64);
		BUILDER.pop();

		BUILDER.comment("How energy leaves (and enters) the generator.").push("energy");
		OUTPUT_PER_SIDE = BUILDER.comment("FE per tick the generator pushes into each neighbouring block that accepts energy.",
				"0 turns pushing off; cables and machines can still pull from it. Other Bee Generators are never pushed into.", "Default: 1000. Range: 0 to 2147483647.")
				.defineInRange("output_per_side", 1000, 0, Integer.MAX_VALUE);
		MAX_EXTRACT = BUILDER.comment("Most FE per tick that cables and machines may pull out of the generator.", "Default: 2147483647 (no limit). Range: 0 to 2147483647.")
				.defineInRange("max_extract", Integer.MAX_VALUE, 0, Integer.MAX_VALUE);
		MAX_INPUT = BUILDER.comment("Most FE per tick other blocks may push into the generator, so it can double as a small battery.",
				"0 (the default) means it only stores what its bees make.", "Default: 0. Range: 0 to 2147483647.")
				.defineInRange("max_input", 0, 0, Integer.MAX_VALUE);
		BUILDER.pop();

		BUILDER.comment("How working bees fly around the fence post.").push("orbit");
		ORBIT_ENABLED = BUILDER.comment("Steer working bees into a circle around the post. When false they fly as they like on their leads.", "Default: true.")
				.define("orbit_enabled", true);
		ORBIT_SPEED = BUILDER.comment("Sideways push per update that keeps the bees circling.", "Default: 0.15. Range: 0 to 2.")
				.defineInRange("orbit_speed", 0.15, 0.0, 2.0);
		ORBIT_RADIUS = BUILDER.comment("Bees further than this many blocks from the post are pulled back in.", "Default: 3.0. Range: 0.5 to 10.")
				.defineInRange("orbit_radius", 3.0, 0.5, 10.0);
		ORBIT_PULL = BUILDER.comment("Strength of that inward pull.", "Default: 0.05. Range: 0 to 1.")
				.defineInRange("orbit_pull", 0.05, 0.0, 1.0);
		ORBIT_HEIGHT = BUILDER.comment("Height above the generator block the bees circle at, in blocks.", "Default: 1.5. Range: 0 to 10.")
				.defineInRange("orbit_height", 1.5, 0.0, 10.0);
		BUILDER.pop();

		BUILDER.comment("Visual effects sent from the server.").push("effects");
		PARTICLES_ENABLED = BUILDER.comment("Show yellow sparks around working bees.", "Default: true.")
				.define("particles_enabled", true);
		PARTICLE_CHANCE = BUILDER.comment("Chance per bee per update to show a spark.", "Default: 0.25. Range: 0 to 1.")
				.defineInRange("particle_chance", 0.25, 0.0, 1.0);
		BUILDER.pop();

		SPEC = BUILDER.build();
	}
}
