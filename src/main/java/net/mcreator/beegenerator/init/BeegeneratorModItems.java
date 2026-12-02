/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;

import net.mcreator.beegenerator.item.PollenProcessorItem;
import net.mcreator.beegenerator.item.NectarCapacitorItem;
import net.mcreator.beegenerator.BeegeneratorMod;

public class BeegeneratorModItems {
	public static final DeferredRegister.Items REGISTRY = DeferredRegister.createItems(BeegeneratorMod.MODID);
	public static final DeferredItem<Item> BEEPOWER;
	public static final DeferredItem<Item> POLLEN_PROCESSOR;
	public static final DeferredItem<Item> NECTAR_CAPACITOR;
	static {
		BEEPOWER = block(BeegeneratorModBlocks.BEEPOWER);
		POLLEN_PROCESSOR = REGISTRY.register("pollen_processor", PollenProcessorItem::new);
		NECTAR_CAPACITOR = REGISTRY.register("nectar_capacitor", NectarCapacitorItem::new);
	}

	// Start of user code block custom items
	// End of user code block custom items
	private static DeferredItem<Item> block(DeferredHolder<Block, Block> block) {
		return block(block, new Item.Properties());
	}

	private static DeferredItem<Item> block(DeferredHolder<Block, Block> block, Item.Properties properties) {
		return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), properties));
	}
}