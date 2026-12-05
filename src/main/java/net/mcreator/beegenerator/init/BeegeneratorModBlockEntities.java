package net.mcreator.beegenerator.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;

import net.mcreator.beegenerator.block.entity.BeepowerBlockEntity;
import net.mcreator.beegenerator.BeegeneratorMod;

/**
 * Block entity types: just the Bee Generator's. Also registers its capabilities: items through the sided
 * container wrapper (hoppers, pipes) and energy on every side.
 */
@EventBusSubscriber
public class BeegeneratorModBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, BeegeneratorMod.MODID);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeepowerBlockEntity>> BEEPOWER = register("beepower", BeegeneratorModBlocks.BEEPOWER, BeepowerBlockEntity::new);

	private static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> register(String registryname, DeferredHolder<Block, Block> block, BlockEntityType.BlockEntitySupplier<T> supplier) {
		return REGISTRY.register(registryname, () -> BlockEntityType.Builder.of(supplier, block.get()).build(null));
	}

	@SubscribeEvent
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BEEPOWER.get(), SidedInvWrapper::new);
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BEEPOWER.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
	}
}