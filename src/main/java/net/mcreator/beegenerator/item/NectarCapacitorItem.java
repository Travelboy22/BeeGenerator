package net.mcreator.beegenerator.item;

import net.minecraft.world.item.Item;

/**
 * Nectar Capacitor: a plain item that adds storage when placed in the generator's right slot. Its effect comes from
 * the item tag beegenerator:capacity_upgrades and the config, not from this class. It stacks to 64 so that
 * max_nectar_capacitors can be raised above the default of 8; the slot itself enforces the limit.
 */
public class NectarCapacitorItem extends Item {
	public NectarCapacitorItem() {
		super(new Item.Properties().stacksTo(64));
	}
}
