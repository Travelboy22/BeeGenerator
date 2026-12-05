package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;

import net.minecraft.world.level.block.Block;

import net.mcreator.beegenerator.block.BeepowerBlock;
import net.mcreator.beegenerator.BeegeneratorMod;

/** Blocks: the Bee Generator (registry name beegenerator:beepower, kept from 1.0.1 so old worlds load). */
public class BeegeneratorModBlocks {
	public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(BeegeneratorMod.MODID);
	public static final DeferredBlock<Block> BEEPOWER;
	static {
		BEEPOWER = REGISTRY.register("beepower", BeepowerBlock::new);
	}
}