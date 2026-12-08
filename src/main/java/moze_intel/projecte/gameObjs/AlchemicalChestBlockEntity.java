package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Alchemical chest block entity with the original 104 slots (13 x 8). Items are stored with ItemStack.OPTIONAL_CODEC so components survive.
 */
public class AlchemicalChestBlockEntity extends AutomatedBlockEntity implements EmcStorage, net.minecraft.world.level.block.entity.LidBlockEntity {

	public static final int SIZE = 104;
	public static final long MAX_EMC = 1_000L;
	public static BlockEntityType<AlchemicalChestBlockEntity> TYPE;

	private long emc;

	private final SimpleContainer inventory = new SimpleContainer(SIZE) {
		@Override
		public void setChanged() {
			super.setChanged();
			AlchemicalChestBlockEntity.this.setChanged();
		}
	};

	public AlchemicalChestBlockEntity(BlockPos pos, BlockState state) {
		super(TYPE, pos, state);
	}

	public SimpleContainer getInventory() {
		return this.inventory;
	}

	@Override
	public long getEmc() {
		return this.emc;
	}

	@Override
	public long getMaxEmc() {
		return MAX_EMC;
	}

	@Override
	public long acceptEmc(long amount) {
		long accepted = Math.min(amount, Math.max(0L, MAX_EMC - this.emc));
		if (accepted > 0) {
			this.emc += accepted;
			setChanged();
		}
		return accepted;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		for (int i = 0; i < SIZE; i++) {
			output.store("slot" + i, ItemStack.OPTIONAL_CODEC, this.inventory.getItem(i));
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		for (int i = 0; i < SIZE; i++) {
			this.inventory.setItem(i, input.read("slot" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
		}
	}

	@Override
	protected SimpleContainer automationInventory() {
		return this.inventory;
	}

	public void tick() {
		if (this.level == null || this.level.isClientSide() || this.level.getGameTime() % 20L != 0L) {
			return;
		}
		boolean repair = false;
		boolean blackHole = false;
		ItemStack densityGem = ItemStack.EMPTY;
		for (int i = 0; i < SIZE; i++) {
			ItemStack stack = this.inventory.getItem(i);
			if (stack.getItem() instanceof RepairTalismanItem) {
				repair = true;
			} else if (stack.getItem() instanceof BlackHoleBandItem) {
				blackHole = true;
			} else if (stack.getItem() instanceof GemOfEternalDensityItem) {
				densityGem = stack;
			}
		}
		if (!densityGem.isEmpty()) {
			GemOfEternalDensityItem.condenseContainer(this.inventory, densityGem);
		}
		if (repair) {
			for (int i = 0; i < SIZE; i++) {
				ItemStack stack = this.inventory.getItem(i);
				if (stack.isDamageableItem() && stack.getDamageValue() > 0) {
					stack.setDamageValue(stack.getDamageValue() - 1);
				}
			}
			this.setChanged();
		}
		if (blackHole) {
			for (net.minecraft.world.entity.item.ItemEntity item : this.level.getEntitiesOfClass(
					net.minecraft.world.entity.item.ItemEntity.class,
					new net.minecraft.world.phys.AABB(this.worldPosition).inflate(5.0D))) {
				if (item.isRemoved() || item.getItem().isEmpty()) {
					continue;
				}
				ItemStack copy = item.getItem().copy();
				for (int i = 0; i < SIZE; i++) {
					ItemStack existing = this.inventory.getItem(i);
					if (existing.isEmpty()) {
						this.inventory.setItem(i, copy);
						item.discard();
						break;
					}
					if (ItemStack.isSameItemSameComponents(existing, copy) && existing.getCount() < existing.getMaxStackSize()) {
						int move = Math.min(copy.getCount(), existing.getMaxStackSize() - existing.getCount());
						existing.grow(move);
						copy.shrink(move);
						if (copy.isEmpty()) {
							item.discard();
							break;
						}
					}
				}
			}
			this.setChanged();
		}
	}

	@Override
	public float getOpenNess(float partialTick) {
		return 0.0F;
	}
}
