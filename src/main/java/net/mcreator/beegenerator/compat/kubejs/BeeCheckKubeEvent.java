package net.mcreator.beegenerator.compat.kubejs;

import dev.latvian.mods.kubejs.level.KubeLevelEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import net.mcreator.beegenerator.api.BeeGeneratorHooks;

/**
 * BeeGeneratorEvents.isPowerBee: decide whether a creature leashed to the post counts as a bee. powerBee starts with
 * the answer from the tags and the name fallback; set it, or call event.cancel() to reject the creature.
 */
public class BeeCheckKubeEvent implements KubeLevelEvent {
	private final BeeGeneratorHooks.BeeCheck ctx;

	public BeeCheckKubeEvent(BeeGeneratorHooks.BeeCheck ctx) {
		this.ctx = ctx;
	}

	@Override
	public Level getLevel() {
		return ctx.getLevel();
	}

	public BlockPos getPos() {
		return ctx.getPos();
	}

	public Mob getEntity() {
		return ctx.getEntity();
	}

	public boolean isPowerBee() {
		return ctx.isPowerBee();
	}

	public void setPowerBee(boolean powerBee) {
		ctx.setPowerBee(powerBee);
	}
}
