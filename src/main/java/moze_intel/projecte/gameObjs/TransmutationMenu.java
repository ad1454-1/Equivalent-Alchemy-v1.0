package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import moze_intel.projecte.EmcStore;
import moze_intel.projecte.EmcValues;
import moze_intel.projecte.SearchNames;
import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import moze_intel.projecte.network.EmcBalancePayload;

/**
 * Faithful transmutation table layout: 16 target slots (12 matter + 4 fuel) in the original ring, 8 input slots, a lock slot, consume/unlearn slots and the
 * player inventory. Clicking a target buys it; inputs learn by consuming items.
 */
public class TransmutationMenu extends AbstractContainerMenu {

	public static final int TARGET_SLOTS = 16;
	public static final int MATTER_TARGETS = 12;
	public static final int FUEL_TARGETS = 4;
	public static final int LEARN_SLOT = TARGET_SLOTS;
	public static final int LEARN_SLOTS = 8;
	public static final int LOCK_SLOT = LEARN_SLOT + LEARN_SLOTS;
	public static final int CONSUME_SLOT = LOCK_SLOT + 1;
	public static final int UNLEARN_SLOT = CONSUME_SLOT + 1;
	public static final int INVENTORY_START = UNLEARN_SLOT + 1;

	private static final int[] TARGET_X = {158, 176, 193, 199, 193, 176, 158, 140, 123, 116, 123, 140, 158, 177, 158, 139};
	private static final int[] TARGET_Y = {9, 13, 30, 50, 70, 87, 91, 87, 70, 50, 30, 13, 31, 50, 69, 50};
	private static final int[] INPUT_X = {43, 34, 52, 16, 70, 34, 52, 43};
	private static final int[] INPUT_Y = {23, 41, 41, 50, 50, 59, 59, 77};

	private final SimpleContainer targets = new SimpleContainer(TARGET_SLOTS);
	private final SimpleContainer learn = new SimpleContainer(LEARN_SLOTS);
	private final SimpleContainer lock = new SimpleContainer(1);
	private final SimpleContainer consume = new SimpleContainer(1);
	private final SimpleContainer unlearn = new SimpleContainer(1);
	private final ContainerData data;
	private final BlockPos pos;
	private final ServerPlayer serverPlayer;
	private String search = "";
	private List<Integer> targetOrder;
	private List<Integer> matterOrder;
	private List<Integer> fuelOrder;
	private int page;
	private int pageCount = 1;
	private long lastEmc = Long.MIN_VALUE;
	private final int boundTabletSlot;
	/** Set by slot writes; the target ring is rebuilt once in {@link #broadcastChanges()} instead of inside a slot click. */
	private boolean targetsDirty;

	public TransmutationMenu(int windowId, Inventory inventory, BlockPos pos) {
		this(windowId, inventory, pos, null, -1, false);
	}

	public TransmutationMenu(int windowId, Inventory inventory, Player player, BlockPos pos) {
		this(windowId, inventory, pos, null, -1, false);
	}

	public TransmutationMenu(int windowId, Inventory inventory, BlockPos pos, InteractionHand hand, int selected) {
		this(windowId, inventory, pos, hand, selected, true);
	}

