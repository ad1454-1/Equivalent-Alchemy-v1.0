package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;
import moze_intel.projecte.EmcStore;
import moze_intel.projecte.EmcValues;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.util.Unit;

/**
 * Gem of eternal density: toggle to convert nearby dropped items into EMC.
 */
public class GemOfEternalDensityItem extends Item {

	public GemOfEternalDensityItem(Properties properties) {
		super(properties);
	}

	/**
	 * Original gesture: plain right click opens the filter GUI, sneaking toggles the gem (and clears the filter when it was active).
	 */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			ItemStack stack = player.getItemInHand(hand);
			if (!player.isSecondaryUseActive()) {
				openGui(serverPlayer);
				return InteractionResult.SUCCESS;
			}
			boolean active = stack.getOrDefault(PEDataComponents.ACTIVE, false);
			if (active) {
				deactivate(serverPlayer, stack);
			} else {
				stack.set(PEDataComponents.ACTIVE, true);
			}
			player.displayClientMessage(Component.literal(active ? "Eternal density: off" : "Eternal density: on"), true);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (entity instanceof ServerPlayer player && AccessoryAbilities.isInActiveSlot(player, stack)
				&& stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			condenseInventory(player, stack);
		}
	}

	public static void tickAccessory(ServerPlayer player) {
		for (ItemStack stack : AccessoryData.get(player)) {
			if (stack.getItem() instanceof GemOfEternalDensityItem gem && stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
				condenseInventory(player, stack);
				if (gem instanceof VoidRingItem) {
					BlackHoleBandItem.collect(player);
				}
			}
		}
	}

	public static int condenseInventory(ServerPlayer player, ItemStack gem) {
		// Original VoidRing extends GemEternalDensity: it condenses exactly like the gem (plus black-hole suction), never voids.
		net.minecraft.world.item.Item target = target(gem);
		long targetValue = EmcValues.value(target);
		if (targetValue <= 0) {
			return 0;
		}
		java.util.List<ItemStack> filter = filterStacks(gem);
		boolean whitelist = gem.getOrDefault(PEDataComponents.FILTER_MODE, false);
		long stored = gem.getOrDefault(PEDataComponents.STORED_EMC, 0L);
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.isEmpty() || stack.is(gem.getItem())) {
				continue;
			}
			boolean listed = filterMatches(filter, stack);
			// Original GemEternalDensity: unstackable items are only processed when explicitly whitelisted.
			if (!stack.isStackable() && !(whitelist && listed)) {
				continue;
			}
			if (!filter.isEmpty() && whitelist != listed) {
				continue;
			}
			long value = EmcValues.value(stack);
			if (value <= 0 || value >= targetValue) {
				continue;
			}
			int take = Math.max(1, stack.getCount() / 2);
			ItemStack consumedCopy = stack.copyWithCount(take);
			stack.shrink(take);
			addConsumed(gem, consumedCopy);
			stored += value * take;
			break;
		}
		gem.set(PEDataComponents.STORED_EMC, stored);
		return flushTarget(player, gem);
	}

	/** The filter is a list of item stacks, so components (NBT) are preserved exactly like the original whitelist. */
	public static java.util.List<ItemStack> filterStacks(ItemStack gem) {
		java.util.List<ItemStack> list = new java.util.ArrayList<>();
		net.minecraft.world.item.component.ItemContainerContents contents =
				gem.get(net.minecraft.core.component.DataComponents.CONTAINER);
		if (contents != null) {
			for (ItemStack stack : contents.nonEmptyItemsCopy()) {
				list.add(stack);
			}
		}
		return list;
	}

	public static void setFilterStacks(ItemStack gem, java.util.List<ItemStack> stacks) {
		java.util.List<ItemStack> copy = new java.util.ArrayList<>(9);
		for (int i = 0; i < 9; i++) {
			copy.add(i < stacks.size() ? stacks.get(i).copyWithCount(1) : ItemStack.EMPTY);
		}
		gem.set(net.minecraft.core.component.DataComponents.CONTAINER,
				net.minecraft.world.item.component.ItemContainerContents.fromItems(copy));
	}

	/** Original filter matching uses item + components equality. */
	public static boolean filterMatches(java.util.List<ItemStack> filter, ItemStack stack) {
		for (ItemStack entry : filter) {
			if (!entry.isEmpty() && ItemStack.isSameItemSameComponents(entry, stack)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Void ring behaviour: delete inventory stacks selected by the gem filter instead of condensing them.
	 * With an empty filter nothing is voided, and the ring itself is never voided.
	 */
	public static int voidFilteredInventory(ServerPlayer player, ItemStack gem) {
		java.util.List<ItemStack> filter = filterStacks(gem);
		if (filter.isEmpty()) {
			return 0;
		}
		boolean whitelist = gem.getOrDefault(PEDataComponents.FILTER_MODE, false);
		int voided = 0;
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (stack.isEmpty() || stack.is(gem.getItem())) {
				continue;
			}
			boolean listed = filterMatches(filter, stack);
			if (whitelist != listed) {
				continue;
			}
			voided += stack.getCount();
			player.getInventory().setItem(slot, ItemStack.EMPTY);
		}
		return voided;
	}

	public static int condenseContainer(net.minecraft.world.Container container, ItemStack gem) {
		net.minecraft.world.item.Item target = target(gem);
		long targetValue = EmcValues.value(target);
		if (targetValue <= 0) {
			return 0;
		}
		java.util.List<ItemStack> filter = filterStacks(gem);
		boolean whitelist = gem.getOrDefault(PEDataComponents.FILTER_MODE, false);
		long stored = gem.getOrDefault(PEDataComponents.STORED_EMC, 0L);
		for (int i = 0; i < container.getContainerSize(); i++) {
			ItemStack stack = container.getItem(i);
			if (stack.isEmpty() || stack.is(gem.getItem())) {
				continue;
			}
			boolean listed = filterMatches(filter, stack);
			if (!filter.isEmpty() && whitelist != listed) {
				continue;
			}
			long value = EmcValues.value(stack);
			if (value <= 0 || value >= targetValue) {
				continue;
			}
			int take = Math.max(1, stack.getCount() / 2);
			ItemStack consumedCopy = stack.copyWithCount(take);
			stack.shrink(take);
			addConsumed(gem, consumedCopy);
			stored += value * take;
			if (stored >= targetValue) {
				break;
			}
		}
		gem.set(PEDataComponents.STORED_EMC, stored);
		int produced = 0;
		while (stored >= targetValue && produced < 64) {
			ItemStack output = new ItemStack(target);
			boolean inserted = false;
			for (int i = 0; i < container.getContainerSize(); i++) {
				ItemStack existing = container.getItem(i);
				if (existing.isEmpty()) {
					container.setItem(i, output);
					inserted = true;
					break;
				}
				if (ItemStack.isSameItemSameComponents(existing, output) && existing.getCount() < existing.getMaxStackSize()) {
					int move = Math.min(output.getCount(), existing.getMaxStackSize() - existing.getCount());
					existing.grow(move);
					output.shrink(move);
					if (output.isEmpty()) {
						inserted = true;
						break;
					}
				}
			}
			if (!inserted) {
				break;
			}
			stored -= targetValue;
			produced++;
		}
		gem.set(PEDataComponents.STORED_EMC, stored);
		if (produced > 0) {
			clearConsumed(gem);
		}
		return produced;
	}

	public static int flushTarget(ServerPlayer player, ItemStack gem) {
		net.minecraft.world.item.Item target = target(gem);
		long targetValue = EmcValues.value(target);
		if (targetValue <= 0) {
			return 0;
		}
		long stored = gem.getOrDefault(PEDataComponents.STORED_EMC, 0L);
		int count = 0;
		while (stored >= targetValue && count < 64) {
			ItemStack output = new ItemStack(target);
			if (!player.getInventory().add(output)) {
				break;
			}
			stored -= targetValue;
			count++;
		}
		gem.set(PEDataComponents.STORED_EMC, stored);
		if (count > 0) {
			clearConsumed(gem);
		}
		return count;
	}

	private static net.minecraft.world.item.Item target(ItemStack gem) {
		return switch (gem.getOrDefault(PEDataComponents.MODE, 0)) {
			case 0 -> net.minecraft.world.item.Items.IRON_INGOT;
			case 1 -> net.minecraft.world.item.Items.GOLD_INGOT;
			case 2 -> net.minecraft.world.item.Items.DIAMOND;
			case 3 -> PE211.DARK_MATTER;
			default -> PE211.RED_MATTER;
		};
	}

	public static void openGui(ServerPlayer player) {
		player.openMenu(new Provider());
	}

	public static long absorbFiltered(ServerPlayer player, ItemStack gem) {
		if (gem.isEmpty()) {
			return 0L;
		}
		java.util.List<ItemStack> filter = filterStacks(gem);
		boolean whitelist = gem.getOrDefault(PEDataComponents.FILTER_MODE, false);
		long gained = 0L;
		for (ItemEntity itemEntity : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(5.0D))) {
			ItemStack stack = itemEntity.getItem();
			if (stack.isEmpty()) {
				continue;
			}
			boolean listed = filterMatches(filter, stack);
			if (!filter.isEmpty() && whitelist != listed) {
				continue;
			}
			long value = EmcValues.value(stack) * stack.getCount();
			if (value > 0) {
				gained += value;
				addConsumed(gem, stack.copy());
				itemEntity.discard();
			}
		}
		if (gained > 0) {
			//Original GemEternalDensity stores the absorbed EMC on the gem itself, not in the player's transmutation EMC
			gem.set(PEDataComponents.STORED_EMC, gem.getOrDefault(PEDataComponents.STORED_EMC, 0L) + gained);
		}
		return gained;
	}

	/** Original {@code GemData.consumed}: stacks the gem has absorbed since the last output/clear. */
	public static java.util.List<ItemStack> consumedStacks(ItemStack gem) {
		java.util.List<ItemStack> list = new java.util.ArrayList<>();
		net.minecraft.world.item.component.ItemContainerContents contents = gem.get(PEDataComponents.GEM_CONSUMED);
		if (contents != null) {
			for (ItemStack stack : contents.nonEmptyItemsCopy()) {
				list.add(stack);
			}
		}
		return list;
	}

	public static void addConsumed(ItemStack gem, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}
		java.util.List<ItemStack> list = new java.util.ArrayList<>(consumedStacks(gem));
		for (ItemStack existing : list) {
			if (ItemStack.isSameItemSameComponents(existing, stack)) {
				existing.grow(stack.getCount());
				gem.set(PEDataComponents.GEM_CONSUMED,
						net.minecraft.world.item.component.ItemContainerContents.fromItems(list));
				return;
			}
		}
		list.add(stack.copy());
		gem.set(PEDataComponents.GEM_CONSUMED,
				net.minecraft.world.item.component.ItemContainerContents.fromItems(list));
	}

	public static void clearConsumed(ItemStack gem) {
		gem.remove(PEDataComponents.GEM_CONSUMED);
	}

	/**
	 * Original {@code GemEternalDensity#use} while active: drop the {@code GEM_DATA.consumed} stacks at the player,
	 * clear the list and reset {@code STORED_EMC} to 0, then switch the gem off.
	 */
	public static void deactivate(ServerPlayer player, ItemStack gem) {
		java.util.List<ItemStack> consumed = consumedStacks(gem);
		if (!consumed.isEmpty()) {
			for (ItemStack stack : consumed) {
				net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(
						player.level(), player.getX(), player.getY() + 0.5D, player.getZ(), stack.copy());
				drop.setDefaultPickUpDelay();
				player.level().addFreshEntity(drop);
			}
			clearConsumed(gem);
			gem.set(PEDataComponents.STORED_EMC, 0L);
		}
		gem.set(PEDataComponents.ACTIVE, false);
	}

	private record Provider() implements MenuProvider, ExtendedScreenHandlerFactory<Unit> {
		@Override
		public Component getDisplayName() {
			return Component.translatable("item.projecte.gem_of_eternal_density");
		}

		@Override
		public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
			return new EternalDensityMenu(windowId, inventory);
		}

		@Override
		public Unit getScreenOpeningData(ServerPlayer player) {
			return Unit.INSTANCE;
		}
	}
}

