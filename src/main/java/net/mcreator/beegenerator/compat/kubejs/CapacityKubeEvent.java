package net.mcreator.beegenerator.compat.kubejs;

import dev.latvian.mods.kubejs.level.KubeLevelEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import net.mcreator.beegenerator.api.BeeGeneratorHooks;

/** BeeGeneratorEvents.capacity: read or change how much FE a generator can store. */
public class CapacityKubeEvent implements KubeLevelEvent {
	private final BeeGeneratorHooks.CapacityContext ctx;

	public CapacityKubeEvent(BeeGeneratorHooks.CapacityContext ctx) {
		this.ctx = ctx;
	}

	@Override
	public Level getLevel() {
		return ctx.getLevel();
	}

	public BlockPos getPos() {
		return ctx.getPos();
	}

	public int getNectarCapacitors() {
		return ctx.getNectarCapacitors();
	}

	public long getBaseCapacity() {
		return ctx.getBaseCapacity();
	}

	public long getCapacity() {
		return ctx.getCapacity();
	}

	public void setCapacity(long capacity) {
		ctx.setCapacity(capacity);
	}
}