	private TransmutationMenu(int windowId, Inventory inventory, BlockPos pos, InteractionHand hand, int selected,
			boolean internal) {
		super(PE211.TRANSMUTATION_MENU, windowId);
		this.pos = pos;
		this.serverPlayer = inventory.player instanceof ServerPlayer serverPlayer ? serverPlayer : null;
		if (hand == InteractionHand.MAIN_HAND) {
			this.boundTabletSlot = selected;
		} else if (hand == InteractionHand.OFF_HAND) {
			// Offhand is not a menu slot, but stillValid/persist must not bind it to the selected hotbar slot.
			this.boundTabletSlot = 40;
		} else {
			this.boundTabletSlot = inventory.player.getMainHandItem().is(PE211.TRANSMUTATION_TABLET)
					? inventory.getSelectedSlot() : -1;
		}
		for (int i = 0; i < TARGET_SLOTS; i++) {
			this.addSlot(new Slot(this.targets, i, TARGET_X[i], TARGET_Y[i]) {
				@Override
				public boolean mayPickup(Player player) {
					return false;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}
			});
		}
		for (int i = 0; i < LEARN_SLOTS; i++) {
			this.addSlot(new InputSlot(i, INPUT_X[i], INPUT_Y[i]));
		}
		this.addSlot(new LockSlot(158, 50));
		this.addSlot(new Slot(this.consume, 0, 107, 97));
		this.addSlot(new Slot(this.unlearn, 0, 89, 97));
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9, 35 + col * 18, 117 + row * 18));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(inventory, col, 35 + col * 18, 175));
		}
		if (serverPlayer != null) {
			this.data = new ContainerData() {
				@Override
				public int get(int index) {
					long emc = EmcStore.get(TransmutationMenu.this.serverPlayer.getUUID());
					if (index == 2) {
						return TransmutationMenu.this.page;
					}
					if (index == 3) {
						return TransmutationMenu.this.pageCount;
					}
					return index == 0 ? (int) (emc & 0xFFFFFFFFL) : (int) ((emc >>> 32) & 0xFFFFFFFFL);
				}

				@Override
				public void set(int index, int value) {
				}

				@Override
				public int getCount() {
					return 4;
				}
			};
		} else {
			this.data = new net.minecraft.world.inventory.SimpleContainerData(4);
		}
		this.addDataSlots(this.data);
		refreshTargets();
		if (this.serverPlayer != null) {
			ServerPlayNetworking.send(this.serverPlayer, new EmcBalancePayload(getEmc()));
		}
	}

	public long getEmc() {
		if (this.serverPlayer == null) {
			return moze_intel.projecte.client.ClientEmc.get();
		}
		return EmcStore.get(this.serverPlayer.getUUID());
	}

	/** Sum of Klein-star EMC stored in the input slots. */
	private long inputEmc() {
		long total = 0L;
		for (int i = 0; i < LEARN_SLOTS; i++) {
			ItemStack stack = this.learn.getItem(i);
			if (stack.getItem() instanceof KleinStarItem) {
				total += KleinStarItem.stored(stack);
			}
		}
		return total;
	}

	/** Total EMC available for purchases: the player pool plus any Klein stars sitting in the input slots. */
	private long availableEmc() {
		return EmcStore.get(this.serverPlayer.getUUID()) + inputEmc();
	}

	/** Spends EMC from the player pool first, then from the input-slot Klein stars (original {@code removeEmc} order). */
	private void spendEmc(long amount) {
		long remaining = amount;
		long pool = EmcStore.get(this.serverPlayer.getUUID());
		if (pool > 0) {
			long fromPool = Math.min(pool, remaining);
			EmcStore.add(this.serverPlayer.getUUID(), -fromPool);
			remaining -= fromPool;
		}
		for (int i = 0; i < LEARN_SLOTS && remaining > 0; i++) {
			ItemStack stack = this.learn.getItem(i);
			if (stack.getItem() instanceof KleinStarItem) {
				remaining -= KleinStarItem.removeStored(stack, remaining);
			}
		}
	}
	/** Original {@code TransmutationInventory.addEmc}: fill the Klein stars in the input slots first, then the player pool. */
	private void addEmc(long value) {
		long remaining = Math.max(0L, value);
		for (int i = 0; i < LEARN_SLOTS && remaining > 0L; i++) {
			ItemStack stack = this.learn.getItem(i);
			if (stack.getItem() instanceof KleinStarItem) {
				remaining -= KleinStarItem.addStored(stack, remaining);
			}
		}
		if (remaining > 0L) {
			EmcStore.add(this.serverPlayer.getUUID(), remaining);
		}
	}

	public void setSearch(String query) {
		this.search = query == null ? "" : query.trim();
		this.targetOrder = null;
		this.page = 0;
		refreshTargets();
		broadcastChanges();
	}

	private List<Integer> targets() {
		if (this.targetOrder != null) {
			return this.targetOrder;
		}
		List<Integer> matter = new ArrayList<>();
		List<Integer> fuel = new ArrayList<>();
		if (this.serverPlayer == null) {
			this.targetOrder = new ArrayList<>();
			this.matterOrder = new ArrayList<>();
			this.fuelOrder = new ArrayList<>();
			return this.targetOrder;
		}
		long available = availableEmc();
		long lockCap = Long.MAX_VALUE;
		ItemStack lockStack = this.lock.getItem(0);
		if (!lockStack.isEmpty()) {
			long lockValue = EmcValues.value(lockStack.getItem());
			if (lockValue > 0) {
				lockCap = lockValue;
			}
		}
		SearchQuery search = SearchQuery.parse(this.search);
		for (int index = 0; index < EmcValues.catalogSize(); index++) {
			EmcValues.Entry entry = EmcValues.entry(index);
			if (entry == null || !EmcStore.knows(this.serverPlayer.getUUID(), entry.item())) {
				continue;
			}
			long value = entry.emc();
			if (value <= 0 || value > available || value > lockCap) {
				continue;
			}
			String id = BuiltInRegistries.ITEM.getKey(entry.item()).toString();
			String name = entry.item().getDescriptionId().toLowerCase(java.util.Locale.ROOT);
			String localized = SearchNames.localized(entry.item()).toLowerCase(java.util.Locale.ROOT);
			if (!search.matches(id, name, localized, entry.item(), value)) {
				continue;
			}
			if (isFuel(entry.item())) {
				fuel.add(index);
			} else {
				matter.add(index);
			}
		}
		// Original sorts by EMC descending (most expensive items at the top of the ring).
		Comparator<Integer> byValue = Comparator.comparingLong((Integer index) -> EmcValues.entry(index).emc()).reversed();
		matter.sort(byValue);
		fuel.sort(byValue);
		this.matterOrder = matter;
		this.fuelOrder = fuel;
		List<Integer> result = new ArrayList<>(matter.size() + fuel.size());
		result.addAll(matter);
		result.addAll(fuel);
		this.targetOrder = result;
		return result;
	}

	/** Maps a slot (0..15) to its catalog index: matter in 0..11, fuel in 12..15, each paginated independently. */
	private Integer slotEntry(int slot) {
		if (this.matterOrder == null || this.fuelOrder == null) {
			return null;
		}
		if (slot < MATTER_TARGETS) {
			int index = this.page * MATTER_TARGETS + slot;
			return index < this.matterOrder.size() ? this.matterOrder.get(index) : null;
		}
		int index = this.page * FUEL_TARGETS + (slot - MATTER_TARGETS);
		return index < this.fuelOrder.size() ? this.fuelOrder.get(index) : null;
	}

	private static boolean isFuel(Item item) {
		return item == Items.COAL || item == Items.CHARCOAL || item == Items.COAL_BLOCK
				|| item == PE211.ALCHEMICAL_COAL || item == PE211.MOBIUS_FUEL || item == PE211.AETERNALIS_FUEL
				|| item == PE211.ALCHEMICAL_COAL_BLOCK.asItem() || item == PE211.MOBIUS_FUEL_BLOCK.asItem()
				|| item == PE211.AETERNALIS_FUEL_BLOCK.asItem();
	}

	private void refreshTargets() {
		this.targetOrder = null;
		targets();
		int matterPages = Math.max(1, (this.matterOrder.size() + MATTER_TARGETS - 1) / MATTER_TARGETS);
		int fuelPages = Math.max(1, (this.fuelOrder.size() + FUEL_TARGETS - 1) / FUEL_TARGETS);
		this.pageCount = Math.max(matterPages, fuelPages);
		this.page = Math.max(0, Math.min(this.page, this.pageCount - 1));
		for (int i = 0; i < TARGET_SLOTS; i++) {
			Integer index = slotEntry(i);
			if (index == null) {
				this.targets.setItem(i, ItemStack.EMPTY);
				continue;
			}
			EmcValues.Entry entry = EmcValues.entry(index);
			if (entry == null) {
				this.targets.setItem(i, ItemStack.EMPTY);
				continue;
			}
			ItemStack stack = new ItemStack(entry.item());
			List<Component> lore = new ArrayList<>(2);
			lore.add(Component.literal("EMC: " + entry.emc()));
			stack.set(net.minecraft.core.component.DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(lore));
			this.targets.setItem(i, stack);
		}
	}

	public int getPage() {
		return Math.max(0, Math.min(this.data.get(2), getPageCount() - 1));
	}

	public int getPageCount() {
		return Math.max(1, this.data.get(3));
	}

	public boolean hasPreviousPage() {
		return getPage() > 0;
	}

	public boolean hasNextPage() {
		return getPage() + 1 < getPageCount();
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (id == 2 || id == 3) {
			if (player instanceof ServerPlayer serverPlayer && serverPlayer == this.serverPlayer) {
				this.page = id == 2 ? Math.max(0, this.page - 1) : Math.min(this.pageCount - 1, this.page + 1);
				refreshTargets();
				broadcastChanges();
			}
			return true;
		}
		return super.clickMenuButton(player, id);
	}

	@Override
	public void clicked(int slotId, int button, ClickType clickType, Player player) {
		if (isBoundTabletSlot(slotId)) {
			return;
		}
		if (slotId >= 0 && slotId < TARGET_SLOTS) {
			if (player instanceof ServerPlayer serverPlayer && serverPlayer == this.serverPlayer) {
				purchaseTarget(slotId, clickType == ClickType.QUICK_MOVE, serverPlayer);
			}
			return;
		}
		if (slotId == CONSUME_SLOT || slotId == UNLEARN_SLOT) {
			if (getSlot(slotId).hasItem()) {
				if (player instanceof ServerPlayer serverPlayer && serverPlayer == this.serverPlayer) {
					processSpecialSlot(slotId == CONSUME_SLOT, serverPlayer);
				}
				return;
			}
			super.clicked(slotId, button, clickType, player);
			if (player instanceof ServerPlayer serverPlayer && serverPlayer == this.serverPlayer) {
				processSpecialSlot(slotId == CONSUME_SLOT, serverPlayer);
			}
			return;
		}
		super.clicked(slotId, button, clickType, player);
		if (player instanceof ServerPlayer serverPlayer && serverPlayer == this.serverPlayer) {
			processLearnSlots(serverPlayer);
			processLockSlot(serverPlayer);
		}
	}

	private void purchaseTarget(int slot, boolean bulk, ServerPlayer player) {
		targets();
		Integer orderIndex = slotEntry(slot);
		if (orderIndex == null) {
			return;
		}
		EmcValues.Entry entry = EmcValues.entry(orderIndex);
		if (entry == null || !EmcStore.knows(player.getUUID(), entry.item())) {
			return;
		}
		long emc = availableEmc();
		int count = 1;
		if (bulk) {
			count = (int) Math.min(64L, emc / entry.emc());
			count = Math.min(count, new ItemStack(entry.item()).getMaxStackSize());
		}
		if (count <= 0 || emc < entry.emc() * count) {
			return;
		}
		spendEmc(entry.emc() * count);
		this.targetsDirty = true;
		// Do not touch lastEmc here: broadcastChanges() has to see the change so the 64-bit balance reaches the client.
		ItemStack stack = new ItemStack(entry.item(), count);
		if (!player.getInventory().add(stack)) {
			player.drop(stack, false);
		}
		player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,
				net.minecraft.sounds.SoundSource.PLAYERS, 0.35F, 1.2F);
		this.broadcastChanges();
	}

	public boolean purchaseItemForTest(Item item) {
		if (this.serverPlayer == null) {
			return false;
		}
		return purchaseByItem(item, false) > 0;
	}

	public int purchaseManyForTest(Item item) {
		if (this.serverPlayer == null) {
			return 0;
		}
		long before = EmcStore.get(this.serverPlayer.getUUID());
		int bought = purchaseByItem(item, true);
		long spent = before - EmcStore.get(this.serverPlayer.getUUID());
		long value = EmcValues.value(item);
		int fromSpent = value > 0 ? (int) (spent / value) : 0;
		return Math.max(bought, fromSpent);
	}

	/** Buys the given item directly (used by the selftest), returning how many were purchased. */
	private int purchaseByItem(Item item, boolean bulk) {
		long value = EmcValues.value(item);
		if (value <= 0 || !EmcStore.knows(this.serverPlayer.getUUID(), item)) {
			return 0;
		}
		long emc = availableEmc();
		int count = bulk ? (int) Math.min(64L, Math.min(emc / value, new ItemStack(item).getMaxStackSize())) : 1;
		if (count <= 0 || emc < value * count) {
			return 0;
		}
		spendEmc(value * count);
		ItemStack stack = new ItemStack(item, count);
		if (!this.serverPlayer.getInventory().add(stack)) {
			this.serverPlayer.drop(stack, false);
		}
		this.targetsDirty = true;
		this.broadcastChanges();
		return count;
	}

	public int filledTargets() {
		int filled = 0;
		for (int i = 0; i < TARGET_SLOTS; i++) {
			if (!this.targets.getItem(i).isEmpty()) {
				filled++;
			}
		}
		return filled;
	}

	/** Whether the current search results include the given item (used by the selftest, pagination independent). */
	public boolean searchResultContains(Item item) {
		targets();
		for (List<Integer> order : java.util.Arrays.asList(this.matterOrder, this.fuelOrder)) {
			if (order == null) {
				continue;
			}
			for (int idx : order) {
				EmcValues.Entry entry = EmcValues.entry(idx);
				if (entry != null && entry.item() == item) {
					return true;
				}
			}
		}
		return false;
	}

	public void processLearnSlots(ServerPlayer player) {
		boolean changed = false;
		for (int i = 0; i < LEARN_SLOTS; i++) {
			ItemStack stack = this.learn.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}
			if (stack.is(PE211.TOME_OF_KNOWLEDGE)) {
				// Original KnowledgeImpl.addKnowledge: a tome in any input slot grants full knowledge and stays there.
				EmcStore.grantFullKnowledge(player.getUUID());
				changed = true;
				continue;
			}
			// Original SlotInput.set only learns the item and keeps it; the input slots are EMC-container slots, not a burn slot.
			if (EmcStore.learn(player.getUUID(), stack.getItem())) {
				changed = true;
			}
		}
		if (changed) {
			this.targetsDirty = true;
			this.broadcastChanges();
		}
	}

	public void processLockSlot(ServerPlayer player) {
		ItemStack stack = this.lock.getItem(0);
		if (!stack.isEmpty()) {
			EmcStore.learn(player.getUUID(), stack.getItem());
			this.targetsDirty = true;
		}
	}

	public int boundTabletSlot() {
		return this.boundTabletSlot;
	}

	private boolean isBoundTabletSlot(int slotId) {
		if (this.boundTabletSlot < 0 || this.boundTabletSlot == 40) {
			return false;
		}
		int inv = this.boundTabletSlot;
		int menuIndex = INVENTORY_START + (inv < 9 ? 27 + inv : inv - 9);
		return slotId == menuIndex;
	}

	private void processSpecialSlot(boolean consuming, ServerPlayer player) {
		SimpleContainer container = consuming ? this.consume : this.unlearn;
		ItemStack stack = container.getItem(0);
		if (stack.isEmpty()) {
			return;
		}
		if (stack.is(PE211.TOME_OF_KNOWLEDGE)) {
			if (consuming) {
				TomeOfKnowledgeItem.read(player);
			} else {
				EmcStore.revokeFullKnowledge(player.getUUID());
			}
			container.setItem(0, ItemStack.EMPTY);
			this.targetsDirty = true;
			this.broadcastChanges();
			return;
		}
		long value = ItemEmc.stackEmc(stack);
		if (value > 0) {
			if (consuming) {
				addEmc(value * stack.getCount());
				EmcStore.learn(player.getUUID(), stack.getItem());
			} else {
				EmcStore.unlearn(player.getUUID(), stack.getItem());
			}
			container.setItem(0, ItemStack.EMPTY);
			this.targetsDirty = true;
			this.broadcastChanges();
		}
	}

	@Override
	public void broadcastChanges() {
		if (this.serverPlayer != null) {
			long current = EmcStore.get(this.serverPlayer.getUUID());
			boolean emcChanged = current != this.lastEmc;
			if (emcChanged) {
				this.lastEmc = current;
				this.targetsDirty = true;
			}
			//Single rebuild point: slot writes only mark the ring dirty, so a click never mutates other
			//slots while vanilla is still processing that click.
			if (this.targetsDirty) {
				this.targetsDirty = false;
				refreshTargets();
			}
			if (emcChanged) {
				ServerPlayNetworking.send(this.serverPlayer, new EmcBalancePayload(current));
			}
		}
		super.broadcastChanges();
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		if (index < 0 || index >= this.slots.size()) {
			return ItemStack.EMPTY;
		}
		if (isBoundTabletSlot(index)) {
			return ItemStack.EMPTY;
		}
		Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (index >= 0 && index < TARGET_SLOTS) {
			//Shift clicking a target buys as many as fit (original quickMoveStack segment b)
			if (this.serverPlayer != null && this.serverPlayer == player) {
				purchaseTarget(index, true, this.serverPlayer);
			}
			return ItemStack.EMPTY;
		}
		if (index < INVENTORY_START) {
			if (!this.moveItemStackTo(stack, INVENTORY_START, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (ItemEmc.supports(stack) || stack.getItem() instanceof KleinStarItem) {
			//EMC holding items are stacked into the input slots
			if (!this.moveItemStackTo(stack, LEARN_SLOT, LEARN_SLOT + LEARN_SLOTS, false)) {
				return ItemStack.EMPTY;
			}
		} else if (this.serverPlayer != null) {
			//Everything else is sold: learned and converted to EMC, the stack disappears (original segment c)
			if (stack.is(PE211.TOME_OF_KNOWLEDGE)) {
				EmcStore.grantFullKnowledge(this.serverPlayer.getUUID());
			} else {
				long sell = EmcValues.value(stack.getItem());
				if (sell <= 0) {
					return ItemStack.EMPTY;
				}
				EmcStore.learn(this.serverPlayer.getUUID(), stack.getItem());
				addEmc(sell * stack.getCount());
			}
			slot.set(ItemStack.EMPTY);
			this.targetsDirty = true;
			this.broadcastChanges();
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return copy;
	}

	/** Original {@code SlotInput}: learns the item and pours the player's EMC into a Klein star placed in the slot. */
	private final class InputSlot extends Slot {

		private InputSlot(int index, int x, int y) {
			super(TransmutationMenu.this.learn, index, x, y);
		}

		@Override
		public void set(ItemStack stack) {
			super.set(stack);
			if (TransmutationMenu.this.serverPlayer == null || stack.isEmpty()) {
				return;
			}
			if (stack.is(PE211.TOME_OF_KNOWLEDGE)) {
				EmcStore.grantFullKnowledge(TransmutationMenu.this.serverPlayer.getUUID());
				TransmutationMenu.this.targetsDirty = true;
				return;
			}
			boolean learned = EmcStore.learn(TransmutationMenu.this.serverPlayer.getUUID(), stack.getItem());
			long inserted = 0L;
			if (stack.getItem() instanceof KleinStarItem) {
				//Get the EMC that the player has that is not in any star, and push it into this star
				long available = EmcStore.get(TransmutationMenu.this.serverPlayer.getUUID());
				inserted = KleinStarItem.addStored(stack, available);
				if (inserted > 0) {
					EmcStore.add(TransmutationMenu.this.serverPlayer.getUUID(), -inserted);
				}
			}
			//Defer the ring rebuild to broadcastChanges: mutating the target slots inside a slot click caused
			//re-entrant slot updates (and a full catalog scan per moved stack).
			if (learned || inserted > 0) {
				TransmutationMenu.this.targetsDirty = true;
			}
		}
	}

	/** Original {@code SlotLock}: learns the item and drains a Klein star placed in the lock slot into the player's EMC. */
	private final class LockSlot extends Slot {

		private LockSlot(int x, int y) {
			super(TransmutationMenu.this.lock, 0, x, y);
		}

		@Override
		public void set(ItemStack stack) {
			super.set(stack);
			if (TransmutationMenu.this.serverPlayer == null) {
				return;
			}
			if (stack.isEmpty()) {
				TransmutationMenu.this.targetsDirty = true;
				return;
			}
			EmcStore.learn(TransmutationMenu.this.serverPlayer.getUUID(), stack.getItem());
			if (stack.getItem() instanceof KleinStarItem) {
				long extracted = KleinStarItem.removeStored(stack, Long.MAX_VALUE);
				if (extracted > 0) {
					EmcStore.add(TransmutationMenu.this.serverPlayer.getUUID(), extracted);
				}
			}
			TransmutationMenu.this.targetsDirty = true;
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return this.pos.equals(BlockPos.ZERO)
				|| player.distanceToSqr(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) < 64.0D;
	}
}
