package moze_intel.projecte.gameObjs;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Matter furnace. DM uses 9 input + 1 fuel + 9 output; RM uses 13 input + 1 fuel + 13 output (matching the original).
 */
public class DarkMatterFurnaceBlockEntity extends AutomatedBlockEntity implements EmcStorage {

	public static final int DM_INPUT_SLOTS = 9;
	public static final int DM_SLOT_COUNT = 19;
	public static final int RM_INPUT_SLOTS = 13;
	public static final int RM_SLOT_COUNT = 27;
	// Backwards-compatible DM aliases used by the existing menu/tests.
	public static final int INPUT_SLOTS = DM_INPUT_SLOTS;
	public static final int FUEL_SLOT = DM_INPUT_SLOTS;
	public static final int OUTPUT_START = DM_INPUT_SLOTS + 1;
	public static final int OUTPUT_SLOTS = DM_INPUT_SLOTS;
	public static final int SLOT_COUNT = DM_SLOT_COUNT;
	public static final int SMELT_TIME = 10;
	public static BlockEntityType<DarkMatterFurnaceBlockEntity> TYPE;

	private static final Map<Item, Item> SMELTING = Map.ofEntries(
			Map.entry(Items.IRON_ORE, Items.IRON_INGOT),
			Map.entry(Items.DEEPSLATE_IRON_ORE, Items.IRON_INGOT),
			Map.entry(Items.RAW_IRON, Items.IRON_INGOT),
			Map.entry(Items.GOLD_ORE, Items.GOLD_INGOT),
			Map.entry(Items.DEEPSLATE_GOLD_ORE, Items.GOLD_INGOT),
			Map.entry(Items.RAW_GOLD, Items.GOLD_INGOT),
			Map.entry(Items.COPPER_ORE, Items.COPPER_INGOT),
			Map.entry(Items.DEEPSLATE_COPPER_ORE, Items.COPPER_INGOT),
			Map.entry(Items.RAW_COPPER, Items.COPPER_INGOT),
			Map.entry(Items.SAND, Items.GLASS),
			Map.entry(Items.COBBLESTONE, Items.STONE),
			Map.entry(Items.CLAY_BALL, Items.BRICK),
			Map.entry(Items.POTATO, Items.BAKED_POTATO),
			Map.entry(Items.COD, Items.COOKED_COD),
			Map.entry(Items.SALMON, Items.COOKED_SALMON),
			Map.entry(Items.BEEF, Items.COOKED_BEEF),
			Map.entry(Items.PORKCHOP, Items.COOKED_PORKCHOP),
			Map.entry(Items.CHICKEN, Items.COOKED_CHICKEN),
			Map.entry(Items.MUTTON, Items.COOKED_MUTTON),
			Map.entry(Items.KELP, Items.DRIED_KELP)
	);
	private static final Map<Item, Integer> FUEL = new java.util.HashMap<>(Map.ofEntries(
			Map.entry(Items.COAL, 1600),
			Map.entry(Items.CHARCOAL, 1600),
			Map.entry(Items.COAL_BLOCK, 16000),
			Map.entry(Items.OAK_PLANKS, 300),
			Map.entry(Items.OAK_LOG, 300),
			Map.entry(Items.STICK, 100),
			Map.entry(Items.BLAZE_ROD, 2400)
	));

	public static void registerFuel(Item item, int burnTime) {
		FUEL.put(item, burnTime);
	}

	public static int burnTimeFor(Item item) {
		return FUEL.getOrDefault(item, 0);
	}

	private final int smeltTime;
	private final int efficiencyBonus;
	private final float oreDoubleChance;
	private final int inputSlots;
	private final int fuelSlot;
	private final int outputStart;
	private final int outputSlots;
	private final int slotCount;
	private final SimpleContainer inventory;
	private int progress;
	private int currentCookTime;
	private int burnTime;
	private int burnTotal;

	public DarkMatterFurnaceBlockEntity(BlockPos pos, BlockState state) {
		this(TYPE, pos, state, SMELT_TIME, 3, 0.5F, DM_INPUT_SLOTS);
	}

