package moze_intel.projecte.gameObjs;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Original {@code MercurialEyeContainer}: the eye's {@code EYE_INVENTORY} has two slots — a read-only Klein star display
 * and the ghost target slot. Both are stored as the item's item-container component.
 */
public class MercurialEyeMenu extends AbstractContainerMenu {

	private final SimpleContainer eyeInventory = new SimpleContainer(2);
	private final ItemStack eye;
	private final Inventory inventory;
	private final InteractionHand hand;
	/** Selected hotbar slot of a main-hand eye; the offhand has no menu slot to lock. */
	private final int boundEyeSlot;

	public MercurialEyeMenu(int syncId, Inventory inventory) {
		this(syncId, inventory, InteractionHand.MAIN_HAND);
	}

	public MercurialEyeMenu(int syncId, Inventory inventory, InteractionHand hand) {
		super(moze_intel.projecte.PE211.MERCURIAL_EYE_MENU, syncId);
		this.inventory = inventory;
		this.hand = hand;
		this.eye = inventory.player.getItemInHand(hand);
		this.boundEyeSlot = hand == InteractionHand.MAIN_HAND
				&& this.eye.getItem() instanceof MercurialEyeItem ? inventory.getSelectedSlot() : -1;
		if (this.eye.getItem() instanceof MercurialEyeItem) {
			List<ItemStack> stored = MercurialEyeItem.eyeSlots(this.eye);
			this.eyeInventory.setItem(MercurialEyeItem.KLEIN_SLOT, stored.get(MercurialEyeItem.KLEIN_SLOT));
			this.eyeInventory.setItem(MercurialEyeItem.TARGET_SLOT, stored.get(MercurialEyeItem.TARGET_SLOT));
		}
		// Klein Star: the eye's EMC buffer, stored back into the item component.
		this.addSlot(new Slot(this.eyeInventory, MercurialEyeItem.KLEIN_SLOT, 50, 26) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.getItem() instanceof KleinStarItem;
			}

			@Override
			public void set(ItemStack stack) {
				super.set(stack);
				persistTarget();
			}
		});
		//Target (ghost slot): show one copy, never consume the held stack, never allow taking it back.
		this.addSlot(new Slot(this.eyeInventory, MercurialEyeItem.TARGET_SLOT, 104, 26) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				if (!stack.isEmpty() && !(stack.getItem() instanceof MercurialEyeItem)) {
					set(stack.copyWithCount(1));
				}
				return false;
			}

			@Override
			public boolean mayPickup(Player player) {
				return false;
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}

			@Override
			public int getMaxStackSize(ItemStack stack) {
				return 1;
			}
		});
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9, 6 + col * 18, 56 + row * 18));
			}
		}
		for (int col = 0; col < 9; col++) {
			int hotbarSlot = col;
			this.addSlot(new Slot(inventory, col, 6 + col * 18, 114) {
				@Override
				public boolean mayPickup(Player player) {
					return hotbarSlot != boundEyeSlot;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return hotbarSlot != boundEyeSlot;
				}
			});
		}
	}

	private int boundEyeMenuSlot() {
		return this.boundEyeSlot < 0 ? -1 : 2 + 27 + this.boundEyeSlot;
	}

	@Override
	public void clicked(int slotId, int button, ClickType type, Player player) {
		if (slotId == boundEyeMenuSlot()) {
			return;
		}
		super.clicked(slotId, button, type, player);
	}

	@Override
	public void slotsChanged(Container container) {
		super.slotsChanged(container);
		persistTarget();
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		persistTarget();
	}

	private void persistTarget() {
		if (this.eye.getItem() instanceof MercurialEyeItem
				&& this.eye == this.inventory.player.getItemInHand(this.hand)) {
			MercurialEyeItem.setEyeSlot(this.eye, MercurialEyeItem.KLEIN_SLOT,
					this.eyeInventory.getItem(MercurialEyeItem.KLEIN_SLOT));
			MercurialEyeItem.setEyeSlot(this.eye, MercurialEyeItem.TARGET_SLOT,
					this.eyeInventory.getItem(MercurialEyeItem.TARGET_SLOT));
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		if (index == boundEyeMenuSlot()) {
			return ItemStack.EMPTY;
		}
		Slot slot = this.slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (index == 0) {
			if (!this.moveItemStackTo(stack, 2, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, 0, 1, false)) {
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
		return player.getItemInHand(this.hand).getItem() instanceof MercurialEyeItem;
	}
}
