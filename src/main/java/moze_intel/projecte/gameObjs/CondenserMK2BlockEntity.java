package moze_intel.projecte.gameObjs;

import moze_intel.projecte.EmcValues;
import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Condenser MK2: 42 input slots, 1 target slot and 42 output slots. Inputs are converted to EMC and the target is produced when enough EMC is stored.
 */
public class CondenserMK2BlockEntity extends BlockEntity implements EmcStorage, net.minecraft.world.level.block.entity.LidBlockEntity {

	public static final int TARGET_SLOT = 0;
	public static final int INPUT_START = 1;
	public static final int INPUT_COUNT = 42;
	public static final int OUTPUT_START = 43;
	public static final int OUTPUT_COUNT = 42;
	public static final int SIZE = 85;
	public static BlockEntityType<CondenserMK2BlockEntity> TYPE;

	private final SimpleContainer inventory = new SimpleContainer(SIZE);
	private long emc;

	public CondenserMK2BlockEntity(BlockPos pos, BlockState state) {
		super(TYPE, pos, state);
	}

	public SimpleContainer getInventory() {
		return this.inventory;
	}

	/** Original {@code BlockDirection#onRemove}: drop every stored stack when the block is broken. */
	public void dropContents() {
		if (this.level != null) {
			AutomatedBlockEntity.dropContainer(this.level, this.worldPosition, this.inventory);
		}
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
		setChanged();
		return amount;
	}

	public void tick() {
		if (this.level == null || this.level.isClientSide()) {
			return;
		}
		ItemStack target = this.inventory.getItem(TARGET_SLOT);
		long required = target.isEmpty() ? 0L : EmcValues.value(target.getItem());
		if (required <= 0) {
			return;
		}
		// Original MK2 produces first (multiple per tick), then eats one slot per tick.
		while (this.emc >= required && hasOutputSpace(target)) {
			this.emc -= required;
			addOutput(target.copy());
		}
		for (int i = 0; i < INPUT_COUNT; i++) {
			ItemStack input = this.inventory.getItem(INPUT_START + i);
			if (input.isEmpty()) {
				continue;
			}
			long value = EmcValues.value(input.getItem()) * input.getCount();
			if (value > 0) {
				this.emc += value;
				this.inventory.setItem(INPUT_START + i, ItemStack.EMPTY);
				break;
			}
		}
		setChanged();
	}

	private boolean hasOutputSpace(ItemStack target) {
		for (int i = 0; i < OUTPUT_COUNT; i++) {
			ItemStack output = this.inventory.getItem(OUTPUT_START + i);
			if (output.isEmpty() || (output.is(target.getItem()) && output.getCount() < output.getMaxStackSize())) {
				return true;
			}
		}
		return false;
	}

	private void addOutput(ItemStack target) {
		for (int i = 0; i < OUTPUT_COUNT; i++) {
			ItemStack output = this.inventory.getItem(OUTPUT_START + i);
			if (output.isEmpty()) {
				this.inventory.setItem(OUTPUT_START + i, target);
				return;
			}
			if (output.is(target.getItem()) && output.getCount() < output.getMaxStackSize()) {
				output.grow(target.getCount());
				return;
			}
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("emc", this.emc);
		for (int i = 0; i < SIZE; i++) {
			output.store("slot_" + i, ItemStack.OPTIONAL_CODEC, this.inventory.getItem(i));
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.emc = input.getLongOr("emc", 0L);
		for (int i = 0; i < SIZE; i++) {
			this.inventory.setItem(i, input.read("slot_" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
		}
	}

	@Override
	public float getOpenNess(float partialTick) {
		return 0.0F;
	}
}
