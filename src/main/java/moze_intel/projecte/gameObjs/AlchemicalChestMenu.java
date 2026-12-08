package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 104-slot alchemical chest menu, using the original 13 x 8 layout and the original player inventory position (48, 152).
 */
public class AlchemicalChestMenu extends AbstractContainerMenu {

	public static final int CHEST_COLUMNS = 13;
	public static final int CHEST_ROWS = 8;
	public static final int CHEST_SIZE = CHEST_COLUMNS * CHEST_ROWS;

	private final BlockPos pos;
	private final ServerPlayer serverPlayer;

	public AlchemicalChestMenu(int windowId, Inventory inventory, BlockPos pos) {
		this(windowId, inventory, null, pos);
	}

	public AlchemicalChestMenu(int windowId, Inventory inventory, Player player, BlockPos pos) {
		super(PE211.ALCHEMICAL_CHEST_MENU, windowId);
		this.pos = pos;
		this.serverPlayer = player instanceof ServerPlayer serverPlayer ? serverPlayer : null;
		Container container = new SimpleContainer(CHEST_SIZE);
		if (this.serverPlayer != null) {
			BlockEntity blockEntity = this.serverPlayer.level().getBlockEntity(pos);
			if (blockEntity instanceof AlchemicalChestBlockEntity chest) {
				container = chest.getInventory();
			}
		}
		for (int row = 0; row < CHEST_ROWS; row++) {
			for (int column = 0; column < CHEST_COLUMNS; column++) {
				this.addSlot(new Slot(container, column + row * CHEST_COLUMNS, (12 + column * 18), (5 + row * 18)));
			}
		}
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				this.addSlot(new Slot(inventory, column + row * 9 + 9,
						(48 + column * 18),
						(152 + row * 18)));
			}
		}
		for (int column = 0; column < 9; column++) {
			this.addSlot(new Slot(inventory, column,
					(48 + column * 18),
					(210)));
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (index < CHEST_SIZE) {
			if (!moveItemStackTo(stack, CHEST_SIZE, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!moveItemStackTo(stack, 0, CHEST_SIZE, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.set(ItemStack.EMPTY);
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
