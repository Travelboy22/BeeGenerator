package net.mcreator.beegenerator.api;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Plain Java hooks into the generator's calculations, with no dependency on any other mod.
 *
 * The KubeJS integration (net.mcreator.beegenerator.compat.kubejs) registers listeners here when KubeJS is installed;
 * other mods can do the same. Listeners run on the server thread during a generator update, in the order they were
 * added, and each one sees the changes made by the ones before it. The flow of one update is:
 *
 * 1. {@link CapacityContext}: storage size from the Nectar Capacitors, may be changed.
 * 2. {@link BeeCheck}: once per leashed creature near the post, decides whether it counts as a bee.
 * 3. {@link PowerContext}: FE per tick from the counted bees and Pollen Processors, may be changed or cancelled.
 */
public final class BeeGeneratorHooks {
	private static final List<Consumer<CapacityContext>> CAPACITY = new CopyOnWriteArrayList<>();
	private static final List<Consumer<BeeCheck>> BEE_CHECK = new CopyOnWriteArrayList<>();
	private static final List<Consumer<PowerContext>> POWER = new CopyOnWriteArrayList<>();

	private BeeGeneratorHooks() {
	}

	public static void addCapacityListener(Consumer<CapacityContext> listener) {
		CAPACITY.add(listener);
	}

	public static void addBeeCheckListener(Consumer<BeeCheck> listener) {
		BEE_CHECK.add(listener);
	}

	public static void addPowerListener(Consumer<PowerContext> listener) {
		POWER.add(listener);
	}

	public static void fireCapacity(CapacityContext ctx) {
		for (Consumer<CapacityContext> l : CAPACITY)
			l.accept(ctx);
	}

	/** True if there is at least one bee check listener, so the logic can skip building contexts otherwise. */
	public static boolean hasBeeCheckListeners() {
		return !BEE_CHECK.isEmpty();
	}

	public static void fireBeeCheck(BeeCheck ctx) {
		for (Consumer<BeeCheck> l : BEE_CHECK)
			l.accept(ctx);
	}

	public static void firePower(PowerContext ctx) {
		for (Consumer<PowerContext> l : POWER)
			l.accept(ctx);
	}

	/** Shared fields of every context: where the generator is. */
	public abstract static class GeneratorContext {
		private final ServerLevel level;
		private final BlockPos pos;

		protected GeneratorContext(ServerLevel level, BlockPos pos) {
			this.level = level;
			this.pos = pos;
		}

		public ServerLevel getLevel() {
			return level;
		}

		/** Position of the generator block (the post is one block above). */
		public BlockPos getPos() {
			return pos;
		}
	}

	/** Storage size for this update. Capacity is clamped to 1 .. Integer.MAX_VALUE afterwards. */
	public static final class CapacityContext extends GeneratorContext {
		private final int nectarCapacitors;
		private final long baseCapacity;
		private long capacity;

		public CapacityContext(ServerLevel level, BlockPos pos, int nectarCapacitors, long baseCapacity, long capacity) {
			super(level, pos);
			this.nectarCapacitors = nectarCapacitors;
			this.baseCapacity = baseCapacity;
			this.capacity = capacity;
		}

		/** Capacity upgrades in the right slot (already limited to max_nectar_capacitors). */
		public int getNectarCapacitors() {
			return nectarCapacitors;
		}

		/** The base_capacity config value. */
		public long getBaseCapacity() {
			return baseCapacity;
		}

		public long getCapacity() {
			return capacity;
		}

		public void setCapacity(long capacity) {
			this.capacity = capacity;
		}
	}

	/** Whether one leashed creature near the post counts as a bee. Starts with the tag and name rules' answer. */
	public static final class BeeCheck extends GeneratorContext {
		private final Mob entity;
		private boolean powerBee;

		public BeeCheck(ServerLevel level, BlockPos pos, Mob entity, boolean powerBee) {
			super(level, pos);
			this.entity = entity;
			this.powerBee = powerBee;
		}

		public Mob getEntity() {
			return entity;
		}

		public boolean isPowerBee() {
			return powerBee;
		}

		public void setPowerBee(boolean powerBee) {
			this.powerBee = powerBee;
		}
	}

	/**
	 * Power for this update, in FE per tick. By default the total is bees * powerPerBee, where powerPerBee is the
	 * power_per_bee config times the Pollen Processor multiplier. Change powerPerBee to scale every bee, set a total
	 * to replace the whole result, or cancel to make nothing this update.
	 */
	public static final class PowerContext extends GeneratorContext {
		private final List<Mob> bees;
		private final int pollenProcessors;
		private final int nectarCapacitors;
		private final double basePowerPerBee;
		private final double multiplier;
		private double powerPerBee;
		private Double total;
		private boolean cancelled;

		public PowerContext(ServerLevel level, BlockPos pos, List<Mob> bees, int pollenProcessors, int nectarCapacitors, double basePowerPerBee, double multiplier) {
			super(level, pos);
			this.bees = List.copyOf(bees);
			this.pollenProcessors = pollenProcessors;
			this.nectarCapacitors = nectarCapacitors;
			this.basePowerPerBee = basePowerPerBee;
			this.multiplier = multiplier;
			this.powerPerBee = basePowerPerBee * multiplier;
		}

		/** Number of bees that count (after max_bees). */
		public int getBeeCount() {
			return bees.size();
		}

		/** The counted bees themselves, read-only. */
		public List<Mob> getBees() {
			return bees;
		}

		public int getPollenProcessors() {
			return pollenProcessors;
		}

		public int getNectarCapacitors() {
			return nectarCapacitors;
		}

		/** The power_per_bee config value. */
		public double getBasePowerPerBee() {
			return basePowerPerBee;
		}

		/** Multiplier from the Pollen Processors (1.0 with none). */
		public double getMultiplier() {
			return multiplier;
		}

		/** FE per tick each bee makes, upgrades included. */
		public double getPowerPerBee() {
			return powerPerBee;
		}

		public void setPowerPerBee(double powerPerBee) {
			this.powerPerBee = powerPerBee;
		}

		/** Total FE per tick: the value set with setTotal, or bees * powerPerBee. */
		public double getTotal() {
			if (cancelled)
				return 0;
			return total != null ? total : bees.size() * powerPerBee;
		}

		public void setTotal(double total) {
			this.total = total;
		}

		public boolean isCancelled() {
			return cancelled;
		}

		public void setCancelled(boolean cancelled) {
			this.cancelled = cancelled;
		}
	}
}
