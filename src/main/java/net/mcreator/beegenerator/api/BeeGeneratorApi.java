package net.mcreator.beegenerator.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import net.mcreator.beegenerator.block.entity.BeepowerBlockEntity;
import net.mcreator.beegenerator.logic.BeeGeneratorLogic;

import javax.annotation.Nullable;

/**
 * Small static helpers for reading and changing a generator from outside the mod. KubeJS scripts get this class as
 * the global binding "BeeGenerator" (see the compat.kubejs package); Java mods can call it directly.
 *
 * All methods are safe to call with a position that is not a generator: they return 0 or false.
 */
public final class BeeGeneratorApi {
	private BeeGeneratorApi() {
	}

	@Nullable
	private static BeepowerBlockEntity get(Level level, BlockPos pos) {
		return level.getBlockEntity(pos) instanceof BeepowerBlockEntity be ? be : null;
	}

	/** True if the block at pos is a Bee Generator. */
	public static boolean isGenerator(Level level, BlockPos pos) {
		return get(level, pos) != null;
	}

	/** FE stored. */
	public static int getEnergy(Level level, BlockPos pos) {
		BeepowerBlockEntity be = get(level, pos);
		return be == null ? 0 : be.getEnergyStorage().getEnergyStored();
	}

	/** Storage size in FE, as of the last update. */
	public static int getCapacity(Level level, BlockPos pos) {
		BeepowerBlockEntity be = get(level, pos);
		return be == null ? 0 : be.getEnergyStorage().getMaxEnergyStored();
	}

	/** Adds FE (up to the free space) and returns how much went in. Server side only. */
	public static int addEnergy(Level level, BlockPos pos, int amount) {
		BeepowerBlockEntity be = get(level, pos);
		return be == null || level.isClientSide() ? 0 : be.getEnergyStorage().generate(amount);
	}

	/** Removes up to amount FE and returns how much came out. Server side only. */
	public static int removeEnergy(Level level, BlockPos pos, int amount) {
		BeepowerBlockEntity be = get(level, pos);
		if (be == null || level.isClientSide())
			return 0;
		int taken = Math.max(0, Math.min(amount, be.getEnergyStorage().getEnergyStored()));
		be.getEnergyStorage().consume(taken);
		return taken;
	}

	/** Bees counted at the last update. */
	public static int getBeeCount(Level level, BlockPos pos) {
		BeepowerBlockEntity be = get(level, pos);
		return be == null ? 0 : be.getBees();
	}

	/** FE per tick made at the last update. */
	public static double getGeneration(Level level, BlockPos pos) {
		BeepowerBlockEntity be = get(level, pos);
		return be == null ? 0 : be.getGeneration();
	}

	/** Whether this creature would count as a bee by the tags and the name fallback (before any script changes). */
	public static boolean isPowerBee(Mob mob) {
		return BeeGeneratorLogic.isPowerBee(mob);
	}

	/** The Pollen Processor multiplier for a number of processors under the current config. */
	public static double getPollenMultiplier(int processors) {
		return BeeGeneratorLogic.pollenMultiplier(processors);
	}
}
