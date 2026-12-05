package net.mcreator.beegenerator.logic;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.beegenerator.api.BeeGeneratorHooks;
import net.mcreator.beegenerator.block.entity.BeepowerBlockEntity;
import net.mcreator.beegenerator.configuration.BeegenconfigConfiguration;
import net.mcreator.beegenerator.init.BeegeneratorModParticleTypes;
import net.mcreator.beegenerator.init.BeegeneratorModTags;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One generator update, run on the server every update_interval ticks from
 * {@link net.mcreator.beegenerator.block.BeepowerBlock#tick}. (This replaces the MCreator procedure
 * BeepowerOnTickUpdatepowerProcedure from 1.0.1.)
 *
 * Order of work:
 * 1. Count the upgrades and set the storage size and transfer limits from the config.
 * 2. Find the bees: creatures within bee_search_radius, leashed to a knot on the post block directly above, that
 *    pass {@link #isPowerBee}. At most max_bees are used.
 * 3. Work out FE per tick: bees * power_per_bee * Pollen Processor multiplier, then let hooks (KubeJS) change it.
 * 4. Pay out rate * interval FE, keeping any fraction for the next update, steer the bees round the post and spawn
 *    sparks, then push energy into neighbours.
 * 5. Store the count and rate for the menu and send one block update if anything the client shows changed.
 */
public final class BeeGeneratorLogic {
	private BeeGeneratorLogic() {
	}

	public static void tick(ServerLevel level, BlockPos pos, BeepowerBlockEntity be) {
		int interval = BeegenconfigConfiguration.UPDATE_INTERVAL.get();

		// 1. upgrades and storage
		int processors = upgradeCount(be, BeepowerBlockEntity.POLLEN_SLOT);
		int capacitors = upgradeCount(be, BeepowerBlockEntity.NECTAR_SLOT);
		long baseCapacity = BeegenconfigConfiguration.BASE_CAPACITY.get();
		long capacity = baseCapacity + (long) BeegenconfigConfiguration.CAPACITY_PER_NECTAR_CAPACITOR.get() * capacitors;
		BeeGeneratorHooks.CapacityContext capacityCtx = new BeeGeneratorHooks.CapacityContext(level, pos, capacitors, baseCapacity, capacity);
		BeeGeneratorHooks.fireCapacity(capacityCtx);
		capacity = Math.max(1, Math.min(Integer.MAX_VALUE, capacityCtx.getCapacity()));
		BeepowerBlockEntity.BeeEnergyStorage storage = be.getEnergyStorage();
		storage.configure((int) capacity, BeegenconfigConfiguration.MAX_INPUT.get(), BeegenconfigConfiguration.MAX_EXTRACT.get());

		// 2. bees
		List<Mob> bees = findBees(level, pos);

		// 3. power, FE per tick
		double basePerBee = BeegenconfigConfiguration.POWER_PER_BEE.get();
		BeeGeneratorHooks.PowerContext powerCtx = new BeeGeneratorHooks.PowerContext(level, pos, bees, processors, capacitors, basePerBee, pollenMultiplier(processors));
		BeeGeneratorHooks.firePower(powerCtx);
		double rate = Math.max(0, powerCtx.getTotal());
		if (Double.isNaN(rate) || Double.isInfinite(rate))
			rate = 0;

		// 4. pay out; the carry keeps fractions so 1.2 FE/t really averages 1.2
		if (rate > 0) {
			double exact = rate * interval + be.getPowerCarry();
			int whole = (int) Math.min(Integer.MAX_VALUE, Math.floor(exact));
			be.setPowerCarry(exact - whole);
			storage.generate(whole);
		}
		for (Mob bee : bees) {
			orbit(bee, pos);
			sparks(level, bee);
		}
		pushEnergy(level, pos, storage, interval);

		// 5. menu numbers and client sync
		be.setStatus(bees.size(), rate);
		if (be.consumeSyncFlag())
			level.sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), 2);
	}

	/** Upgrades in a slot that are in the right tag, capped by the slot's config limit. Extra items do nothing. */
	public static int upgradeCount(BeepowerBlockEntity be, int slot) {
		ItemStack stack = be.getItem(slot);
		return BeepowerBlockEntity.isValidUpgrade(slot, stack) ? Math.min(stack.getCount(), BeepowerBlockEntity.slotLimit(slot)) : 0;
	}

	/** Output multiplier for a number of Pollen Processors, following pollen_multiplier and pollen_stacking. */
	public static double pollenMultiplier(int processors) {
		double m = BeegenconfigConfiguration.POLLEN_MULTIPLIER.get();
		if (BeegenconfigConfiguration.POLLEN_STACKING.get() == BeegenconfigConfiguration.Stacking.ADDITIVE)
			return 1 + (m - 1) * processors;
		return Math.pow(m, processors);
	}

	/** Whether the block above the generator is a valid post (block tag beegenerator:bee_posts). */
	public static boolean hasPost(Level level, BlockPos pos) {
		return level.getBlockState(pos.above()).is(BeegeneratorModTags.BEE_POSTS);
	}

	/** The bees working for the generator at pos, in the order the world returns them, at most max_bees. */
	public static List<Mob> findBees(ServerLevel level, BlockPos pos) {
		List<Mob> result = new ArrayList<>();
		if (!hasPost(level, pos))
			return result;
		BlockPos post = pos.above();
		int radius = BeegenconfigConfiguration.BEE_SEARCH_RADIUS.get();
		int max = BeegenconfigConfiguration.MAX_BEES.get();
		for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(radius))) {
			if (!(mob.isLeashed() && mob.getLeashHolder() instanceof LeashFenceKnotEntity knot && knot.blockPosition().equals(post)))
				continue;
			boolean counts = isPowerBee(mob);
			if (BeeGeneratorHooks.hasBeeCheckListeners()) {
				BeeGeneratorHooks.BeeCheck check = new BeeGeneratorHooks.BeeCheck(level, pos, mob, counts);
				BeeGeneratorHooks.fireBeeCheck(check);
				counts = check.isPowerBee();
			}
			if (counts) {
				result.add(mob);
				if (max > 0 && result.size() >= max)
					break;
			}
		}
		return result;
	}

	/**
	 * The tag and name rules: in beegenerator:power_bees counts; in beegenerator:not_power_bees never counts;
	 * otherwise, if match_bees_by_name is on, the registry id (like "productivebees:configurable_bee") must contain
	 * bee_name_match.
	 */
	public static boolean isPowerBee(Mob mob) {
		if (mob.getType().is(BeegeneratorModTags.POWER_BEES))
			return true;
		if (mob.getType().is(BeegeneratorModTags.NOT_POWER_BEES))
			return false;
		if (!BeegenconfigConfiguration.MATCH_BEES_BY_NAME.get())
			return false;
		String match = BeegenconfigConfiguration.BEE_NAME_MATCH.get().toLowerCase(Locale.ROOT);
		return !match.isEmpty() && BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString().contains(match);
	}

	/**
	 * Nudges a bee into a circle around the post: a sideways push (tangent to the circle), a pull back towards the
	 * post when it strays past orbit_radius, and a gentle lift or drop towards orbit_height. The old motion is damped
	 * so the forces settle into a steady loop instead of building up.
	 */
	private static void orbit(Mob mob, BlockPos pos) {
		if (!BeegenconfigConfiguration.ORBIT_ENABLED.get())
			return;
		double dx = mob.getX() - (pos.getX() + 0.5);
		double dz = mob.getZ() - (pos.getZ() + 0.5);
		double dist = Math.sqrt(dx * dx + dz * dz);
		if (dist <= 0.1)
			return; // right on the post: no direction to push in
		double speed = BeegenconfigConfiguration.ORBIT_SPEED.get();
		double tx = -dz / dist, tz = dx / dist; // tangent
		double inX = -dx / dist, inZ = -dz / dist; // towards the post
		double pull = dist > BeegenconfigConfiguration.ORBIT_RADIUS.get() ? BeegenconfigConfiguration.ORBIT_PULL.get() : 0.0;
		double targetY = pos.getY() + BeegenconfigConfiguration.ORBIT_HEIGHT.get();
		double lift = mob.getY() < targetY ? 0.05 : mob.getY() > targetY + 1.0 ? -0.02 : 0.0;
		Vec3 m = mob.getDeltaMovement();
		mob.setDeltaMovement(m.x * 0.8 + tx * speed + inX * pull, m.y * 0.85 + lift, m.z * 0.8 + tz * speed + inZ * pull);
	}

	private static void sparks(ServerLevel level, Mob mob) {
		if (BeegenconfigConfiguration.PARTICLES_ENABLED.get() && level.random.nextDouble() < BeegenconfigConfiguration.PARTICLE_CHANCE.get())
			level.sendParticles(BeegeneratorModParticleTypes.YELLOW_ZAP.get(), mob.getX(), mob.getY() + 0.5, mob.getZ(), 1, 0.4, 0.4, 0.4, 0.0);
	}

	/**
	 * Pushes up to output_per_side FE per tick (times the interval, since this runs once per update) into every
	 * neighbour that accepts energy. Other Bee Generators are skipped so two generators never pass energy back and
	 * forth when max_input is above 0.
	 */
	private static void pushEnergy(ServerLevel level, BlockPos pos, BeepowerBlockEntity.BeeEnergyStorage storage, int interval) {
		long perSide = (long) BeegenconfigConfiguration.OUTPUT_PER_SIDE.get() * interval;
		if (perSide <= 0)
			return;
		for (Direction dir : Direction.values()) {
			if (storage.getEnergyStored() <= 0)
				return;
			BlockPos target = pos.relative(dir);
			BlockEntity targetBe = level.getBlockEntity(target);
			if (targetBe == null || targetBe instanceof BeepowerBlockEntity)
				continue;
			IEnergyStorage neighbour = targetBe.getCapability(ForgeCapabilities.ENERGY, dir.getOpposite()).orElse(null);
			if (neighbour == null || !neighbour.canReceive())
				continue;
			int offer = (int) Math.min(storage.getEnergyStored(), perSide);
			int accepted = neighbour.receiveEnergy(offer, false);
			storage.consume(accepted);
		}
	}
}
