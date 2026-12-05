package net.mcreator.beegenerator.world.inventory;

import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.mcreator.beegenerator.init.BeegeneratorModMenus;
import net.mcreator.beegenerator.block.entity.BeepowerBlockEntity;

/**
 * The Bee Generator menu (container side). Two upgrade slots bound to the block entity's slots 0 and 1, plus the
 * player inventory. The screen is {@link net.mcreator.beegenerator.client.gui.PowerbeemenuScreen}.
 */
public class PowerbeemenuMenu extends AbstractContainerMenu {
	public final Level world;
	public final Player entity;
	public int x, y, z;
	private ContainerLevelAccess access = ContainerLevelAccess.NULL;
	private IItemHandler internal;
	private boolean bound = false;
	private BlockEntity boundBlockEntity = null;

	/** Client side: the block position is sent by NetworkHooks.openScreen. */
	public PowerbeemenuMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
		this(id, inv, extraData != null ? extraData.readBlockPos() : null);
	}

	public PowerbeemenuMenu(int id, Inventory inv, BlockPos pos) {
		super(BeegeneratorModMenus.POWERBEEMENU.get(), id);
		this.entity = inv.player;
		this.world = inv.player.level();
		this.internal = new ItemStackHandler(2);
		if (pos != null) {
			this.x = pos.getX();
			this.y = pos.getY();
			this.z = pos.getZ();
			access = ContainerLevelAccess.create(world, pos);
			boundBlockEntity = this.world.getBlockEntity(pos);
			if (boundBlockEntity instanceof BaseContainerBlockEntity baseContainerBlockEntity) {
				this.internal = new InvWrapper(baseContainerBlockEntity);
				this.bound = true;
			}
		}
		// the two upgrade slots: each accepts only its item tag, up to the configured limit
		this.addSlot(new UpgradeSlot(internal, BeepowerBlockEntity.POLLEN_SLOT, 16, 53));
		this.addSlot(new UpgradeSlot(internal, BeepowerBlockEntity.NECTAR_SLOT, 43, 53));
		for (int si = 0; si < 3; ++si)
			for (int sj = 0; sj < 9; ++sj)
				this.addSlot(new Slot(inv, sj + (si + 1) * 9, 8 + sj * 18, 84 + si * 18));
		for (int si = 0; si < 9; ++si)
			this.addSlot(new Slot(inv, si, 8 + si * 18, 142));
	}

	/** An upgrade slot: generation upgrades on the left, capacity upgrades on the right (see the item tags). */
	private static class UpgradeSlot extends SlotItemHandler {
		private final int index;

		UpgradeSlot(IItemHandler handler, int index, int x, int y) {
			super(handler, index, x, y);
			this.index = index;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return BeepowerBlockEntity.isValidUpgrade(index, stack);
		}

		@Override
		public int getMaxStackSize() {
			return BeepowerBlockEntity.slotLimit(index);
		}

		@Override
		public int getMaxStackSize(ItemStack stack) {
			return Math.min(stack.getMaxStackSize(), BeepowerBlockEntity.slotLimit(index));
		}
	}

	@Override
	public boolean stillValid(Player player) {
		if (this.bound && this.boundBlockEntity != null)
			return AbstractContainerMenu.stillValid(this.access, player, this.boundBlockEntity.getBlockState().getBlock());
		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		ItemStack itemstack = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack itemstack1 = slot.getItem();
			itemstack = itemstack1.copy();
			if (index < 2) {
				if (!this.moveItemStackTo(itemstack1, 2, this.slots.size(), true))
					return ItemStack.EMPTY;
				slot.onQuickCraft(itemstack1, itemstack);
			} else if (!this.moveItemStackTo(itemstack1, 0, 2, false)) {
				if (index < 2 + 27) {
					if (!this.moveItemStackTo(itemstack1, 2 + 27, this.slots.size(), true))
						return ItemStack.EMPTY;
				} else {
					if (!this.moveItemStackTo(itemstack1, 2, 2 + 27, false))
						return ItemStack.EMPTY;
				}
				return ItemStack.EMPTY;
			}
			if (itemstack1.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
			if (itemstack1.getCount() == itemstack.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTake(playerIn, itemstack1);
		}
		return itemstack;
	}

	@Override
	public void removed(Player playerIn) {
		super.removed(playerIn);
		// Unbound fallback inventory only (never happens for a real generator): give items back.
		if (!bound && playerIn instanceof ServerPlayer serverPlayer) {
			for (int i = 0; i < internal.getSlots(); ++i) {
				if (!serverPlayer.isAlive() || serverPlayer.hasDisconnected())
					playerIn.drop(internal.getStackInSlot(i), false);
				else
					playerIn.getInventory().placeItemBackInInventory(internal.getStackInSlot(i));
				if (internal instanceof IItemHandlerModifiable ihm)
					ihm.setStackInSlot(i, ItemStack.EMPTY);
			}
		}
	}

	// Copied from the original: only merge into slots that accept the item (hoppers can put anything in the upgrade slots).
	@Override
	protected boolean moveItemStackTo(ItemStack p_38904_, int p_38905_, int p_38906_, boolean p_38907_) {
		boolean flag = false;
		int i = p_38905_;
		if (p_38907_) {
			i = p_38906_ - 1;
		}
		if (p_38904_.isStackable()) {
			while (!p_38904_.isEmpty() && (p_38907_ ? i >= p_38905_ : i < p_38906_)) {
				Slot slot = this.slots.get(i);
				ItemStack itemstack = slot.getItem();
				if (slot.mayPlace(itemstack) && !itemstack.isEmpty() && ItemStack.isSameItemSameTags(p_38904_, itemstack)) {
					int j = itemstack.getCount() + p_38904_.getCount();
					int k = slot.getMaxStackSize(itemstack);
					if (j <= k) {
						p_38904_.setCount(0);
						itemstack.setCount(j);
						slot.set(itemstack);
						flag = true;
					} else if (itemstack.getCount() < k) {
						p_38904_.shrink(k - itemstack.getCount());
						itemstack.setCount(k);
						slot.set(itemstack);
						flag = true;
					}
				}
				if (p_38907_) {
					i--;
				} else {
					i++;
				}
			}
		}
		if (!p_38904_.isEmpty()) {
			if (p_38907_) {
				i = p_38906_ - 1;
			} else {
				i = p_38905_;
			}
			while (p_38907_ ? i >= p_38905_ : i < p_38906_) {
				Slot slot1 = this.slots.get(i);
				ItemStack itemstack1 = slot1.getItem();
				if (itemstack1.isEmpty() && slot1.mayPlace(p_38904_)) {
					int l = slot1.getMaxStackSize(p_38904_);
					slot1.setByPlayer(p_38904_.split(Math.min(p_38904_.getCount(), l)));
					slot1.setChanged();
					flag = true;
					break;
				}
				if (p_38907_) {
					i--;
				} else {
					i++;
				}
			}
		}
		return flag;
	}
}
