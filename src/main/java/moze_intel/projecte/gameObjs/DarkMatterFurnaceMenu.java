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
 * Matter furnace GUI: DM 9+1+9, RM 13+1+13. Progress/burn are exposed through container data.
 */
public class DarkMatterFurnaceMenu extends AbstractContainerMenu {

	private final BlockPos pos;
	private final ServerPlayer serverPlayer;
	private final Container inventory;
	private final ContainerData data;
	private final int inputSlots;
	private final int fuelSlot;
	private final int outputStart;
	private final int outputSlots;

	public DarkMatterFurnaceMenu(int windowId, Inventory inventory, BlockPos pos) {
		this(windowId, inventory, null, pos);
	}

	public DarkMatterFurnaceMenu(int windowId, Inventory inventory, Player player, BlockPos pos) {
		super(PE211.DARK_MATTER_FURNACE_MENU, windowId);
		this.pos = pos;
		this.serverPlayer = player instanceof ServerPlayer serverPlayer ? serverPlayer : null;
		BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);
		DarkMatterFurnaceBlockEntity furnace = blockEntity instanceof DarkMatterFurnaceBlockEntity value ? value : null;
		int fallbackInputSlots = inventory.player.level().getBlockState(pos).is(PE211.RED_MATTER_FURNACE)
				? DarkMatterFurnaceBlockEntity.RM_INPUT_SLOTS : DarkMatterFurnaceBlockEntity.DM_INPUT_SLOTS;
		this.inputSlots = furnace == null ? fallbackInputSlots : furnace.inputSlots();
		this.fuelSlot = this.inputSlots;
		this.outputStart = this.inputSlots + 1;
		this.outputSlots = this.inputSlots;
		Container container = furnace == null ? new SimpleContainer(this.inputSlots * 2 + 1) : furnace.getInventory();
		this.inventory = container;

		//Original DMFurnaceContainer uses x=49, RMFurnaceContainer uses x=65
		int columnX = this.inputSlots == 13 ? 65 : 49;
		this.addSlot(new Slot(this.inventory, this.fuelSlot, columnX, (53)));
		this.addSlot(new Slot(this.inventory, 0, columnX, (17)));
		int counter = 1;
		int storageRows = this.inputSlots == 13 ? 3 : 2;
		int inputX = this.inputSlots == 13 ? 11 : 13;
		for (int i = storageRows - 1; i >= 0; i--) {
			for (int j = 3; j >= 0; j--) {
				this.addSlot(new Slot(this.inventory, counter++, (inputX + i * 18), (8 + j * 18)));
			}
		}
		this.addSlot(new Slot(this.inventory, this.outputStart, (this.inputSlots == 13 ? 125 : 109), (35)) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});
		counter = this.outputSlots - 1;
		int outputX = this.inputSlots == 13 ? 147 : 131;
		for (int i = 0; i < storageRows; i++) {
			for (int j = 0; j < 4; j++) {
				int outputIndex = counter--;
				this.addSlot(new Slot(this.inventory, this.outputStart + outputIndex, (outputX + i * 18), (8 + j * 18)) {
					@Override
					public boolean mayPlace(ItemStack stack) {
						return false;
					}
				});
			}
		}
		// RM's wider texture shifts its lower inventory right; move only these slots left, never the machine slots above.
		int playerX = this.inputSlots == 13 ? 24 : 8;
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9,
						(playerX + col * 18),
						(84 + row * 18)));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(inventory, col,
					(playerX + col * 18),
					(142)));
		}
		if (this.serverPlayer != null) {
			this.data = new ContainerData() {
				@Override
				public int get(int index) {
					DarkMatterFurnaceBlockEntity furnace = furnace();
					if (furnace == null) {
						return 0;
					}
					return switch (index) {
						case 0 -> furnace.getProgress();
						case 1 -> furnace.getBurnTime();
						default -> furnace.getBurnTotal();
					};
				}

				@Override
				public void set(int index, int value) {
				}

				@Override
				public int getCount() {
					return 3;
				}
			};
		} else {
			this.data = new SimpleContainerData(3);
		}
		this.addDataSlots(this.data);
	}

	public int getInputSlots() {
		return this.inputSlots;
	}

	public BlockPos getPos() {
		return this.pos;
	}

	private DarkMatterFurnaceBlockEntity furnace() {
		if (this.serverPlayer == null) {
			return null;
		}
		BlockEntity blockEntity = this.serverPlayer.level().getBlockEntity(this.pos);
		return blockEntity instanceof DarkMatterFurnaceBlockEntity furnace ? furnace : null;
	}

	public int getProgress() {
		return this.data.get(0);
	}

	public int getBurnTime() {
		return this.data.get(1);
	}

	public int getBurnTotal() {
		return this.data.get(2);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		int machineSlots = this.inputSlots * 2 + 1;
		if (index < machineSlots) {
			if (!this.moveItemStackTo(stack, machineSlots, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (DarkMatterFurnaceBlockEntity.burnTimeFor(stack.getItem()) > 0) {
			if (!this.moveItemStackTo(stack, this.fuelSlot, this.fuelSlot + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, 0, this.fuelSlot, false)) {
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
