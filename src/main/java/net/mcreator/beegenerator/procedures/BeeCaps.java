package net.mcreator.beegenerator.procedures;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;

/** Small helpers replacing NeoForge's level.getCapability(...) block capability lookups. */
public final class BeeCaps {
	private BeeCaps() {
	}

	@Nullable
	public static IEnergyStorage energy(BlockGetter level, BlockPos pos, @Nullable Direction side) {
		BlockEntity be = level.getBlockEntity(pos);
		return be == null ? null : be.getCapability(ForgeCapabilities.ENERGY, side).orElse(null);
	}

	@Nullable
	public static IItemHandler items(BlockGetter level, BlockPos pos, @Nullable Direction side) {
		BlockEntity be = level.getBlockEntity(pos);
		return be == null ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
	}
}
