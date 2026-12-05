package net.mcreator.beegenerator.item;

import net.minecraft.world.item.Item;

/**
 * Pollen Processor: a plain item that raises output when placed in the generator's left slot. Its effect comes from
 * the item tag beegenerator:generation_upgrades and the config, not from this class. It stacks to 64 so that
 * max_pollen_processors can be raised above the default of 8; the slot itself enforces the limit.
 */
public class PollenProcessorItem extends Item {
	public PollenProcessorItem() {
		super(new Item.Properties().stacksTo(64));
	}
}
