package net.mcreator.beegenerator.block.entity;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.beegenerator.world.inventory.PowerbeemenuMenu;
import net.mcreator.beegenerator.init.BeegeneratorModTags;
import net.mcreator.beegenerator.init.BeegeneratorModBlockEntities;
import net.mcreator.beegenerator.configuration.BeegenconfigConfiguration;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.stream.IntStream;


/**
 * The Bee Generator's block entity: the upgrade inventory, the energy buffer, and the numbers the menu shows.
 *
 * Slot 0 holds generation upgrades (Pollen Processors), slot 1 capacity upgrades (Nectar Capacitors). The inventory
 * has 9 slots because the original MCreator version did; slots 2 to 8 are unused but kept so items in old worlds are
 * not lost. The work itself is done by {@link net.mcreator.beegenerator.logic.BeeGeneratorLogic}, which writes the
 * results back through {@link #setStatus}.
 *
 * Client sync: the whole tag (energy, capacity, bee count, rate) goes to the client in the block update packet. The
 * logic sends at most one update per generator update and only when something changed, see {@link #consumeSyncFlag}.
 */
public class BeepowerBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {
	public static final int POLLEN_SLOT = 0, NECTAR_SLOT = 1;

	private NonNullList<ItemStack> stacks = NonNullList.withSize(9, ItemStack.EMPTY);
	/** Bees counted at the last update and the FE per tick they made; shown in the menu. */
	private int bees;
	private double generation;
	/** Fraction of an FE not paid out yet, so fractional rates (1.2 FE/t) average out exactly. */
	private double powerCarry;
	private boolean syncNeeded;

	public BeepowerBlockEntity(BlockPos position, BlockState state) {
		super(BeegeneratorModBlockEntities.BEEPOWER.get(), position, state);
	}

	/**
	 * The energy buffer. Capacity and transfer limits are set from the config on every update. Energy made by the
	 * bees goes in through {@link #generate}, which ignores the external input limit.
	 */
	public class BeeEnergyStorage extends EnergyStorage {
		BeeEnergyStorage() {
			super(50_000, 0, Integer.MAX_VALUE, 0);
		}

		public void configure(int capacity, int maxReceive, int maxExtract) {
			this.capacity = Math.max(1, capacity);
			this.maxReceive = Math.max(0, maxReceive);
			this.maxExtract = Math.max(0, maxExtract);
		}

		/** Adds energy from the bees; anything above capacity is lost. Returns the amount stored. */
		public int generate(int amount) {
			int added = Math.max(0, Math.min(capacity - energy, amount));
			if (added > 0) {
				energy += added;
				onChanged();
			}
			return added;
		}

		/** Takes energy out for the generator's own pushing, ignoring maxExtract. */
		public void consume(int amount) {
			if (amount > 0) {
				energy = Math.max(0, energy - amount);
				onChanged();
			}
		}

		@Override
		public int receiveEnergy(int maxReceive, boolean simulate) {
			int retval = super.receiveEnergy(maxReceive, simulate);
			if (!simulate && retval > 0)
				onChanged();
			return retval;
		}

		@Override
		public int extractEnergy(int maxExtract, boolean simulate) {
			int retval = super.extractEnergy(maxExtract, simulate);
			if (!simulate && retval > 0)
				onChanged();
			return retval;
		}

		/** Client side: the capacity comes from the synced tag. */
		void setCapacityClient(int capacity) {
			this.capacity = Math.max(1, capacity);
		}
	}

	private final BeeEnergyStorage energyStorage = new BeeEnergyStorage();
	// Forge capabilities: items through the sided wrapper (hoppers, pipes), energy on every side
	private final LazyOptional<? extends IItemHandler>[] sidedHandlers = SidedInvWrapper.create(this, Direction.values());
	private LazyOptional<IItemHandler> unsidedHandler = LazyOptional.of(() -> new InvWrapper(this));
	private LazyOptional<IEnergyStorage> energyHandler = LazyOptional.of(() -> this.energyStorage);

	private void onChanged() {
		setChanged();
		syncNeeded = true;
	}

	public BeeEnergyStorage getEnergyStorage() {
		return energyStorage;
	}

	public int getBees() {
		return bees;
	}

	/** FE per tick made at the last update. */
	public double getGeneration() {
		return generation;
	}

	public double getPowerCarry() {
		return powerCarry;
	}

