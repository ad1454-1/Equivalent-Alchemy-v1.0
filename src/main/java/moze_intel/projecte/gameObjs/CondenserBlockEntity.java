package moze_intel.projecte.gameObjs;

import moze_intel.projecte.EmcValues;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Real condenser: slot 0 is the input (items are converted to EMC), slot 1 is the target (set by sneak + right click), slot 2 is the output. Every tick one input
 * item is consumed and, once enough EMC is accumulated, target items are produced into the output slot.
 */
public class CondenserBlockEntity extends AutomatedBlockEntity implements EmcStorage, net.minecraft.world.level.block.entity.LidBlockEntity {

	public static final int TARGET_SLOT = 0;
	public static final int INPUT_START = 1;
	public static final int INPUT_COUNT = 91;
	public static final int SLOT_COUNT = 92;
	public static BlockEntityType<CondenserBlockEntity> TYPE;

	private long emc;
	private final SimpleContainer inventory = new SimpleContainer(SLOT_COUNT) {
		@Override
		public void setChanged() {
			super.setChanged();
			CondenserBlockEntity.this.setChanged();
		}
	};

	public CondenserBlockEntity(BlockPos pos, BlockState state) {
		super(TYPE, pos, state);
	}


	/** Original {@code pullFromInventories}: adjacent containers feed the input grid without needing a hopper. */
	public void pullFromNeighbours() {
		if (this.level == null || this.level.isClientSide()) {
			return;
		}
		for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
			net.minecraft.world.level.block.entity.BlockEntity neighbour =
					this.level.getBlockEntity(this.worldPosition.relative(direction));
			if (!(neighbour instanceof net.minecraft.world.Container container) || neighbour == this
					|| neighbour instanceof CondenserBlockEntity) {
				continue;
			}
			for (int slot = 0; slot < container.getContainerSize(); slot++) {
				ItemStack stack = container.getItem(slot);
				if (stack.isEmpty()) {
					continue;
				}
				int target = inputSlotFor(stack);
				if (target < 0) {
					continue;
				}
				ItemStack existing = this.inventory.getItem(target);
				int move = Math.min(stack.getCount(), stack.getMaxStackSize() - existing.getCount());
				if (move <= 0) {
					continue;
				}
				this.inventory.setItem(target, existing.isEmpty()
						? stack.copyWithCount(move)
						: existing.copyWithCount(existing.getCount() + move));
				stack.shrink(move);
				container.setChanged();
				this.setChanged();
			}
		}
	}

	/** Matching partial stack first, then an empty input slot; -1 when the input grid is full. */
	private int inputSlotFor(ItemStack stack) {
		int empty = -1;
		for (int i = 0; i < INPUT_COUNT; i++) {
			ItemStack existing = this.inventory.getItem(INPUT_START + i);
			if (existing.isEmpty()) {
				if (empty < 0) {
					empty = INPUT_START + i;
				}
			} else if (ItemStack.isSameItemSameComponents(existing, stack)
					&& existing.getCount() < existing.getMaxStackSize()) {
				return INPUT_START + i;
			}
		}
		return empty;
	}

	public SimpleContainer getInventory() {
		return this.inventory;
	}

	public long getEmc() {
		return this.emc;
	}

	@Override
	public long acceptEmc(long amount) {
		if (amount <= 0) {
			return 0L;
		}
		this.emc += amount;
		this.inventory.setChanged();
		return amount;
	}

	public void setTarget(ItemStack stack) {
		this.inventory.setItem(TARGET_SLOT, stack.copyWithCount(1));
	}

	public void tick() {
		if (this.level == null || this.level.isClientSide()) {
			return;
		}
		boolean changed = false;
		ItemStack target = this.inventory.getItem(TARGET_SLOT);
		// Original MK1 condenser eats at most one item per tick, and never consumes the target item itself.
		for (int i = 0; i < INPUT_COUNT; i++) {
			ItemStack input = this.inventory.getItem(INPUT_START + i);
			if (input.isEmpty()) {
				continue;
			}
			if (!target.isEmpty() && ItemStack.isSameItemSameComponents(input, target)) {
				continue;
			}
			long value = EmcValues.value(input.getItem());
			if (value > 0) {
				this.emc += value;
				input.shrink(1);
				changed = true;
				break;
			}
		}
		// Produce at most one target item per tick.
		if (!target.isEmpty()) {
			long value = EmcValues.value(target.getItem());
			if (value > 0 && this.emc >= value && addOutput(target)) {
				this.emc -= value;
				changed = true;
			}
		}
		if (changed) {
			this.inventory.setChanged();
		}
	}

	private boolean addOutput(ItemStack target) {
		for (int i = 0; i < INPUT_COUNT; i++) {
			ItemStack output = this.inventory.getItem(INPUT_START + i);
			if (output.isEmpty()) {
				this.inventory.setItem(INPUT_START + i, target.copyWithCount(1));
				return true;
			}
			if (output.is(target.getItem()) && output.getCount() < output.getMaxStackSize()) {
				output.grow(1);
				return true;
			}
		}
		return false;
	}


	@Override
	protected SimpleContainer automationInventory() {
		return this.inventory;
	}
	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("emc", this.emc);
		for (int i = 0; i < SLOT_COUNT; i++) {
			output.store("slot_" + i, ItemStack.OPTIONAL_CODEC, this.inventory.getItem(i));
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.emc = input.getLongOr("emc", 0L);
		for (int i = 0; i < SLOT_COUNT; i++) {
			this.inventory.setItem(i, input.read("slot_" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
		}
	}

	@Override
	public float getOpenNess(float partialTick) {
		return 0.0F;
	}
}
