package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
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
 * Condenser MK2 menu: target slot, 42 inputs and 42 outputs.
 */
public class CondenserMK2Menu extends AbstractContainerMenu {

	private final BlockPos pos;
	private final ServerPlayer serverPlayer;
	private final SimpleContainer inventory;
	private final ContainerData data;

	public CondenserMK2Menu(int windowId, Inventory playerInventory, BlockPos pos) {
		this(windowId, playerInventory, pos, null);
	}

	public CondenserMK2Menu(int windowId, Inventory playerInventory, Player player, BlockPos pos) {
		this(windowId, playerInventory, pos, player instanceof ServerPlayer serverPlayer ? serverPlayer : null);
	}

	private CondenserMK2Menu(int windowId, Inventory playerInventory, BlockPos pos, ServerPlayer serverPlayer) {
		super(PE211.CONDENSER_MK2_MENU, windowId);
		this.pos = pos;
		this.serverPlayer = serverPlayer;
		SimpleContainer container = new SimpleContainer(CondenserMK2BlockEntity.SIZE);
		if (serverPlayer != null && serverPlayer.level().getBlockEntity(pos) instanceof CondenserMK2BlockEntity condenser) {
			container = condenser.getInventory();
		}
		this.inventory = container;
		this.addSlot(new Slot(this.inventory, CondenserMK2BlockEntity.TARGET_SLOT, (12), (6)) {
			@Override
			public boolean mayPickup(Player player) {
				return false;
			}
		});
		for (int i = 0; i < CondenserMK2BlockEntity.INPUT_COUNT; i++) {
			this.addSlot(new Slot(this.inventory, CondenserMK2BlockEntity.INPUT_START + i, (12 + (i % 6) * 18), (26 + (i / 6) * 18)));
		}
		for (int i = 0; i < CondenserMK2BlockEntity.OUTPUT_COUNT; i++) {
			this.addSlot(new Slot(this.inventory, CondenserMK2BlockEntity.OUTPUT_START + i, (138 + (i % 6) * 18), (26 + (i / 6) * 18)) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}
			});
		}
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9,
						(48 + col * 18),
						(154 + row * 18)));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col,
					(48 + col * 18),
					(212)));
		}
		if (serverPlayer != null) {
			this.data = new ContainerData() {
				@Override
				public int get(int index) {
					CondenserMK2BlockEntity condenser = condenser();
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

	private CondenserMK2BlockEntity condenser() {
		if (this.serverPlayer == null) {
			return null;
		}
		BlockEntity blockEntity = this.serverPlayer.level().getBlockEntity(this.pos);
		return blockEntity instanceof CondenserMK2BlockEntity condenser ? condenser : null;
	}

	public long getRequiredEmc() {
		ItemStack target = this.inventory.getItem(CondenserMK2BlockEntity.TARGET_SLOT);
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
	public boolean stillValid(Player player) {
		//Original CondenserMK2Container inherits CondenserContainer#stillValid: 8 block distance
		return player.distanceToSqr(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) < 64.0D;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem() || index == CondenserMK2BlockEntity.TARGET_SLOT) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (index < CondenserMK2BlockEntity.SIZE) {
			if (!this.moveItemStackTo(stack, CondenserMK2BlockEntity.SIZE, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, CondenserMK2BlockEntity.INPUT_START,
				CondenserMK2BlockEntity.INPUT_START + CondenserMK2BlockEntity.INPUT_COUNT, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return copy;
	}
}
