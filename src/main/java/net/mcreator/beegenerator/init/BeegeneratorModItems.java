package net.mcreator.beegenerator.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import net.mcreator.beegenerator.item.NectarCapacitorItem;
import net.mcreator.beegenerator.item.PollenProcessorItem;
import net.mcreator.beegenerator.BeegeneratorMod;

/** Items: the generator's block item and the two upgrades. Registry names are kept from 1.0.1. */
public class BeegeneratorModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, BeegeneratorMod.MODID);
	public static final RegistryObject<Item> BEEPOWER = REGISTRY.register("beepower", () -> new BlockItem(BeegeneratorModBlocks.BEEPOWER.get(), new Item.Properties()));
	public static final RegistryObject<Item> POLLEN_PROCESSOR = REGISTRY.register("pollen_processor", PollenProcessorItem::new);
	public static final RegistryObject<Item> NECTAR_CAPACITOR = REGISTRY.register("nectar_capacitor", NectarCapacitorItem::new);
}