	protected DarkMatterFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int smeltTime,
			int efficiencyBonus, float oreDoubleChance, int inputSlots) {
		super(type, pos, state);
		this.smeltTime = smeltTime;
		this.currentCookTime = smeltTime;
		this.efficiencyBonus = efficiencyBonus;
		this.oreDoubleChance = oreDoubleChance;
		this.inputSlots = inputSlots;
		this.fuelSlot = inputSlots;
		this.outputStart = inputSlots + 1;
		this.outputSlots = inputSlots;
		this.slotCount = inputSlots * 2 + 1;
		this.inventory = new SimpleContainer(this.slotCount) {
			@Override
			public void setChanged() {
				super.setChanged();
				DarkMatterFurnaceBlockEntity.this.setChanged();
			}
		};
	}

	public int getSmeltTime() {
		return this.smeltTime;
	}

	public int inputSlots() {
		return this.inputSlots;
	}

	public int fuelSlot() {
		return this.fuelSlot;
	}

	public int outputStart() {
		return this.outputStart;
	}

	public int outputSlots() {
		return this.outputSlots;
	}

	public int slotCount() {
		return this.slotCount;
	}

	public SimpleContainer getInventory() {
		return this.inventory;
	}

	public int getProgress() {
		return this.progress;
	}

	public int getBurnTime() {
		return this.burnTime;
	}

	public int getBurnTotal() {
		return this.burnTotal;
	}

	public static final long EMC_PER_TICK = 2L;
	/** Original {@code DMFurnaceBlockEntity#getEmcInsertLimit}: at most 2 EMC may enter the buffer per insertion. */
	public static final long EMC_INSERT_LIMIT = 2L;
	public static final long MAX_EMC = 64L;
	/** Common (Fabric convention) tags used by the original ore doubling chance. */
	private static final net.minecraft.tags.TagKey<Item> ORES =
			net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
					net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "ores"));
	private static final net.minecraft.tags.TagKey<Item> RAW_MATERIALS =
			net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
					net.minecraft.resources.Identifier.fromNamespaceAndPath("c", "raw_materials"));
	private long emc;

	public long getEmc() {
		return this.emc;
	}

	@Override
	public long getMaxEmc() {
		return MAX_EMC;
	}

	/** Original matter furnaces burn 2 EMC per tick, fed by relays or by an EMC holding item in the fuel slot. */
	@Override
	public long acceptEmc(long amount) {
		// Original getEmcInsertLimit() == 2: a relay may only push 2 EMC into the furnace per tick.
		long moved = Math.max(0L, Math.min(Math.min(amount, EMC_INSERT_LIMIT), MAX_EMC - this.emc));
		if (moved > 0) {
			this.emc += moved;
			setChanged();
		}
		return moved;
	}

	public void tick() {
		if (this.level == null || this.level.isClientSide()) {
			return;
		}
		boolean changed = false;
		if (this.burnTime > 0) {
			this.burnTime--;
		}
		int inputIndex = -1;
		ItemStack input = ItemStack.EMPTY;
		ItemStack result = ItemStack.EMPTY;
		for (int i = 0; i < this.inputSlots; i++) {
			ItemStack candidate = this.inventory.getItem(i);
			if (candidate.isEmpty()) {
				continue;
			}
			ItemStack candidateResult = smeltingResult(candidate);
			if (!candidateResult.isEmpty() && canOutput(candidateResult)) {
				inputIndex = i;
				input = candidate;
				result = candidateResult;
				break;
			}
		}
		boolean canSmelt = inputIndex >= 0;
		ItemStack fuel = this.inventory.getItem(this.fuelSlot);
		if (canSmelt && !fuel.isEmpty() && fuel.getItem() instanceof KleinStarItem) {
			// Original DMFurnace: only an IItemEmcHolder (Klein star) in the fuel slot refuels the internal buffer,
			// and only the exact 2 EMC/tick amount can be pulled.
			if (KleinStarItem.stored(fuel) >= EMC_PER_TICK) {
				long moved = KleinStarItem.removeStored(fuel, EMC_PER_TICK);
				if (moved > 0) {
					this.emc += moved;
					changed = true;
				}
			}
		}
		// Original DMFurnace burns 2 EMC every tick whenever the buffer has any, even without a smeltable input
		// (idle consumption). This happens before the solid-fuel branch and is what keeps the furnace "lit".
		if (this.emc >= EMC_PER_TICK) {
			this.emc -= EMC_PER_TICK;
			this.burnTime = 1;
			this.burnTotal = 1;
			changed = true;
		}
		if (canSmelt) {
			if (this.burnTime <= 0 && !fuel.isEmpty()) {
				int burn = FUEL.getOrDefault(fuel.getItem(), 0);
				if (burn <= 0) {
					burn = this.level.fuelValues().burnDuration(fuel);
				}
				if (burn > 0) {
					fuel.shrink(1);
					this.burnTime = burn * this.smeltTime / 200 * this.efficiencyBonus;
					this.burnTotal = burn * this.smeltTime / 200 * this.efficiencyBonus;
					changed = true;
				}
			}
			if (this.burnTime > 0) {
				this.progress++;
				if (this.progress >= this.currentCookTime) {
					this.progress = 0;
					input.shrink(1);
					addOutput(result);
					// Original getDoubleChance: 50% for ores, 1/3 for raw materials, no bonus otherwise.
					if (this.level.random.nextFloat() < doubleChance(input)) {
						addOutput(result.copy());
					}
					changed = true;
				}
			}
		} else if (this.progress != 0) {
			this.progress = 0;
			changed = true;
		}
		if (changed) {
			this.inventory.setChanged();
		}
	}

	private float doubleChance(ItemStack input) {
		if (input.is(ORES)) {
			return this.oreDoubleChance;
		}
		if (input.is(RAW_MATERIALS)) {
			// Base rate for raw ore doubling chance is: 1 -> 1.333 which means we multiply our ore double chance by 2/3
			return this.oreDoubleChance * 2 / 3;
		}
		return 0.0F;
	}

	private int cookingTime(ItemStack input) {
		if (this.level == null || this.level.getServer() == null || input.isEmpty()) {
			return this.smeltTime;
		}
		var recipe = this.level.getServer().getRecipeManager().getRecipeFor(
				net.minecraft.world.item.crafting.RecipeType.SMELTING,
				new net.minecraft.world.item.crafting.SingleRecipeInput(input), this.level);
		if (recipe.isPresent()) {
			return Math.max(1, (int) Math.ceil(this.smeltTime
					* recipe.get().value().cookingTime() / 200.0D));
		}
		return this.smeltTime;
	}
	/** Resolves the smelting recipe for the given input, using the vanilla recipe system (matching the original matter furnaces). */
	private ItemStack smeltingResult(ItemStack input) {
		if (this.level == null || this.level.getServer() == null || input.isEmpty()) {
			return ItemStack.EMPTY;
		}
		var recipe = this.level.getServer().getRecipeManager().getRecipeFor(
				net.minecraft.world.item.crafting.RecipeType.SMELTING,
				new net.minecraft.world.item.crafting.SingleRecipeInput(input), this.level);
		if (recipe.isPresent()) {
			var singleInput = new net.minecraft.world.item.crafting.SingleRecipeInput(input);
			return recipe.get().value().assemble(singleInput, this.level.registryAccess());
		}
		return ItemStack.EMPTY;
	}

	private boolean canOutput(ItemStack result) {
		for (int i = 0; i < this.outputSlots; i++) {
			ItemStack output = this.inventory.getItem(this.outputStart + i);
			if (output.isEmpty() || (output.is(result.getItem()) && output.getCount() < output.getMaxStackSize())) {
				return true;
			}
		}
		return false;
	}

	private void addOutput(ItemStack result) {
		for (int i = 0; i < this.outputSlots; i++) {
			ItemStack output = this.inventory.getItem(this.outputStart + i);
			if (output.isEmpty()) {
				this.inventory.setItem(this.outputStart + i, result);
				return;
			}
			if (output.is(result.getItem()) && output.getCount() < output.getMaxStackSize()) {
				output.grow(1);
				return;
			}
		}
	}

	@Override
	protected SimpleContainer automationInventory() {
		return this.inventory;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("progress", this.progress);
		output.putInt("burnTime", this.burnTime);
		output.putInt("burnTotal", this.burnTotal);
		for (int i = 0; i < this.slotCount; i++) {
			output.store("slot_" + i, ItemStack.OPTIONAL_CODEC, this.inventory.getItem(i));
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.progress = input.getIntOr("progress", 0);
		this.burnTime = input.getIntOr("burnTime", 0);
		this.burnTotal = input.getIntOr("burnTotal", 0);
		for (int i = 0; i < this.slotCount; i++) {
			this.inventory.setItem(i, input.read("slot_" + i, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
		}
	}
}
