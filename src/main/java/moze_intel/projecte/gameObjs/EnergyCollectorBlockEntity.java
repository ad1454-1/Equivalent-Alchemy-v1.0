package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;

import moze_intel.projecte.EmcValues;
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
 * Tick based collector: generates EMC from light and stores it, charges a Klein Star or burns EMC items from the upgrading slot.
 */
public class EnergyCollectorBlockEntity extends AutomatedBlockEntity implements EmcStorage {

	public static final long MAX_EMC = 10_000L;
	public static BlockEntityType<EnergyCollectorBlockEntity> TYPE;

	public enum Tier {
		MK1("collector_mk1", 10_000L, 4, 7, 8),
		MK2("collector_mk2", 30_000L, 12, 11, 12),
		MK3("collector_mk3", 60_000L, 40, 15, 16);

		public final String id;
		public final long maxEmc;
		/** EMC generated per second at full light, matching the original EnumCollectorTier rates. */
		public final int genPerSecond;
		public final int light;
		public final int inputSlots;

		Tier(String id, long maxEmc, int genPerSecond, int light, int inputSlots) {
			this.id = id;
			this.maxEmc = maxEmc;
			this.genPerSecond = genPerSecond;
			this.light = light;
			this.inputSlots = inputSlots;
		}

		/** EMC generated per tick at full light. */
		public double genPerTick() {
			return this.genPerSecond / 20.0D;
		}

		/** Relay bonus EMC per tick (original sendRelayBonus: MK1 0.05 / MK2 0.15 / MK3 0.5). */
		public double relayBonus() {
			return this == MK1 ? 0.05D : this == MK2 ? 0.15D : 0.5D;
		}
	}

	private final Tier tier;
	private final SimpleContainer aux = new SimpleContainer(3);
	private final SimpleContainer input;
	private long emc;
	private double unprocessed;

	public EnergyCollectorBlockEntity(BlockPos pos, BlockState state) {
		super(TYPE, pos, state);
		this.tier = state.getBlock() instanceof EnergyCollectorBlock collector ? collector.tier() : Tier.MK1;
		this.input = new SimpleContainer(this.tier.inputSlots);
	}

	public Tier getTier() {
		return this.tier;
	}

	public long getMaxEmc() {
		return this.tier.maxEmc;
	}

	public SimpleContainer getAux() {
		return this.aux;
	}

	public SimpleContainer getInput() {
		return this.input;
	}

	public int getInputSlots() {
		return this.tier.inputSlots;
	}

	@Override
	public void dropContents() {
		super.dropContents();
		if (this.level != null) {
			AutomatedBlockEntity.dropContainer(this.level, this.worldPosition, this.aux);
		}
	}

	@Override
	protected SimpleContainer automationInventory() {
		return this.input;
	}

