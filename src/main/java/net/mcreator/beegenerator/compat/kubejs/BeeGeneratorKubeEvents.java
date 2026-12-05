package net.mcreator.beegenerator.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

/**
 * The BeeGeneratorEvents group. All three are server script events, posted during a generator update:
 * capacity (storage size), isPowerBee (once per leashed creature) and power (FE per tick).
 */
public interface BeeGeneratorKubeEvents {
	EventGroup GROUP = EventGroup.of("BeeGeneratorEvents");

	EventHandler CAPACITY = GROUP.server("capacity", () -> CapacityKubeEvent.class);
	EventHandler IS_POWER_BEE = GROUP.server("isPowerBee", () -> BeeCheckKubeEvent.class);
	EventHandler POWER = GROUP.server("power", () -> PowerKubeEvent.class);
}
