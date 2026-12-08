package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.List;
import moze_intel.projecte.PE211;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Gem of Eternal Density filter GUI: 9 ghost filter slots, blacklist/whitelist toggle and target cycle.
 */
public class EternalDensityMenu extends AbstractContainerMenu {

	public static final int FILTER_SLOTS = 9;
	public static final int BUTTON_TOGGLE_LIST = 0;
	public static final int BUTTON_CYCLE_TARGET = 1;

	private final Inventory playerInventory;
	private final ItemStack gem;
	private final SimpleContainer filters = new SimpleContainer(FILTER_SLOTS);

	public EternalDensityMenu(int windowId, Inventory inventory) {
		super(PE211.ETERNAL_DENSITY_MENU, windowId);
		this.playerInventory = inventory;
		this.gem = findGem(inventory.player);
		loadFilters();
		this.filters.setChanged();
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				int index = j + i * 3;
				this.addSlot(new Slot(this.filters, index, (62 + j * 18), (26 + i * 18)) {
					@Override
					public boolean mayPickup(Player player) {
						return false;
					}

					@Override
					public int getMaxStackSize() {
						return 1;
					}
				});
			}
		}
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9,
						(8 + col * 18),
						(93 + row * 18)));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(inventory, col,
					(8 + col * 18),
					(151)));
		}
	}

	private ItemStack findGem(Player player) {
		if (player.getMainHandItem().getItem() instanceof GemOfEternalDensityItem) {
			return player.getMainHandItem();
		}
		if (player.getOffhandItem().getItem() instanceof GemOfEternalDensityItem) {
			return player.getOffhandItem();
		}
		return ItemStack.EMPTY;
	}

	private void loadFilters() {
		if (this.gem.isEmpty()) {
			return;
		}
		List<ItemStack> stored = GemOfEternalDensityItem.filterStacks(this.gem);
		for (int i = 0; i < Math.min(FILTER_SLOTS, stored.size()); i++) {
			this.filters.setItem(i, stored.get(i));
		}
	}

	private void saveFilters() {
		if (this.gem.isEmpty() || this.playerInventory.player.level().isClientSide()) {
			return;
		}
		List<ItemStack> stacks = new ArrayList<>();
		for (int i = 0; i < FILTER_SLOTS; i++) {
			ItemStack stack = this.filters.getItem(i);
			if (!stack.isEmpty()) {
				stacks.add(stack.copyWithCount(1));
			}
		}
		GemOfEternalDensityItem.setFilterStacks(this.gem, stacks);
	}

	public ItemStack getGem() {
		return this.gem;
	}

	public SimpleContainer getFilters() {
		return this.filters;
	}

	@Override
	public boolean clickMenuButton(Player player, int button) {
		if (this.gem.isEmpty()) {
			return false;
		}
		if (button == BUTTON_TOGGLE_LIST) {
			this.gem.set(PEDataComponents.FILTER_MODE, !this.gem.getOrDefault(PEDataComponents.FILTER_MODE, false));
			return true;
		}
		if (button == BUTTON_CYCLE_TARGET) {
			this.gem.set(PEDataComponents.MODE, (this.gem.getOrDefault(PEDataComponents.MODE, 0) + 1) % 5);
			return true;
		}
		return false;
	}

	@Override
	public void removed(Player player) {
		saveFilters();
		super.removed(player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem() || index < FILTER_SLOTS) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (!this.moveItemStackTo(stack, 0, FILTER_SLOTS, false)) {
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
		return !this.gem.isEmpty();
	}

	public boolean isWhitelist() {
		return this.gem.getOrDefault(PEDataComponents.FILTER_MODE, false);
	}
}
