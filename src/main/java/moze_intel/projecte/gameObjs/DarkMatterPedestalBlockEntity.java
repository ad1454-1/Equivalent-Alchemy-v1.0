package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Dark matter pedestal. The original stores one item and a 1,000 EMC buffer; it runs the item's {@code updateInPedestal}
 * only while the pedestal is active, and activation is toggled by an empty-hand right click or a redstone rising edge.
 * It does not repair items or charge Klein stars by itself (that was a port-only behaviour).
 */
public class DarkMatterPedestalBlockEntity extends AutomatedBlockEntity implements EmcStorage {

	public static final long MAX_EMC = 1_000L;
	public static final int RANGE = 4;
	public static BlockEntityType<DarkMatterPedestalBlockEntity> TYPE;

	private long emc;
	private boolean isActive;
	private boolean previousRedstoneState;
	private int activityCooldown;
	private final SimpleContainer inventory = new SimpleContainer(1) {
		@Override
		public void setChanged() {
			super.setChanged();
			DarkMatterPedestalBlockEntity.this.setChanged();
		}
	};

	public DarkMatterPedestalBlockEntity(BlockPos pos, BlockState state) {
		super(TYPE, pos, state);
	}

	public SimpleContainer getInventory() {
		return this.inventory;
	}

	public long getEmc() {
		return this.emc;
	}

	@Override
	public long getMaxEmc() {
		return MAX_EMC;
	}

	@Override
	public long acceptEmc(long amount) {
		return addEmc(amount);
	}

	public void setEmc(long value) {
		this.emc = Math.max(0L, Math.min(MAX_EMC, value));
		setChanged();
	}

	public long addEmc(long value) {
		long accepted = Math.max(0L, Math.min(value, MAX_EMC - this.emc));
		this.emc += accepted;
		setChanged();
		return accepted;
	}

	public boolean getActive() {
		return this.isActive;
	}

