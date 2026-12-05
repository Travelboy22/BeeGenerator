package net.mcreator.beegenerator.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.level.block.entity.BlockEntityType;

import net.mcreator.beegenerator.block.entity.BeepowerBlockEntity;
import net.mcreator.beegenerator.BeegeneratorMod;

/**
 * Block entity types: just the Bee Generator's. Forge capabilities are handled in the block entity itself.
 */
public class BeegeneratorModBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BeegeneratorMod.MODID);
	public static final RegistryObject<BlockEntityType<BeepowerBlockEntity>> BEEPOWER = REGISTRY.register("beepower",
			() -> BlockEntityType.Builder.of(BeepowerBlockEntity::new, BeegeneratorModBlocks.BEEPOWER.get()).build(null));
}
