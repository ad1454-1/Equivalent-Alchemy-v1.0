package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Condenser GUI: input (0), target (1, read only), output (2) plus the player inventory; the EMC progress is shown through container data.
 */
public class CondenserMenu extends AbstractContainerMenu {

	private final BlockPos pos;
	private final ServerPlayer serverPlayer;
	private final Container inventory;
	private final ContainerData data;

	public CondenserMenu(int windowId, Inventory inventory, BlockPos pos) {
		this(windowId, inventory, null, pos);
	}

	public CondenserMenu(int windowId, Inventory inventory, Player player, BlockPos pos) {
		super(PE211.CONDENSER_MENU, windowId);
		this.pos = pos;
		this.serverPlayer = player instanceof ServerPlayer serverPlayer ? serverPlayer : null;
		Container container = new SimpleContainer(CondenserBlockEntity.SLOT_COUNT);
		if (this.serverPlayer != null) {
			BlockEntity blockEntity = this.serverPlayer.level().getBlockEntity(pos);
			if (blockEntity instanceof CondenserBlockEntity condenser) {
				container = condenser.getInventory();
			}
		}
		this.inventory = container;
		this.addSlot(new Slot(this.inventory, CondenserBlockEntity.TARGET_SLOT, (12), (6)) {
			@Override
			public boolean mayPickup(Player player) {
				return true;
			}
		});
		for (int i = 0; i < 7; i++) {
			for (int j = 0; j < 13; j++) {
				this.addSlot(new Slot(this.inventory, CondenserBlockEntity.INPUT_START + j + i * 13, (12 + j * 18), (26 + i * 18)));
			}
		}
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9,
						(48 + col * 18),
						(154 + row * 18)));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(inventory, col,
					(48 + col * 18),
					(212)));
		}
		if (this.serverPlayer != null) {
			this.data = new ContainerData() {
				@Override
				public int get(int index) {
					CondenserBlockEntity condenser = condenser();
					long emc = condenser == null ? 0L : condenser.getEmc();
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

	private CondenserBlockEntity condenser() {
		if (this.serverPlayer == null) {
			return null;
		}
		BlockEntity blockEntity = this.serverPlayer.level().getBlockEntity(this.pos);
		return blockEntity instanceof CondenserBlockEntity condenser ? condenser : null;
	}

	public long getRequiredEmc() {
		ItemStack target = this.inventory.getItem(CondenserBlockEntity.TARGET_SLOT);
		return target.isEmpty() ? 0L : moze_intel.projecte.EmcValues.value(target.getItem());
	}

	public int getProgressScaled() {
		long required = getRequiredEmc();
		if (required <= 0L) {
			return 0;
		}
		return (int) Math.min(102L, (long) (102.0D * Math.min(1.0D, (double) getEmc() / required)));
	}

	public long getEmc() {
		return (this.data.get(0) & 0xFFFFFFFFL) | ((long) this.data.get(1) << 32);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem() || index == CondenserBlockEntity.TARGET_SLOT) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (index < CondenserBlockEntity.SLOT_COUNT) {
			if (!this.moveItemStackTo(stack, CondenserBlockEntity.SLOT_COUNT, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, CondenserBlockEntity.INPUT_START, CondenserBlockEntity.SLOT_COUNT, false)) {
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
