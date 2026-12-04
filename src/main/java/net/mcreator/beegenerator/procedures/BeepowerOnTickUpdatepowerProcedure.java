package net.mcreator.beegenerator.procedures;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import net.neoforged.neoforge.capabilities.Capabilities;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;

import net.mcreator.beegenerator.configuration.BeegenconfigConfiguration;

public class BeepowerOnTickUpdatepowerProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z) {
		double configPower = 0;
		if (world instanceof ILevelExtension _ext) {
			IEnergyStorage _entityStorage = _ext.getCapability(Capabilities.EnergyStorage.BLOCK, BlockPos.containing(x, y, z), null);
			if (_entityStorage != null)
				_entityStorage.receiveEnergy(0, false);
		}
		configPower = (double) BeegenconfigConfiguration.POWER_PER_BEE.get();
		if (world instanceof net.minecraft.world.level.Level _level && !_level.isClientSide()) {
			int ix = (int) x;
			int iy = (int) y;
			int iz = (int) z;
			net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(ix, iy, iz);
			// --- 1. NEW BALANCED MATH VARIABLES ---
			double genMultiplier = 1.0;
			int bonusCapacity = 0;
			var itemHandler = _level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, pos, null);
			if (itemHandler != null) {
				net.minecraft.world.item.ItemStack slot0 = itemHandler.getStackInSlot(0);
				net.minecraft.world.item.ItemStack slot1 = itemHandler.getStackInSlot(1);
				if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(slot0.getItem()).toString().equals("beegenerator:pollen_processor")) {
					genMultiplier = Math.pow(1.2, slot0.getCount());
				}
				if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(slot1.getItem()).toString().equals("beegenerator:nectar_capacitor")) {
					bonusCapacity = 50000 * slot1.getCount();
				}
			}
			// --- 2. DYNAMIC CAPACITY UPGRADE ---
			var energyHandler = _level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK, pos, null);
			if (energyHandler != null) {
				try {
					int baseCapacity = 50000;
					int newCapacity = baseCapacity + bonusCapacity;
					Class<?> clazz = energyHandler.getClass();
					java.lang.reflect.Field capacityField = null;
					while (clazz != null && capacityField == null) {
						try {
							capacityField = clazz.getDeclaredField("capacity");
						} catch (NoSuchFieldException e) {
							clazz = clazz.getSuperclass();
						}
					}
					if (capacityField != null) {
						capacityField.setAccessible(true);
						capacityField.set(energyHandler, newCapacity);
					}
				} catch (Exception e) {
				}
			}
			// --- 3. BALANCE CONFIGURATION & BEES ---
			// exact FE/t per bee; fractions carry over between ticks so every upgrade counts (1.0.2 and earlier rounded each bee down)
			double powerPerBee = configPower * genMultiplier;
			int totalPower = 0;
			double totalExact = 0;
			net.minecraft.core.BlockPos abovePos = new net.minecraft.core.BlockPos(ix, iy + 1, iz);
			net.minecraft.world.level.block.state.BlockState stateAbove = _level.getBlockState(abovePos);
			if (stateAbove.is(net.minecraft.tags.BlockTags.FENCES)) {
				net.minecraft.world.phys.AABB bb = new net.minecraft.world.phys.AABB(ix - 10, iy - 10, iz - 10, ix + 10, iy + 10, iz + 10);
				java.util.List<net.minecraft.world.entity.Mob> mobs = _level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, bb);
				int validBees = 0;
				for (net.minecraft.world.entity.Mob mob : mobs) {
					String entityId = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
					if (entityId.contains("bee")) {
						if (mob.isLeashed() && mob.getLeashHolder() instanceof net.minecraft.world.entity.decoration.LeashFenceKnotEntity knot) {
							if (knot.blockPosition().equals(abovePos)) {
								validBees++;
								// ==========================================
								// CUSTOM AE2-STYLE LIGHTNING & VORTEX HOVER
								// ==========================================
								if (_level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
									// Dynamically finds your custom YellowZap particle!
									net.minecraft.core.particles.SimpleParticleType customLightning = (net.minecraft.core.particles.SimpleParticleType) net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE
											.get(net.minecraft.resources.ResourceLocation.parse("beegenerator:yellow_zap"));
									// Add a random chance so it zaps dynamically, not just a solid wall of lightning
									if (customLightning != null && Math.random() < 0.25) {
										// Spawns the animated lightning bolt around the bee!
										serverLevel.sendParticles(customLightning, mob.getX(), mob.getY() + 0.5, mob.getZ(), 1, 0.4, 0.4, 0.4, 0.0);
									} else if (customLightning == null && Math.random() < 0.1) {
										// Failsafe fallback to sparks if the name is wrong
										serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, mob.getX(), mob.getY() + 0.4, mob.getZ(), 1, 0.2, 0.2, 0.2, 0.01);
									}
								}
								double cx = ix + 0.5;
								double cz = iz + 0.5;
								double mx = mob.getX();
								double mz = mob.getZ();
								double my = mob.getY();
								double dx = mx - cx;
								double dz = mz - cz;
								double dist = Math.sqrt(dx * dx + dz * dz);
								if (dist > 0.1) {
									double tx = -dz / dist;
									double tz = dx / dist;
									double orbitSpeed = 0.15;
									double inX = -dx / dist;
									double inZ = -dz / dist;
									double inwardPull = (dist > 3.0) ? 0.05 : 0.0;
									double targetY = iy + 1.5;
									double verticalPull = 0.0;
									if (my < targetY) {
										verticalPull = 0.05;
									} else if (my > targetY + 1.0) {
										verticalPull = -0.02;
									}
									net.minecraft.world.phys.Vec3 currentMotion = mob.getDeltaMovement();
									mob.setDeltaMovement(currentMotion.x * 0.8 + (tx * orbitSpeed) + (inX * inwardPull), currentMotion.y * 0.85 + verticalPull, currentMotion.z * 0.8 + (tz * orbitSpeed) + (inZ * inwardPull));
								}
								// ==========================================
							}
						}
					}
				}
				if (validBees > 0 && energyHandler != null) {
					net.minecraft.world.level.block.entity.BlockEntity carryBe = _level.getBlockEntity(pos);
					double exact = validBees * powerPerBee;
					double carry = carryBe != null ? carryBe.getPersistentData().getDouble("powerCarry") : 0;
					int whole = (int) Math.floor(exact + carry);
					if (carryBe != null)
						carryBe.getPersistentData().putDouble("powerCarry", exact + carry - whole);
					energyHandler.receiveEnergy(whole, false);
					totalPower = (int) Math.round(exact); // shown in the GUI as FE/t
					totalExact = exact;
				}
			}
			// --- 4. SAVE TO MEMORY FOR THE GUI ---
			net.minecraft.world.level.block.entity.BlockEntity be = _level.getBlockEntity(pos);
			if (be != null)
				be.getPersistentData().putInt("genDisplay", totalPower);
				be.getPersistentData().putDouble("genDisplayExact", totalExact);
		}
	}
}