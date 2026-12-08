package moze_intel.projecte.gameObjs;

import moze_intel.projecte.BagStore;
import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 104-slot alchemical bag menu (same layout as the alchemical chest). Contents live in {@link BagStore} keyed by player.
 */
public class AlchemicalBagMenu extends AbstractContainerMenu {

	public static final int BAG_SIZE = 104;
	public static final int COLUMNS = 13;
	public static final int ROWS = 8;

	private final ServerPlayer serverPlayer;
	private final String color;
	private final InteractionHand hand;
	private final int boundBagSlot;
	private final SimpleContainer bag = new SimpleContainer(BAG_SIZE);

	public AlchemicalBagMenu(int windowId, Inventory inventory, BlockPos data) {
		this(windowId, inventory, (ServerPlayer) null, DyeColor.byId(Math.max(0, data.getX())).getName(),
				InteractionHand.MAIN_HAND);
	}

	public AlchemicalBagMenu(int windowId, Inventory inventory, Player player, DyeColor dyeColor) {
		this(windowId, inventory, player, dyeColor, InteractionHand.MAIN_HAND);
	}

	public AlchemicalBagMenu(int windowId, Inventory inventory, Player player, DyeColor dyeColor, InteractionHand hand) {
		this(windowId, inventory, player instanceof ServerPlayer serverPlayer ? serverPlayer : null, dyeColor.getName(), hand);
	}

	private AlchemicalBagMenu(int windowId, Inventory inventory, ServerPlayer serverPlayer, String color,
			InteractionHand hand) {
		super(PE211.ALCHEMICAL_BAG_MENU, windowId);
		this.serverPlayer = serverPlayer;
		this.color = color;
		this.hand = hand;
		this.boundBagSlot = hand == InteractionHand.MAIN_HAND && inventory.player.getItemInHand(hand)
				.getItem() instanceof AlchemicalBagItem ? inventory.getSelectedSlot()
				: hand == InteractionHand.OFF_HAND ? 40 : -1;
		if (serverPlayer != null) {
			Level level = serverPlayer.level();
			var items = BagStore.load(level, serverPlayer.getUUID(), color);
			for (int i = 0; i < BAG_SIZE; i++) {
				this.bag.setItem(i, items.get(i));
			}
		}
		for (int row = 0; row < ROWS; row++) {
			for (int column = 0; column < COLUMNS; column++) {
				this.addSlot(new Slot(this.bag, column + row * COLUMNS, (12 + column * 18), (5 + row * 18)));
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
			int hotbar = column;
			this.addSlot(new Slot(inventory, column,
					(48 + column * 18),
					(210)) {
				@Override
				public boolean mayPickup(Player player) {
					return hotbar != boundBagSlot;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return hotbar != boundBagSlot;
				}
			});
		}
	}

	public int boundBagSlot() {
		return this.boundBagSlot;
	}

	private int boundBagMenuSlot() {
		return this.boundBagSlot < 0 || this.boundBagSlot == 40 ? -1 : BAG_SIZE + 27 + this.boundBagSlot;
	}

	@Override
	public void clicked(int slotId, int button, ClickType type, Player player) {
		if (slotId == boundBagMenuSlot()) {
			return;
		}
		super.clicked(slotId, button, type, player);
	}

	@Override
	public void broadcastChanges() {
		super.broadcastChanges();
		save();
		if (this.serverPlayer != null && this.serverPlayer.level().getGameTime() % 20L == 0L) {
			tickBagEffects();
		}
	}

	private void tickBagEffects() {
		boolean repair = false;
		for (int i = 0; i < BAG_SIZE; i++) {
			ItemStack stack = this.bag.getItem(i);
			if (stack.getItem() instanceof RepairTalismanItem) {
				repair = true;
			}
		}
		if (repair) {
			for (int i = 0; i < BAG_SIZE; i++) {
				ItemStack stack = this.bag.getItem(i);
				if (stack.isDamageableItem() && stack.getDamageValue() > 0) {
					stack.setDamageValue(stack.getDamageValue() - 1);
				}
			}
		}
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		save();
	}

	private void save() {
		if (this.serverPlayer != null) {
			BagStore.save(this.serverPlayer.level(), this.serverPlayer.getUUID(), this.color, this.bag);
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		if (index == boundBagMenuSlot()) {
			return ItemStack.EMPTY;
		}
		Slot slot = this.slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (index < BAG_SIZE) {
			if (!moveItemStackTo(stack, BAG_SIZE, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (!moveItemStackTo(stack, 0, BAG_SIZE, false)) {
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
		if (this.serverPlayer == null) {
			return true;
		}
		ItemStack held = player.getItemInHand(this.hand);
		return held.getItem() instanceof AlchemicalBagItem bag
				&& bag.color().getName().equals(this.color);
	}
}