	public void setPowerCarry(double powerCarry) {
		this.powerCarry = powerCarry;
	}

	/** Stores the latest bee count and rate; marks the block for a client update if either changed. */
	public void setStatus(int bees, double generation) {
		if (bees != this.bees || generation != this.generation) {
			this.bees = bees;
			this.generation = generation;
			syncNeeded = true;
		}
	}

	/** Returns true once after anything the client shows has changed. */
	public boolean consumeSyncFlag() {
		boolean result = syncNeeded;
		syncNeeded = false;
		return result;
	}

	@Override
	public void load(CompoundTag compound) {
		super.load(compound);
		if (!this.tryLoadLootTable(compound))
			this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(compound, this.stacks);
		// "energyStorage" is an int tag, the same format MCreator used, so 1.0.1 generators keep their energy
		if (compound.get("energyStorage") instanceof IntTag intTag)
			energyStorage.deserializeNBT(intTag);
		if (compound.contains("Capacity"))
			energyStorage.setCapacityClient(compound.getInt("Capacity"));
		bees = compound.getInt("Bees");
		generation = compound.getDouble("Generation");
		powerCarry = compound.getDouble("PowerCarry");
	}

	@Override
	public void saveAdditional(CompoundTag compound) {
		super.saveAdditional(compound);
		if (!this.trySaveLootTable(compound)) {
			ContainerHelper.saveAllItems(compound, this.stacks);
		}
		compound.put("energyStorage", energyStorage.serializeNBT());
		compound.putInt("Capacity", energyStorage.getMaxEnergyStored());
		compound.putInt("Bees", bees);
		compound.putDouble("Generation", generation);
		compound.putDouble("PowerCarry", powerCarry);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return this.saveWithFullMetadata();
	}

	@Override
	public int getContainerSize() {
		return stacks.size();
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack itemstack : this.stacks)
			if (!itemstack.isEmpty())
				return false;
		return true;
	}

	@Override
	public Component getDefaultName() {
		return Component.literal("beepower");
	}

	@Override
	public int getMaxStackSize() {
		return 64;
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return new PowerbeemenuMenu(id, inventory, this.worldPosition);
	}

	@Override
	public Component getDisplayName() {
		return Component.literal("Bee Generator");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.stacks;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> stacks) {
		this.stacks = stacks;
	}

	/** Most upgrades a slot may hold, from the config. */
	public static int slotLimit(int index) {
		return index == POLLEN_SLOT ? BeegenconfigConfiguration.MAX_POLLEN_PROCESSORS.get() : index == NECTAR_SLOT ? BeegenconfigConfiguration.MAX_NECTAR_CAPACITORS.get() : 0;
	}

	/** Whether an item belongs in a slot: generation upgrades left, capacity upgrades right, nothing elsewhere. */
	public static boolean isValidUpgrade(int index, ItemStack stack) {
		return index == POLLEN_SLOT ? stack.is(BeegeneratorModTags.GENERATION_UPGRADES) : index == NECTAR_SLOT && stack.is(BeegeneratorModTags.CAPACITY_UPGRADES);
	}

	/** Used by hoppers and pipes: only matching upgrades, and only up to the slot limit. */
	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		return isValidUpgrade(index, stack) && getItem(index).getCount() < slotLimit(index);
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return IntStream.range(0, this.getContainerSize()).toArray();
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemstack, @Nullable Direction direction) {
		return this.canPlaceItem(index, itemstack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack itemstack, Direction direction) {
		return true;
	}

	@Override
	public <T> @Nonnull LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction facing) {
		if (!this.remove) {
			if (capability == ForgeCapabilities.ITEM_HANDLER)
				return facing == null ? unsidedHandler.cast() : sidedHandlers[facing.ordinal()].cast();
			if (capability == ForgeCapabilities.ENERGY)
				return energyHandler.cast();
		}
		return super.getCapability(capability, facing);
	}

	@Override
	public void invalidateCaps() {
		super.invalidateCaps();
		for (LazyOptional<? extends IItemHandler> handler : sidedHandlers)
			handler.invalidate();
		unsidedHandler.invalidate();
		energyHandler.invalidate();
	}

	@Override
	public void reviveCaps() {
		super.reviveCaps();
		unsidedHandler = LazyOptional.of(() -> new InvWrapper(this));
		energyHandler = LazyOptional.of(() -> this.energyStorage);
	}
}