	/** Original {@code DMPedestalBlockEntity#setActive}: play the charge/uncharge sound and particles on a real change. */
	public void setActive(Level level, BlockPos pos, boolean newState) {
		if (newState == this.isActive) {
			return;
		}
		if (newState) {
			level.playSound(null, pos, PESounds.get("charge"), SoundSource.BLOCKS, 1.0F, 1.0F);
			for (int i = 0; i < level.random.nextInt(35) + 10; ++i) {
				level.addParticle(ParticleTypes.WITCH,
						pos.getX() + 0.5D + level.random.nextGaussian() * 0.13D,
						pos.getY() + 1.0D + level.random.nextGaussian() * 0.13D,
						pos.getZ() + 0.5D + level.random.nextGaussian() * 0.13D,
						0.0D, 0.0D, 0.0D);
			}
		} else {
			level.playSound(null, pos, PESounds.get("uncharge"), SoundSource.BLOCKS, 1.0F, 1.0F);
			for (int i = 0; i < level.random.nextInt(35) + 10; ++i) {
				level.addParticle(ParticleTypes.SMOKE,
						pos.getX() + 0.5D + level.random.nextGaussian() * 0.13D,
						pos.getY() + 1.0D + level.random.nextGaussian() * 0.13D,
						pos.getZ() + 0.5D + level.random.nextGaussian() * 0.13D,
						0.0D, 0.0D, 0.0D);
			}
		}
		this.isActive = newState;
		setChanged();
		level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), net.minecraft.world.level.block.Block.UPDATE_IMMEDIATE);
	}

	public boolean getPreviousRedstoneState() {
		return this.previousRedstoneState;
	}

	public void setPreviousRedstoneState(boolean state) {
		this.previousRedstoneState = state;
		setChanged();
	}

	public int getActivityCooldown() {
		return this.activityCooldown;
	}

	public void setActivityCooldown(int cooldown) {
		this.activityCooldown = cooldown;
	}

	/** Whether the stored item is one of the items the original exposes through {@code IPedestalItem}. */
	public static boolean hasEffect(ItemStack stack) {
		// Exactly the items that implement the original IPedestalItem (Arcana and the density gem do not).
		return stack.getItem() instanceof BodyStoneItem || stack.getItem() instanceof SoulStoneItem
				|| stack.getItem() instanceof LifeStoneItem || stack.getItem() instanceof ZeroRingItem
				|| stack.getItem() instanceof IgnitionRingItem || stack.getItem() instanceof HarvestGoddessBandItem
				|| stack.getItem() instanceof WatchOfFlowingTimeItem || stack.getItem() instanceof RepairTalismanItem
				|| stack.getItem() instanceof EvertideAmuletItem || stack.getItem() instanceof VolcaniteAmuletItem
				|| stack.getItem() instanceof SwiftwolfRingItem || stack.getItem() instanceof BlackHoleBandItem
				|| stack.getItem() instanceof VoidRingItem
				|| stack.getItem() instanceof MindStoneItem || stack.getItem() instanceof ArchangelSmiteItem;
	}

	/** World targeted pedestal effects, mirroring each item's original {@code updateInPedestal}. */
	private static int applyWorldEffect(Level level, BlockPos pos, AABB bounds, ItemStack stack) {
		var item = stack.getItem();
		if (item instanceof MindStoneItem) {
			return MindStoneItem.pedestalEffect((net.minecraft.server.level.ServerLevel) level, pos, bounds, stack) > 0 ? 1 : 0;
		}
		if (item instanceof BlackHoleBandItem || item instanceof VoidRingItem) {
			return BlackHoleBandItem.pedestalEffect((net.minecraft.server.level.ServerLevel) level, pos, bounds) > 0 ? 1 : 0;
		}
		if (item instanceof IgnitionRingItem) {
			return IgnitionRingItem.pedestalEffect((net.minecraft.server.level.ServerLevel) level, bounds) > 0 ? 1 : 0;
		}
		if (item instanceof ZeroRingItem) {
			return ZeroRingItem.pedestalEffect((net.minecraft.server.level.ServerLevel) level, bounds) > 0 ? 1 : 0;
		}
		if (item instanceof SwiftwolfRingItem) {
			return SwiftwolfRingItem.pedestalEffect((net.minecraft.server.level.ServerLevel) level, bounds) > 0 ? 1 : 0;
		}
		if (item instanceof HarvestGoddessBandItem) {
			return HarvestGoddessBandItem.pedestalEffect((net.minecraft.server.level.ServerLevel) level, bounds) > 0 ? 1 : 0;
		}
		if (item instanceof WatchOfFlowingTimeItem) {
			return WatchOfFlowingTimeItem.pedestalEffect((net.minecraft.server.level.ServerLevel) level, bounds,
					moze_intel.projecte.config.ProjectEConfig.Server.Effects.timePedBonus,
					moze_intel.projecte.config.ProjectEConfig.Server.Effects.timePedMobSlowness) > 0 ? 1 : 0;
		}
		if (item instanceof ArchangelSmiteItem) {
			return ArchangelSmiteItem.pedestalEffect((net.minecraft.server.level.ServerLevel) level, bounds) > 0 ? 1 : 0;
		}
		return 0;
	}

	public static void applyEffect(ServerPlayer player, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}
		var item = stack.getItem();
		if (item instanceof BodyStoneItem) {
			BodyStoneItem.pedestalFeed(player);
		} else if (item instanceof SoulStoneItem) {
			SoulStoneItem.healAmount(player, 1.0F);
		} else if (item instanceof RepairTalismanItem) {
			RepairTalismanItem.repairInventory(player);
		} else if (item instanceof EvertideAmuletItem) {
			player.setAirSupply(player.getMaxAirSupply());
			if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
				EvertideAmuletItem.makeRain(serverLevel);
			}
		} else if (item instanceof VolcaniteAmuletItem) {
			player.clearFire();
			if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
				VolcaniteAmuletItem.clearWeather(serverLevel);
			}
		} else if (item instanceof LifeStoneItem) {
			LifeStoneItem.healAmount(player, 1.0F, 1);
			BodyStoneItem.pedestalFeed(player);
		}
	}

	/** Runs one pedestal effect pass; the per-item cooldown is handled by {@link #tick()}. */
	public void runEffects(ItemStack stack) {
		if (this.level == null || this.level.isClientSide()) {
			return;
		}
		AABB bounds = new AABB(this.worldPosition).inflate(RANGE);
		int worldChanges = applyWorldEffect(this.level, this.worldPosition, bounds, stack);
		for (ServerPlayer nearby : this.level.getEntitiesOfClass(ServerPlayer.class, bounds)) {
			applyEffect(nearby, stack);
		}
		if (worldChanges > 0) {
			// Some effects (e.g. the mind stone) mutate the stored stack's components.
			this.inventory.setChanged();
		}
	}

	/** Original per-item pedestal cooldowns (ticks, default server.cooldown.pedestal values). */
	private static int cooldownFor(ItemStack stack) {
		Item item = stack.getItem();
		if (item == PE211.ARCHANGEL_SMITE) {
			return 40;
		}
		if (item == PE211.BODY_STONE) {
			return 10;
		}
		if (item == PE211.EVERTIDE_AMULET) {
			return 20;
		}
		if (item == PE211.HARVEST_GODDESS_BAND) {
			return 10;
		}
		if (item == PE211.IGNITION_RING) {
			return 40;
		}
		if (item == PE211.LIFE_STONE) {
			return 5;
		}
		if (item == PE211.REPAIR_TALISMAN) {
			return 20;
		}
		if (item == PE211.SWIFTWOLF_RING) {
			return 70;
		}
		if (item == PE211.SOUL_STONE) {
			return 10;
		}
		if (item == PE211.VOLCANITE_AMULET) {
			return 20;
		}
		if (item == PE211.ZERO_RING) {
			return 40;
		}
		if (item == PE211.WATCH_OF_FLOWING_TIME || item == PE211.BLACK_HOLE_BAND
				|| item == PE211.VOID_RING || item == PE211.MIND_STONE) {
			// These original updateInPedestal implementations have no activity cooldown.
			return 0;
		}
		return 20;
	}

	/**
	 * Original tick: only execute while active. If the stored item is no longer a pedestal item the pedestal switches
	 * itself off. The item cooldown only counts down while active, matching the original updateInPedestal.
	 */
	public void tick() {
		if (this.level == null || this.level.isClientSide()) {
			return;
		}
		if (!this.isActive) {
			return;
		}
		ItemStack stack = this.inventory.getItem(0);
		if (!hasEffect(stack)) {
			setActive(this.level, this.worldPosition, false);
			return;
		}
		if (this.activityCooldown <= 0) {
			runEffects(stack);
			this.activityCooldown = cooldownFor(stack);
		} else {
			this.activityCooldown--;
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("emc", this.emc);
		output.putBoolean("active", this.isActive);
		output.putBoolean("powered", this.previousRedstoneState);
		output.putInt("activity_cooldown", this.activityCooldown);
		output.store("item", ItemStack.OPTIONAL_CODEC, this.inventory.getItem(0));
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.emc = input.getLongOr("emc", 0L);
		this.isActive = input.getBooleanOr("active", false);
		this.previousRedstoneState = input.getBooleanOr("powered", false);
		this.activityCooldown = input.getIntOr("activity_cooldown", 0);
		this.inventory.setItem(0, input.read("item", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
	}

	@Override
	protected SimpleContainer automationInventory() {
		return this.inventory;
	}
}
