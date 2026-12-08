package moze_intel.projecte.gameObjs;

import moze_intel.projecte.EmcValues;
import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Real relay: every tick it pulls the buffered EMC out of all collectors in the surrounding 3x3x3 area into its own buffer (max 100000).
 */
public class RelayBlockEntity extends AutomatedBlockEntity implements EmcStorage {

	public static final long MAX_EMC = 100_000L;
	public static BlockEntityType<RelayBlockEntity> TYPE;

	public enum Tier {
		MK1("relay_mk1", 100_000L, 64, 7, 6),
		MK2("relay_mk2", 1_000_000L, 192, 11, 12),
		MK3("relay_mk3", 10_000_000L, 640, 15, 20);

		public final String id;
		public final long maxEmc;
		public final int pullPerTick;
		public final int light;
		/** Storage slots exposed in the GUI: 6 / 12 / 20. */
		public final int storageSlots;

		Tier(String id, long maxEmc, int pullPerTick, int light, int storageSlots) {
			this.id = id;
			this.maxEmc = maxEmc;
			this.pullPerTick = pullPerTick;
			this.light = light;
			this.storageSlots = storageSlots;
		}
	}

	private final Tier tier;
	private final SimpleContainer fuel = new SimpleContainer(1);
	private final SimpleContainer charge = new SimpleContainer(1);
	private final SimpleContainer storage;
	private long emc;
	private double bonusBuffer;

	public RelayBlockEntity(BlockPos pos, BlockState state) {
		super(TYPE, pos, state);
		this.tier = state.getBlock() instanceof RelayBlock relay ? relay.tier() : Tier.MK1;
		this.storage = new SimpleContainer(this.tier.storageSlots);
	}

	/** Original sendRelayBonus: accumulates fractional bonus EMC and materialises whole units into the buffer. */
	public void addBonus(double amount) {
		this.bonusBuffer += amount;
		if (this.bonusBuffer >= 1.0D) {
			long whole = (long) this.bonusBuffer;
			this.bonusBuffer -= whole;
			this.emc = Math.min(getMaxEmc(), this.emc + whole);
			setChanged();
		}
	}

	public Tier getTier() {
		return this.tier;
	}

	public long getMaxEmc() {
		return this.tier.maxEmc;
	}

	public SimpleContainer getFuel() {
		return this.fuel;
	}

	public SimpleContainer getCharge() {
		return this.charge;
	}

	public SimpleContainer getStorage() {
		return this.storage;
	}

	public void tick() {
		Level level = this.level;
		if (level == null || level.isClientSide()) {
			return;
		}
		ItemStack chargeStack = this.charge.getItem(0);
		if (this.emc > 0 && chargeStack.getItem() instanceof KleinStarItem) {
			long moved = KleinStarItem.addStored(chargeStack, Math.min(this.emc, this.tier.pullPerTick));
			if (moved > 0) {
				this.emc -= moved;
				setChanged();
			}
		}
		if (this.emc < getMaxEmc() && !this.fuel.getItem(0).isEmpty()) {
			ItemStack stack = this.fuel.getItem(0);
			long value = EmcValues.value(stack.getItem());
			if (value > 0 && value <= getMaxEmc() - this.emc) {
				this.emc += value;
				stack.shrink(1);
				setChanged();
			}
		}
		// Storage slots are pure storage in the original (only the fuel slot burns items into EMC).
		// Original sendToAllAcceptors: push to every adjacent acceptor except other relays (relay-to-relay is forbidden).
		if (this.emc > 0) {
			long sent = EmcNetwork.sendToAllAcceptors(level, this.worldPosition, Math.min(this.emc, this.tier.pullPerTick), true);
			if (sent > 0) {
				this.emc -= sent;
				setChanged();
			}
		}
	}

	public long getEmc() {
		return this.emc;
	}

	public void setEmc(long value) {
		this.emc = Math.max(0L, Math.min(getMaxEmc(), value));
		setChanged();
	}

	public long acceptEmc(long amount) {
		long accepted = Math.min(amount, getMaxEmc() - this.emc);
		if (accepted > 0) {
			this.emc += accepted;
			setChanged();
		}
		return accepted;
	}

	public long drain() {
		long drained = this.emc;
		if (drained > 0) {
			this.emc = 0;
			setChanged();
		}
		return drained;
	}


	@Override
	public void dropContents() {
		super.dropContents();
		if (this.level != null) {
			AutomatedBlockEntity.dropContainer(this.level, this.worldPosition, this.fuel);
			AutomatedBlockEntity.dropContainer(this.level, this.worldPosition, this.charge);
		}
	}

	@Override
	protected SimpleContainer automationInventory() {
		return this.storage;
	}
	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("emc", this.emc);
		output.store("fuel", ItemStack.OPTIONAL_CODEC, this.fuel.getItem(0));
		output.store("charge", ItemStack.OPTIONAL_CODEC, this.charge.getItem(0));
		for (int i = 0; i < this.storage.getContainerSize(); i++) {
			output.store("storage_" + i, ItemStack.OPTIONAL_CODEC, this.storage.getItem(i));
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.emc = input.getLongOr("emc", 0L);
		this.fuel.setItem(0, input.read("fuel", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
		this.charge.setItem(0, input.read("charge", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
		for (int i = 0; i < this.storage.getContainerSize(); i++) {
			this.storage.setItem(i, input.read("storage_" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
		}
	}
}
