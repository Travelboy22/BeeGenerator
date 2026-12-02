/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;

import net.minecraft.world.level.block.Block;

import net.mcreator.beegenerator.block.BeepowerBlock;
import net.mcreator.beegenerator.BeegeneratorMod;

public class BeegeneratorModBlocks {
	public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(BeegeneratorMod.MODID);
	public static final DeferredBlock<Block> BEEPOWER;
	static {
		BEEPOWER = REGISTRY.register("beepower", BeepowerBlock::new);
	}
	// Start of user code block custom blocks
	// End of user code block custom blocks
}