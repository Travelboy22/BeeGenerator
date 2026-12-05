package net.mcreator.beegenerator.compat.kubejs;

import dev.latvian.mods.kubejs.level.KubeLevelEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import net.mcreator.beegenerator.api.BeeGeneratorHooks;

import java.util.List;

/**
 * BeeGeneratorEvents.power: read or change the FE per tick a generator makes. Change powerPerBee to scale each bee,
 * set total to replace the result, or call event.cancel() to make nothing this update.
 */
public class PowerKubeEvent implements KubeLevelEvent {
	private final BeeGeneratorHooks.PowerContext ctx;

	public PowerKubeEvent(BeeGeneratorHooks.PowerContext ctx) {
		this.ctx = ctx;
	}

	@Override
	public Level getLevel() {
		return ctx.getLevel();
	}

	public BlockPos getPos() {
		return ctx.getPos();
	}

	public int getBeeCount() {
		return ctx.getBeeCount();
	}

	public List<Mob> getBees() {
		return ctx.getBees();
	}

	public int getPollenProcessors() {
		return ctx.getPollenProcessors();
	}

	public int getNectarCapacitors() {
		return ctx.getNectarCapacitors();
	}

	public double getBasePowerPerBee() {
		return ctx.getBasePowerPerBee();
	}

	public double getMultiplier() {
		return ctx.getMultiplier();
	}

	public double getPowerPerBee() {
		return ctx.getPowerPerBee();
	}

	public void setPowerPerBee(double powerPerBee) {
		ctx.setPowerPerBee(powerPerBee);
	}

	public double getTotal() {
		return ctx.getTotal();
	}

	public void setTotal(double total) {
		ctx.setTotal(total);
	}
}