	public void tick() {
		Level level = this.level;
		if (level == null || level.isClientSide()) {
			return;
		}
		int sunLevel = sunLevel(level, this.worldPosition);
		this.unprocessed += this.tier.genPerTick() * (sunLevel / 16.0D);
		long add = (long) this.unprocessed;
		if (add > 0) {
			this.unprocessed -= add;
			long updated = Math.min(getMaxEmc(), this.emc + add);
			if (updated != this.emc) {
				this.emc = updated;
				setChanged();
			}
		}
		compactInput();
		chargeStar();
		fuelUpgrade();
		// Original sendRelayBonus only touches the six directly adjacent faces.
		if (this.emc > 0) {
			for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
				BlockEntity blockEntity = this.level.getBlockEntity(this.worldPosition.relative(direction));
				if (blockEntity instanceof RelayBlockEntity relay) {
					relay.addBonus(this.tier.relayBonus());
				}
			}
		}
		// Original sendToAllAcceptors: at most genRate EMC per tick, spread over adjacent acceptors.
		if (this.emc > 0) {
			long budget = Math.min(this.emc, this.tier.genPerSecond);
			long sent = EmcNetwork.sendToAllAcceptors(this.level, this.worldPosition, budget, false);
			if (sent > 0) {
				this.emc -= sent;
				setChanged();
			}
		}
	}

	/**
	 * Original {@code CollectorMK1BlockEntity#getSunLevel}: warm dimensions (the nether and anything else where water
	 * evaporates) always count as full light; otherwise the skylight above the collector plus one.
	 *
	 * <p>1.21.11 removed {@code DimensionType#ultraWarm()}; the equivalent environment attribute is
	 * {@code EnvironmentAttributes.WATER_EVAPORATES}.</p>
	 */
	public static int sunLevel(Level level, BlockPos pos) {
		Boolean evaporates = level.environmentAttributes().getValue(
				net.minecraft.world.attribute.EnvironmentAttributes.WATER_EVAPORATES, pos);
		if (Boolean.TRUE.equals(evaporates)) {
			return 16;
		}
		return level.getMaxLocalRawBrightness(pos.above()) + 1;
	}

	/** Pull a fuel/Klein stack from the input grid into the upgrading slot, and push the upgrade result back to the grid, like the original compactInventory/rotateUpgraded. */
	private void compactInput() {
		ItemStack upgrading = this.aux.getItem(0);
		if (upgrading.isEmpty()) {
			for (int i = 0; i < this.input.getContainerSize(); i++) {
				ItemStack candidate = this.input.getItem(i);
				if (candidate.isEmpty()) {
					continue;
				}
				if (candidate.getItem() instanceof KleinStarItem
						|| moze_intel.projecte.FuelMapper.getFuelUpgrade(candidate.getItem()) != null) {
					this.aux.setItem(0, candidate.copyWithCount(1));
					candidate.shrink(1);
					setChanged();
					break;
				}
			}
		}
		ItemStack result = this.aux.getItem(1);
		if (!result.isEmpty()) {
			ItemStack remainder = insertIntoInput(result.copy());
			if (remainder.getCount() != result.getCount()) {
				this.aux.setItem(1, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
				setChanged();
			}
		}
	}

	private ItemStack insertIntoInput(ItemStack stack) {
		for (int i = 0; i < this.input.getContainerSize() && !stack.isEmpty(); i++) {
			ItemStack existing = this.input.getItem(i);
			if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)
					&& existing.getCount() < existing.getMaxStackSize()) {
				int move = Math.min(stack.getCount(), existing.getMaxStackSize() - existing.getCount());
				existing.grow(move);
				stack.shrink(move);
			}
		}
		for (int i = 0; i < this.input.getContainerSize() && !stack.isEmpty(); i++) {
			if (this.input.getItem(i).isEmpty()) {
				this.input.setItem(i, stack.copy());
				stack = ItemStack.EMPTY;
			}
		}
		return stack;
	}
	private void fuelUpgrade() {
		ItemStack upgrading = this.aux.getItem(0);
		if (upgrading.isEmpty()) {
			return;
		}
		net.minecraft.world.item.Item next = moze_intel.projecte.FuelMapper.getFuelUpgrade(upgrading.getItem());
		if (next == null) {
			return;
		}
		ItemStack output = this.aux.getItem(1);
		ItemStack lock = this.aux.getItem(2);
		ItemStack target = lock.isEmpty() ? new ItemStack(next) : lock.copy();
		if (!output.isEmpty() && (!output.is(target.getItem()) || output.getCount() >= output.getMaxStackSize())) {
			return;
		}
		long cost = Math.max(0L, EmcValues.value(target.getItem()) - EmcValues.value(upgrading.getItem()));
		if (this.emc < cost) {
			return;
		}
		this.emc -= cost;
		upgrading.shrink(1);
		if (output.isEmpty()) {
			this.aux.setItem(1, target);
		} else {
			output.grow(1);
		}
		this.setChanged();
	}

	private void chargeStar() {
		ItemStack upgrading = this.aux.getItem(0);
		if (upgrading.isEmpty()) {
			return;
		}
		if (upgrading.getItem() instanceof KleinStarItem) {
			if (this.emc > 0) {
				long budget = this.tier.genPerSecond;
				long moved = KleinStarItem.addStored(upgrading, Math.min(this.emc, budget));
				if (moved > 0) {
					this.emc -= moved;
					setChanged();
				}
			}
		}
		// The original collector never burns items: the upgrading slot only holds fuel to upgrade or a Klein star to charge.
	}


	@Override
	public long acceptEmc(long amount) {
		if (amount <= 0) {
			return 0L;
		}
		this.emc = Math.max(0L, Math.min(getMaxEmc(), this.emc));
		long accepted = Math.min(amount, getMaxEmc() - this.emc);
		if (accepted > 0) {
			this.emc += accepted;
			setChanged();
		}
		return accepted;
	}

	public long getEmc() {
		return this.emc;
	}

	public long drain() {
		return drain(Long.MAX_VALUE);
	}

	public long drain(long amount) {
		long drained = Math.min(this.emc, amount);
		if (drained > 0) {
			this.emc -= drained;
			setChanged();
		}
		return drained;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("emc", this.emc);
		output.putDouble("unprocessed", this.unprocessed);
		for (int i = 0; i < 3; i++) {
			output.store("aux_" + i, ItemStack.OPTIONAL_CODEC, this.aux.getItem(i));
		}
		for (int i = 0; i < this.input.getContainerSize(); i++) {
			output.store("input_" + i, ItemStack.OPTIONAL_CODEC, this.input.getItem(i));
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.emc = Math.max(0L, Math.min(getMaxEmc(), input.getLongOr("emc", 0L)));
		this.unprocessed = input.getDoubleOr("unprocessed", 0.0D);
		for (int i = 0; i < 3; i++) {
			this.aux.setItem(i, input.read("aux_" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
		}
		for (int i = 0; i < this.input.getContainerSize(); i++) {
			this.input.setItem(i, input.read("input_" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
		}
	}
}
