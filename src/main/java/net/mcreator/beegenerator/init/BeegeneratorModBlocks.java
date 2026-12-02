package net.mcreator.beegenerator.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.level.block.Block;

import net.mcreator.beegenerator.block.BeepowerBlock;
import net.mcreator.beegenerator.BeegeneratorMod;

public class BeegeneratorModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, BeegeneratorMod.MODID);
	public static final RegistryObject<Block> BEEPOWER = REGISTRY.register("beepower", BeepowerBlock::new);
}
