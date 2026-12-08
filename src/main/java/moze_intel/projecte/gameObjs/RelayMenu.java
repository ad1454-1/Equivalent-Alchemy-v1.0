package moze_intel.projecte.gameObjs;

import moze_intel.projecte.EmcStore;
import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Relay GUI: shows the relay buffer and button 0 drains it into the player's account.
 */
public class RelayMenu extends AbstractContainerMenu {

	private final BlockPos pos;
	private final ServerPlayer serverPlayer;
	private final SimpleContainer fuel;
	private final SimpleContainer charge;
	private final SimpleContainer storage;
	private final ContainerData data;
	private final long maxEmc;

	public RelayMenu(int windowId, Inventory inventory, BlockPos pos) {
		this(windowId, inventory, pos, null);
	}

	public RelayMenu(int windowId, Inventory inventory, Player player, BlockPos pos) {
		this(windowId, inventory, pos, player instanceof ServerPlayer serverPlayer ? serverPlayer : null);
	}

	private RelayMenu(int windowId, Inventory inventory, BlockPos pos, ServerPlayer serverPlayer) {
		super(PE211.RELAY_MENU, windowId);
		this.pos = pos;
		this.serverPlayer = serverPlayer;
		RelayBlockEntity relay = relay();
		long maxEmc = relay == null ? 100_000L : relay.getMaxEmc();
		if (relay == null && inventory.player.level().getBlockState(pos).getBlock() instanceof RelayBlock block) {
			maxEmc = block.tier().maxEmc;
		}
		this.maxEmc = maxEmc;
		this.fuel = relay != null ? relay.getFuel() : new SimpleContainer(1);
		this.charge = relay != null ? relay.getCharge() : new SimpleContainer(1);
		this.storage = relay != null ? relay.getStorage() : new SimpleContainer(tierStorageSlots(inventory, pos));
		boolean mk3 = this.storage.getContainerSize() >= 20;
		boolean mk2 = !mk3 && this.storage.getContainerSize() >= 12;
		int chargeX = mk3 ? 164 : mk2 ? 144 : 127;
		int chargeY = mk3 ? 58 : mk2 ? 44 : 43;
		int fuelX = mk3 ? 104 : mk2 ? 84 : 67;
		int fuelY = mk3 ? 58 : mk2 ? 44 : 43;
		this.addSlot(new Slot(this.charge, 0, chargeX, chargeY) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.getItem() instanceof KleinStarItem;
			}
		});
		this.addSlot(new Slot(this.fuel, 0, fuelX, fuelY));
		int storageSize = this.storage.getContainerSize();
		int rows = storageSize >= 20 ? 5 : storageSize >= 12 ? 4 : 3;
		int columns = Math.max(1, storageSize / rows);
		int storageX = columns == 2 ? 27 : columns == 3 ? 26 : 28;
		int storageY = columns == 2 ? 17 : 18;
		int counter = 0;
		for (int row = rows - 1; row >= 0; row--) {
			for (int column = columns - 1; column >= 0; column--) {
				if (counter >= storageSize) {
					continue;
				}
				this.addSlot(new Slot(this.storage, counter++, storageX + column * 18, storageY + row * 18));
			}
		}
		int invX = columns == 2 ? 8 : columns == 3 ? 16 : 26;
		int invY = columns == 2 ? 95 : columns == 3 ? 101 : 113;
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9,
						invX + col * 18,
						invY + row * 18));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(inventory, col,
					invX + col * 18,
					invY + 58));
		}
		if (serverPlayer != null) {
			this.data = new ContainerData() {
				@Override
				public int get(int index) {
					RelayBlockEntity relay = relay();
					long emc = relay == null ? 0L : relay.getEmc();
					return index == 0 ? (int) (emc & 0xFFFFFFFFL) : (int) ((emc >>> 32) & 0xFFFFFFFFL);
				}

				@Override
				public void set(int index, int value) {
				}

				@Override
				public int getCount() {
					return 2;
				}
			};
		} else {
			this.data = new SimpleContainerData(2);
		}
		this.addDataSlots(this.data);
	}

	public BlockPos getPos() {
		return this.pos;
	}

	private RelayBlockEntity relay() {
		if (this.serverPlayer == null) {
			return null;
		}
		BlockEntity blockEntity = this.serverPlayer.level().getBlockEntity(this.pos);
		return blockEntity instanceof RelayBlockEntity relay ? relay : null;
	}

	public long getMaxEmc() {
		return this.maxEmc;
	}

	public int getStorageSize() {
		return this.storage.getContainerSize();
	}

	/** Client-side fallback before the block entity is available: derive the storage size from the placed block's tier. */
	private static int tierStorageSlots(Inventory inventory, BlockPos pos) {
		if (inventory.player.level().getBlockState(pos).getBlock() instanceof RelayBlock block) {
			return block.tier().storageSlots;
		}
		return RelayBlockEntity.Tier.MK1.storageSlots;
	}

	/** Native GUI size of the tier texture: MK1 175x176, MK2 193x185, MK3 212x197. */
	public static int guiWidth(int storageSize) {
		return storageSize >= 20 ? 212 : storageSize >= 12 ? 193 : 175;
	}

	public static int guiHeight(int storageSize) {
		return storageSize >= 20 ? 194 : storageSize >= 12 ? 182 : 176;
	}

	public long getEmc() {
		return (this.data.get(0) & 0xFFFFFFFFL) | ((long) this.data.get(1) << 32);
	}


	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		// Slots: 0 = Klein charge, 1 = fuel, 2..2+storageSize = storage, then the player inventory. The tier changes the
		// storage size (6/12/20), so never hard-code the boundary.
		int storageEnd = 2 + this.storage.getContainerSize();
		if (index < storageEnd) {
			if (!this.moveItemStackTo(stack, storageEnd, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (stack.getItem() instanceof KleinStarItem) {
			if (!this.moveItemStackTo(stack, 0, 1, false)) {
				return ItemStack.EMPTY;
			}
		} else if (moze_intel.projecte.EmcValues.value(stack.getItem()) > 0) {
			if (!this.moveItemStackTo(stack, 1, 2, false)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, 2, storageEnd, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return copy;
	}

	@Override
	public boolean stillValid(Player player) {
		return player.distanceToSqr(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) < 64.0D;
	}
}
