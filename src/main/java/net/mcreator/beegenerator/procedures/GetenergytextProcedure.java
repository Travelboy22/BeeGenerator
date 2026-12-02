package net.mcreator.beegenerator.procedures;

import net.minecraftforge.energy.IEnergyStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;

public class GetenergytextProcedure {
	public static String execute(LevelAccessor world, double x, double y, double z) {
		return getEnergyStored(world, BlockPos.containing(x, y, z), null) + "" + ("/" + (getMaxEnergyStored(world, BlockPos.containing(x, y, z), null) + "FE"));
	}

	public static int getEnergyStored(LevelAccessor level, BlockPos pos, Direction direction) {
		IEnergyStorage energyStorage = BeeCaps.energy(level, pos, direction);
		return energyStorage != null ? energyStorage.getEnergyStored() : 0;
	}

	public static int getMaxEnergyStored(LevelAccessor level, BlockPos pos, Direction direction) {
		IEnergyStorage energyStorage = BeeCaps.energy(level, pos, direction);
		return energyStorage != null ? energyStorage.getMaxEnergyStored() : 0;
	}
}
