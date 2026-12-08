package moze_intel.projecte.gameObjs;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import moze_intel.projecte.PE211;
import moze_intel.projecte.EmcStore;

/** Nine accessory slots + player inventory. Opened with /projecte accessories. */
public class AccessoryMenu extends AbstractContainerMenu {

	public static int si(int value) { return (value); }

	private static final int ACCESSORY_SLOTS = AccessoryData.SLOTS;
	private static final int INV_START = ACCESSORY_SLOTS;
	private static final int HOTBAR_START = INV_START + 27;

	private final Container accessories;

	public AccessoryMenu(int syncId, Inventory inventory) {
		this(syncId, inventory, new AccessoryContainer(inventory.player));
	}

	public AccessoryMenu(int syncId, Inventory inventory, Container accessories) {
		super(PE211.ACCESSORY_MENU, syncId);
		this.accessories = accessories;
		for (int i = 0; i < ACCESSORY_SLOTS; i++) {
			int x = si(62 + (i % 3) * 18);
			int y = si(18 + (i / 3) * 18);
			this.addSlot(new Slot(accessories, i, x, y) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return AccessoryData.isAccessory(stack);
				}
			});
		}
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9, si(8 + col * 18), si(84 + row * 18)));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(inventory, col, si(8 + col * 18), si(142)));
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack stack = slot.getItem();
			result = stack.copy();
			if (index < ACCESSORY_SLOTS) {
				if (!this.moveItemStackTo(stack, INV_START, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (AccessoryData.isAccessory(stack)) {
				if (!this.moveItemStackTo(stack, 0, ACCESSORY_SLOTS, false)) {
					return ItemStack.EMPTY;
				}
			} else {
				return ItemStack.EMPTY;
			}
			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return result;
	}


	@Override
	public boolean stillValid(Player player) {
		return true;
	}



	@Override
	public void removed(Player player) {
		super.removed(player);
		if (this.accessories instanceof AccessoryContainer container) {
			AccessoryData.save(player, container.getItems());
		}
	}
}
