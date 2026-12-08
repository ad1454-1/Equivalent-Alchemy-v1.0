package moze_intel.projecte.gameObjs;

import com.mojang.math.Constants;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;
import moze_intel.projecte.PE211;
import moze_intel.projecte.config.ProjectEConfig;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;

/**
 * Faithful Fabric port of the original {@code moze_intel.projecte.utils.ToolHelper} plus the pieces of
 * {@code WorldHelper} that it relies on.
 *
 * <p>Every AOE action takes an {@code emcCost} in the original, but every caller passes {@code 0}, and
 * {@code ItemPE.consumeFuel} returns {@code true} immediately for a non-positive amount, so the EMC cost is
 * omitted here (free operation, exactly like the reference implementation).</p>
 *
 * <p>NeoForge's {@code ItemAbility} system does not exist on Fabric, so the four tool transform actions
 * (strip / scrape / wax off / flatten / till) are evaluated with the same vanilla state maps the NeoForge
 * hooks use: {@code AxeItem.STRIPPABLES}, {@code WeatheringCopper.getPrevious},
 * {@code HoneycombItem.WAX_OFF_BY_BLOCK}, {@code ShovelItem.FLATTENABLES} and {@code HoeItem.TILLABLES}.</p>
 */
public final class ToolHelper {

	/** Original {@code Constants.MAX_VEIN_SIZE}. */
	public static final int MAX_VEIN_SIZE = 250;

	/** Original {@code PETags.Blocks.MINEABLE_WITH_PE_SWORD} (only {@code minecraft:cobweb}). */
	public static final TagKey<Block> MINEABLE_WITH_PE_SWORD = blockTag("mineable/sword");
	/** Original {@code PETags.Blocks.MINEABLE_WITH_PE_HAMMER}. */
	public static final TagKey<Block> MINEABLE_WITH_PE_HAMMER = blockTag("mineable/hammer");
	/** Original {@code PETags.Blocks.MINEABLE_WITH_PE_KATAR}. */
	public static final TagKey<Block> MINEABLE_WITH_PE_KATAR = blockTag("mineable/katar");
	/** Original {@code PETags.Blocks.MINEABLE_WITH_PE_MORNING_STAR}. */
	public static final TagKey<Block> MINEABLE_WITH_PE_MORNING_STAR = blockTag("mineable/morning_star");
	/** Original {@code PETags.Blocks.INCORRECT_FOR_DARK_MATTER_TOOL}. */
	public static final TagKey<Block> INCORRECT_FOR_DARK_MATTER_TOOL = blockTag("incorrect_for_dark_matter_tool");
	/** Original {@code PETags.Blocks.INCORRECT_FOR_RED_MATTER_TOOL}. */
	public static final TagKey<Block> INCORRECT_FOR_RED_MATTER_TOOL = blockTag("incorrect_for_red_matter_tool");
	/** Original {@code PETags.Blocks.VEIN_SHOVEL} (clay + {@code #c:gravels}). */
	public static final TagKey<Block> VEIN_SHOVEL = blockTag("vein/shovel");
	/** Original {@code PETags.Blocks.FARMING_OVERRIDE} (only {@code minecraft:pink_petals}). */
	public static final TagKey<Block> FARMING_OVERRIDE = blockTag("farming_override");
	/** Original {@code Tags.Blocks.ORES} ({@code #c:ores}). */
	public static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK,
			Identifier.fromNamespaceAndPath("c", "ores"));

	private static final Direction[] DIRECTIONS = Direction.values();
	private static final Predicate<Entity> SHEARABLE = entity -> !entity.isSpectator() && entity instanceof Shearable;
	private static final Predicate<Entity> SLAY_MOB = entity -> !entity.isSpectator() && entity instanceof Enemy;
	private static final Predicate<Entity> SLAY_ALL = entity -> !entity.isSpectator() && (entity instanceof Enemy || entity instanceof LivingEntity);

	private static final Method DROP_FROM_SHEARING = findShearingDropMethod();

	private ToolHelper() {
	}

	private static TagKey<Block> blockTag(String path) {
		return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("projecte", path));
	}

	private static Method findShearingDropMethod() {
		try {
			Method method = LivingEntity.class.getDeclaredMethod("dropFromShearingLootTable", ServerLevel.class,
					ResourceKey.class, ItemStack.class, BiConsumer.class);
			method.setAccessible(true);
			return method;
		} catch (ReflectiveOperationException exception) {
			PE211.LOGGER.warn("ProjectE could not find LivingEntity#dropFromShearingLootTable; entity shearing will fall back to vanilla", exception);
			return null;
		}
	}

	// ---------------------------------------------------------------------------------------------
	// Charge and matter helpers
	// ---------------------------------------------------------------------------------------------

	public static int getCharge(ItemStack stack) {
		int charge = stack.getOrDefault(PEDataComponents.CHARGE, 0);
		int max = ToolControl.numCharges(stack);
		if (max <= 0) {
			return Math.max(0, charge);
		}
		return Math.max(0, Math.min(charge, max));
	}

	/** Original {@code ToolHelper.getDestroySpeed}: an unharvestable block keeps its speed of 1. */
	public static float getDestroySpeed(float parentDestroySpeed, int chargeModifier, int charge) {
		if (parentDestroySpeed == 1) {
			return parentDestroySpeed;
		}
		return parentDestroySpeed + chargeModifier * charge;
	}

	/** Original {@code ToolHelper.canMatterMine}: the tool has to be at least the block's matter tier. */
	public static boolean canMatterMine(int toolTier, Block block) {
		int blockTier = matterTier(block);
		return blockTier >= 0 && blockTier <= toolTier;
	}

	public static int matterTier(Block block) {
		if (block instanceof IMatterBlock matterBlock) {
			return matterBlock.getMatterTier();
		}
		return -1;
	}

	// ---------------------------------------------------------------------------------------------
	// Geometry (original WorldHelper)
	// ---------------------------------------------------------------------------------------------

	public static AABB getBroadBox(BlockPos pos, Direction direction, int breadth) {
		AABB point = new AABB(pos);
		if (breadth == 0) {
			return point;
		}
		return switch (direction) {
			case EAST, WEST -> point.inflate(0, breadth, breadth);
			case UP, DOWN -> point.inflate(breadth, 0, breadth);
			case SOUTH, NORTH -> point.inflate(breadth, breadth, 0);
		};
	}

	public static AABB getBroadDeepBox(BlockPos pos, Direction direction, int offset) {
		return getBroadDeepBox(pos, direction, offset, 2 * offset);
	}

	public static AABB getBroadDeepBox(BlockPos pos, Direction direction, int breadth, int depth) {
		AABB box = getBroadBox(pos, direction, breadth);
		if (depth == 0) {
			return box;
		}
		return box.expandTowards(depth * -direction.getStepX(), depth * -direction.getStepY(), depth * -direction.getStepZ());
	}

	public static AABB getFlatYBox(BlockPos pos, int offset) {
		return getBroadBox(pos, Direction.UP, offset);
	}

	/**
	 * Original {@code WorldHelper.getPositionsInBox}: inclusive of all positions in the AABB except those that
	 * start on the edge (the original shrinks the box by an epsilon first).
	 */
	public static Iterable<BlockPos> getPositionsInBox(AABB box) {
		float epsilon = Constants.EPSILON;
		return BlockPos.betweenClosed(
				(int) Math.floor(box.minX + epsilon),
				(int) Math.floor(box.minY + epsilon),
				(int) Math.floor(box.minZ + epsilon),
				(int) Math.floor(box.maxX - epsilon),
				(int) Math.floor(box.maxY - epsilon),
				(int) Math.floor(box.maxZ - epsilon));
	}

	public static Iterable<BlockPos> horizontalPositionsAround(BlockPos pos, int horizontalRadius) {
		return positionsAround(pos, horizontalRadius, 0, horizontalRadius);
	}

	public static Iterable<BlockPos> positionsAround(BlockPos pos, int radius) {
		return positionsAround(pos, radius, radius, radius);
	}

	public static Iterable<BlockPos> positionsAround(BlockPos pos, int xRadius, int yRadius, int zRadius) {
		return BlockPos.betweenClosed(pos.offset(-xRadius, -yRadius, -zRadius), pos.offset(xRadius, yRadius, zRadius));
	}

	// ---------------------------------------------------------------------------------------------
	// Permissions / drops
	// ---------------------------------------------------------------------------------------------

	/** Original {@code PlayerHelper.hasEditPermission}. */
	public static boolean hasEditPermission(Player player, Level level, BlockPos pos) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return false;
		}
		if (!player.mayInteract(serverLevel, pos)) {
			return false;
		}
		for (Direction direction : DIRECTIONS) {
			if (!player.mayUseItemAt(pos, direction, ItemStack.EMPTY)) {
				return false;
			}
		}
		return true;
	}

	/** Original {@code PlayerHelper.checkBreakPermission}: fires the (mod) block break event and checks for cancelling. */
	public static boolean checkBreakPermission(ServerPlayer player, Level level, BlockPos pos) {
		return net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.invoker()
				.beforeBlockBreak(level, player, pos, level.getBlockState(pos), level.getBlockEntity(pos));
	}

	public static boolean hasBreakPermission(ServerPlayer player, Level level, BlockPos pos) {
		return hasEditPermission(player, level, pos) && checkBreakPermission(player, level, pos);
	}

	/** Original {@code WorldHelper.createLootDrop}: merge the drops into as few item entities as possible. */
	public static void createLootDrop(List<ItemStack> drops, Level level, BlockPos pos) {
		createLootDrop(drops, level, pos.getX(), pos.getY(), pos.getZ());
	}

	public static void createLootDrop(List<ItemStack> drops, Level level, Vec3 pos) {
		createLootDrop(drops, level, pos.x(), pos.y(), pos.z());
	}

	public static void createLootDrop(List<ItemStack> drops, Level level, double x, double y, double z) {
		if (drops.isEmpty()) {
			return;
		}
		//Track one item entity per (item + components) pair, filling it up to the maximum stack size
		Map<ItemStack, ItemEntity> knownItems = new java.util.LinkedHashMap<>();
		for (ItemStack drop : drops) {
			if (drop.isEmpty()) {
				continue;
			}
			int dropCount = drop.getCount();
			ItemEntity itemEntity = knownItems.get(drop);
			if (itemEntity != null) {
				int availableRoom = drop.getMaxStackSize() - itemEntity.getItem().getCount();
				if (dropCount <= availableRoom) {
					itemEntity.getItem().grow(dropCount);
					if (dropCount == availableRoom) {
						knownItems.remove(drop);
						level.addFreshEntity(itemEntity);
					}
					continue;
				}
				itemEntity.getItem().grow(availableRoom);
				knownItems.remove(drop);
				level.addFreshEntity(itemEntity);
				dropCount -= availableRoom;
			}
			itemEntity = new ItemEntity(level, x, y, z, drop.copyWithCount(dropCount));
			knownItems.put(drop, itemEntity);
		}
		for (ItemEntity itemEntity : knownItems.values()) {
			level.addFreshEntity(itemEntity);
		}
	}

	// ---------------------------------------------------------------------------------------------
	// Vanilla tool action state transforms (NeoForge ItemAbilities equivalents)
	// ---------------------------------------------------------------------------------------------

	public enum ToolAction {
		AXE_STRIP, AXE_SCRAPE, AXE_WAX_OFF, SHOVEL_FLATTEN, HOE_TILL
	}

	/** Exposes the protected vanilla maps without needing a NeoForge item ability registry. */
	private static final class AxeAccess extends AxeItem {
		private AxeAccess() {
			super(null, 0.0F, 0.0F, new Item.Properties());
		}

		static Map<Block, Block> strippables() {
			return STRIPPABLES;
		}
	}

	private static final class ShovelAccess extends ShovelItem {
		private ShovelAccess() {
			super(null, 0.0F, 0.0F, new Item.Properties());
		}

		static Map<Block, BlockState> flattenables() {
			return FLATTENABLES;
		}
	}

	private static final class HoeAccess extends HoeItem {
		private HoeAccess() {
			super(null, 0.0F, 0.0F, new Item.Properties());
		}

		static Map<Block, com.mojang.datafixers.util.Pair<Predicate<UseOnContext>, Consumer<UseOnContext>>> tillables() {
			return TILLABLES;
		}
	}

	/**
	 * Original {@code BlockState#getToolModifiedState(context, action, simulate)} for the actions PE uses. For tilling the
	 * vanilla {@code TILLABLES} consumers are opaque, but every vanilla entry turns the block into farmland, so the target
	 * state is taken from {@code Blocks.FARMLAND} while the exact predicate/consumer pair is still consulted.
	 */
	public static BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction action) {
		return switch (action) {
			case AXE_STRIP -> getStripped(state);
			case AXE_SCRAPE -> WeatheringCopper.getPrevious(state).orElse(null);
			case AXE_WAX_OFF -> {
				Block unwaxed = HoneycombItem.WAX_OFF_BY_BLOCK.get().get(state.getBlock());
				yield unwaxed == null ? null : unwaxed.withPropertiesOf(state);
			}
			case SHOVEL_FLATTEN -> ShovelAccess.flattenables().get(state.getBlock());
			case HOE_TILL -> {
				var pair = HoeAccess.tillables().get(state.getBlock());
				if (pair == null || !pair.getFirst().test(context)) {
					yield null;
				}
				yield net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState();
			}
		};
	}

	private static BlockState getStripped(BlockState state) {
		Block stripped = AxeAccess.strippables().get(state.getBlock());
		if (stripped == null) {
			return null;
		}
		return stripped.withPropertiesOf(state);
	}

	public static boolean canTill(UseOnContext context) {
		BlockState state = context.getLevel().getBlockState(context.getClickedPos());
		var pair = HoeAccess.tillables().get(state.getBlock());
		return pair != null && pair.getFirst().test(context);
	}

	public static BlockState flattenState(BlockState state) {
		return ShovelAccess.flattenables().get(state.getBlock());
	}

	// ---------------------------------------------------------------------------------------------
	// AOE use (strip / scrape / wax off / flatten / till)
	// ---------------------------------------------------------------------------------------------

	private interface ToolAOEData {

		boolean isValid(Level level, BlockPos pos, BlockState state);

		default void persistData(Level level, BlockPos pos, BlockState state, Direction side) {
		}

		Iterable<BlockPos> getTargetPositions(BlockPos pos, Direction side, int radius);
	}

	private static class FlatToolAOEData implements ToolAOEData {

		@Override
		public boolean isValid(Level level, BlockPos pos, BlockState state) {
			return true;
		}

		@Override
		public Iterable<BlockPos> getTargetPositions(BlockPos pos, Direction side, int radius) {
			return horizontalPositionsAround(pos, radius);
		}
	}

	private static final class HoeToolAOEData extends FlatToolAOEData {

		@Override
		public boolean isValid(Level level, BlockPos pos, BlockState state) {
			//Original deliberately accepts every position (plants on top no longer block conversions)
			return true;
		}
	}

	private static final class ShovelToolAOEData extends FlatToolAOEData {

		@Override
		public boolean isValid(Level level, BlockPos pos, BlockState state) {
			BlockPos abovePos = pos.above();
			BlockState aboveState = level.getBlockState(abovePos);
			if (aboveState.isAir()) {
				return true;
			}
			if (aboveState.is(FARMING_OVERRIDE) || aboveState.canBeReplaced() && aboveState.is(BlockTags.REPLACEABLE_BY_TREES)) {
				return aboveState.getFluidState().isEmpty() && !aboveState.isSolidRender();
			}
			return false;
		}
	}

	private static final class AxeToolAOEData implements ToolAOEData {

		private Axis axis;
		private boolean isSet;

		@Override
		public boolean isValid(Level level, BlockPos pos, BlockState state) {
			return !isSet || axis == getAxis(state);
		}

		@Override
		public void persistData(Level level, BlockPos pos, BlockState state, Direction side) {
			axis = getAxis(state);
			isSet = true;
		}

		@Override
		public Iterable<BlockPos> getTargetPositions(BlockPos pos, Direction side, int radius) {
			return getPositionsInBox(getBroadBox(pos, side, radius));
		}

		private Axis getAxis(BlockState state) {
			return state.hasProperty(RotatedPillarBlock.AXIS) ? state.getValue(RotatedPillarBlock.AXIS) : null;
		}
	}

	/** Subclass so the protected {@link UseOnContext} constructor can be used for adjusted AOE contexts. */
	private static final class AdjustedUseOnContext extends UseOnContext {
		private AdjustedUseOnContext(Level level, Player player, InteractionHand hand, ItemStack stack, BlockHitResult hit) {
			super(level, player, hand, stack, hit);
		}
	}

	private static InteractionResult useAOE(UseOnContext context, BlockState clickedState, ToolAction action, SoundEvent sound,
			int particle, ToolAOEData toolAOEData) {
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		if (!toolAOEData.isValid(level, pos, clickedState)) {
			return InteractionResult.PASS;
		}
		BlockState modifiedState = getToolModifiedState(clickedState, context, action);
		if (modifiedState == null) {
			return InteractionResult.PASS;
		} else if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer) player, pos, context.getItemInHand());
		level.setBlock(pos, modifiedState, Block.UPDATE_ALL_IMMEDIATE);
		droppedTillBonus(level, pos, clickedState, action);
		level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
		if (particle != -1) {
			level.levelEvent(particle, pos, 0);
		}
		ItemStack stack = context.getItemInHand();
		int charge = getCharge(stack);
		if (charge > 0) {
			Direction side = context.getClickedFace();
			toolAOEData.persistData(level, pos, clickedState, side);
			for (BlockPos newPos : toolAOEData.getTargetPositions(pos, side, charge)) {
				if (pos.equals(newPos)) {
					continue;
				}
				BlockState state = level.getBlockState(newPos);
				UseOnContext adjustedContext = new AdjustedUseOnContext(level, player, context.getHand(), stack,
						new BlockHitResult(
								context.getClickLocation().add(newPos.getX() - pos.getX(), newPos.getY() - pos.getY(), newPos.getZ() - pos.getZ()),
								context.getClickedFace(), newPos, context.isInside()));
				if (toolAOEData.isValid(level, newPos, state) && modifiedState == getToolModifiedState(state, adjustedContext, action)) {
					newPos = newPos.immutable();
					CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer) player, newPos, context.getItemInHand());
					level.setBlock(newPos, modifiedState, Block.UPDATE_ALL_IMMEDIATE);
					droppedTillBonus(level, newPos, state, action);
					if (particle != -1) {
						level.levelEvent(particle, newPos, 0);
					}
				}
			}
		}
		if (!(context.getItemInHand().getItem() instanceof KatarItem)) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("charge"), SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		return InteractionResult.CONSUME;
	}

	/** Vanilla {@code changeIntoStateAndDropItem}: tilling rooted dirt also drops hanging roots. */
	private static void droppedTillBonus(Level level, BlockPos pos, BlockState previousState, ToolAction action) {
		if (action == ToolAction.HOE_TILL && previousState.is(net.minecraft.world.level.block.Blocks.ROOTED_DIRT)) {
			Block.popResource(level, pos, new ItemStack(net.minecraft.world.item.Items.HANGING_ROOTS));
		}
	}

	/** Original {@code ToolHelper.stripLogsAOE}. */
	public static InteractionResult stripLogsAOE(UseOnContext context, BlockState clickedState) {
		if (ProjectEConfig.Server.Items.disableAllRadiusMining) {
			return InteractionResult.PASS;
		}
		return useAOE(context, clickedState, ToolAction.AXE_STRIP, SoundEvents.AXE_STRIP, -1, new AxeToolAOEData());
	}

	/** Original {@code ToolHelper.scrapeAOE}. */
	public static InteractionResult scrapeAOE(UseOnContext context, BlockState clickedState) {
		if (ProjectEConfig.Server.Items.disableAllRadiusMining) {
			return InteractionResult.PASS;
		}
		return useAOE(context, clickedState, ToolAction.AXE_SCRAPE, SoundEvents.AXE_SCRAPE, LevelEvent.PARTICLES_SCRAPE, new AxeToolAOEData());
	}

	/** Original {@code ToolHelper.waxOffAOE}. */
	public static InteractionResult waxOffAOE(UseOnContext context, BlockState clickedState) {
		if (ProjectEConfig.Server.Items.disableAllRadiusMining) {
			return InteractionResult.PASS;
		}
		return useAOE(context, clickedState, ToolAction.AXE_WAX_OFF, SoundEvents.AXE_WAX_OFF, LevelEvent.PARTICLES_WAX_OFF, new AxeToolAOEData());
	}

	/** Original {@code ToolHelper.flattenAOE}; a block cannot be flattened from below. */
	public static InteractionResult flattenAOE(UseOnContext context, BlockState clickedState) {
		if (ProjectEConfig.Server.Items.disableAllRadiusMining) {
			return InteractionResult.PASS;
		}
		if (context.getClickedFace() == Direction.DOWN) {
			return InteractionResult.PASS;
		}
		return useAOE(context, clickedState, ToolAction.SHOVEL_FLATTEN, SoundEvents.SHOVEL_FLATTEN, -1, new ShovelToolAOEData());
	}

	/** Original {@code ToolHelper.tillAOE}. */
	public static InteractionResult tillAOE(UseOnContext context, BlockState clickedState) {
		if (ProjectEConfig.Server.Items.disableAllRadiusMining) {
			return InteractionResult.PASS;
		}
		return useAOE(context, clickedState, ToolAction.HOE_TILL, SoundEvents.HOE_TILL, -1, new HoeToolAOEData());
	}

	/** Original {@code ToolHelper.dowseCampfire}. */
	public static InteractionResult dowseCampfire(UseOnContext context, BlockState state) {
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}
		if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
			Level level = context.getLevel();
			BlockPos pos = context.getClickedPos();
			if (!level.isClientSide()) {
				level.levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
			}
			CampfireBlock.dowse(player, level, pos, state);
			if (!level.isClientSide()) {
				level.setBlock(pos, state.setValue(CampfireBlock.LIT, Boolean.FALSE), Block.UPDATE_ALL_IMMEDIATE);
			}
			return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	/** Original {@code ToolHelper.performActions}: run each action until one consumes the interaction. */
	@SafeVarargs
	public static InteractionResult performActions(UseOnContext context, BlockState state, InteractionResult firstAction,
			BiPredicate<UseOnContext, BlockState>... secondaryActions) {
		//Kept for API parity; the action chain itself is written out in each tool for readability.
		if (firstAction.consumesAction()) {
			return firstAction;
		}
		InteractionResult result = firstAction;
		boolean hasFailed = result == InteractionResult.FAIL;
		for (BiPredicate<UseOnContext, BlockState> secondaryAction : secondaryActions) {
			if (secondaryAction.test(context, state)) {
				return InteractionResult.SUCCESS;
			}
		}
		return hasFailed ? InteractionResult.FAIL : InteractionResult.PASS;
	}

	// ---------------------------------------------------------------------------------------------
	// Mass clearing / digging
	// ---------------------------------------------------------------------------------------------

	/** Original {@code ToolHelper.clearTagAOE}. */
	public static InteractionResult clearTagAOE(Level level, Player player, InteractionHand hand, ItemStack stack, long emcCost, TagKey<Block> tag) {
		if (ProjectEConfig.Server.Items.disableAllRadiusMining) {
			return InteractionResult.PASS;
		}
		int charge = getCharge(stack);
		if (charge == 0) {
			return InteractionResult.PASS;
		}
		int horizontalRadius = 5 * charge;
		int verticalRadius = 2 * horizontalRadius;
		boolean hasAction = false;
		List<ItemStack> drops = new ArrayList<>();
		for (BlockPos pos : getPositionsInBox(player.getBoundingBox().inflate(horizontalRadius, verticalRadius, horizontalRadius))) {
			BlockState state = level.getBlockState(pos);
			if (state.is(tag)) {
				if (level.isClientSide()) {
					return InteractionResult.SUCCESS;
				}
				pos = pos.immutable();
				if (hasBreakPermission((ServerPlayer) player, level, pos)) {
					drops.addAll(Block.getDrops(state, (ServerLevel) level, pos, level.getBlockEntity(pos), player, stack));
					level.removeBlock(pos, false);
					hasAction = true;
					if (level.random.nextInt(5) == 0) {
						((ServerLevel) level).sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
								pos.getX(), pos.getY(), pos.getZ(), 2, 0, 0, 0, 0);
					}
				}
			}
		}
		if (hasAction) {
			createLootDrop(drops, level, player.position());
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	/** Original {@code ToolHelper.digAOE}. */
	public static InteractionResult digAOE(Level level, Player player, InteractionHand hand, ItemStack stack, BlockPos pos, Direction sideHit,
			boolean affectDepth, long emcCost) {
		if (ProjectEConfig.Server.Items.disableAllRadiusMining) {
			return InteractionResult.PASS;
		}
		int charge = getCharge(stack);
		if (charge == 0) {
			return InteractionResult.PASS;
		}
		AABB box = affectDepth ? getBroadDeepBox(pos, sideHit, charge) : getFlatYBox(pos, charge);
		boolean hasAction = false;
		List<ItemStack> drops = new ArrayList<>();
		for (BlockPos newPos : getPositionsInBox(box)) {
			BlockState state = level.getBlockState(newPos);
			if (!state.isAir() && state.getDestroySpeed(level, newPos) != Block.INDESTRUCTIBLE && stack.isCorrectToolForDrops(state)) {
				if (level.isClientSide()) {
					return InteractionResult.SUCCESS;
				}
				newPos = newPos.immutable();
				if (hasBreakPermission((ServerPlayer) player, level, newPos)) {
					drops.addAll(Block.getDrops(state, (ServerLevel) level, newPos, level.getBlockEntity(newPos), player, stack));
					level.removeBlock(newPos, false);
					hasAction = true;
				}
			}
		}
		if (hasAction) {
			createLootDrop(drops, level, pos);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("destruct"), SoundSource.PLAYERS, 1.0F, 1.0F);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	/** Original {@code ToolHelper.digBasedOnMode}. Charge has no effect on the mode shape. */
	public static void digBasedOnMode(ItemStack stack, Level level, BlockPos pos, LivingEntity living, RayTracePointer tracePointer,
			int mode, int matterTier) {
		if (level.isClientSide() || mode == 0 || ProjectEConfig.Server.Items.disableAllRadiusMining || !(living instanceof Player player)) {
			return;
		}
		BlockHitResult result = tracePointer.rayTrace(level, player, ClipContext.Fluid.NONE);
		// Fabric calls Item#mineBlock after the block was removed, so the POV ray no longer hits pos.
		// Keep its side when it agrees, otherwise derive a stable side from the player's look vector.
		net.minecraft.world.phys.Vec3 look = player.getLookAngle();
		Direction sideHit = result.getType() != Type.MISS && pos.equals(result.getBlockPos())
				? result.getDirection()
				: Direction.getNearest(net.minecraft.util.Mth.floor(look.x), net.minecraft.util.Mth.floor(look.y),
						net.minecraft.util.Mth.floor(look.z), Direction.UP);
		List<ItemStack> drops = new ArrayList<>();
		for (BlockPos digPos : getTargets(pos, player, sideHit, mode)) {
			BlockState state = level.getBlockState(digPos);
			if (!state.isAir() && state.getDestroySpeed(level, digPos) != Block.INDESTRUCTIBLE && stack.isCorrectToolForDrops(state)) {
				digPos = digPos.immutable();
				if (hasBreakPermission((ServerPlayer) player, level, digPos)) {
					drops.addAll(Block.getDrops(state, (ServerLevel) level, digPos, level.getBlockEntity(digPos), player, stack));
					level.removeBlock(digPos, false);
				}
			}
		}
		createLootDrop(drops, level, pos);
	}

	private static Iterable<BlockPos> getTargets(BlockPos pos, Player player, Direction sideHit, int mode) {
		return switch (mode) {
			//TALLSHOT
			case 1 -> BlockPos.betweenClosed(pos.below(), pos.above());
			//WIDESHOT: if the axis is vertical use the player's facing direction to pick the break axis
			case 2 -> switch (sideHit.getAxis() == Axis.Y ? player.getDirection().getAxis() : sideHit.getAxis()) {
				case X -> BlockPos.betweenClosed(pos.south(), pos.north());
				case Z -> BlockPos.betweenClosed(pos.west(), pos.east());
				default -> java.util.Collections.singleton(pos);
			};
			//LONGSHOT: three blocks into the clicked face
			case 3 -> BlockPos.betweenClosed(pos, pos.relative(sideHit.getOpposite(), 2));
			default -> java.util.Collections.singleton(pos);
		};
	}

	// ---------------------------------------------------------------------------------------------
	// Vein mining
	// ---------------------------------------------------------------------------------------------

	/** Original {@code ToolHelper.tryVeinMine}. */
	public static InteractionResult tryVeinMine(Player player, ItemStack stack, BlockPos pos, Direction sideHit) {
		if (ProjectEConfig.Server.Items.disableAllRadiusMining) {
			return InteractionResult.PASS;
		}
		Level level = player.level();
		BlockState target = level.getBlockState(pos);
		if (target.getDestroySpeed(level, pos) == Block.INDESTRUCTIBLE || !stack.isCorrectToolForDrops(target)) {
			return InteractionResult.FAIL;
		}
		AABB area = getBroadDeepBox(pos, sideHit, getCharge(stack));
		List<ItemStack> drops = new ArrayList<>();
		if (harvestVein(level, player, stack, area, drops, target.getBlock(), BlockStateBase::is) > 0) {
			if (!level.isClientSide()) {
				createLootDrop(drops, level, pos);
				level.playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("destruct"), SoundSource.PLAYERS, 1.0F, 1.0F);
			}
			return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	/** Original {@code ToolHelper.mineOreVeinsInAOE}: right-clicking air mines every ore around the player. */
	public static InteractionResult mineOreVeinsInAOE(Player player, InteractionHand hand) {
		if (ProjectEConfig.Server.Items.disableAllRadiusMining) {
			return InteractionResult.PASS;
		}
		Level level = player.level();
		ItemStack stack = player.getItemInHand(hand);
		BiPredicate<BlockState, ItemStack> stateChecker =
				(state, itemStack) -> state.is(ORES) && itemStack.isCorrectToolForDrops(state);
		AABB area = player.getBoundingBox().inflate(getCharge(stack) + 3);
		List<ItemStack> drops = new ArrayList<>();
		if (harvestVein(level, player, stack, area, drops, stack, stateChecker) > 0) {
			if (!level.isClientSide()) {
				createLootDrop(drops, level, player.blockPosition());
			}
			return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	private static <DATA> boolean validState(DATA data, BiPredicate<BlockState, DATA> stateChecker, BlockState state, Level level,
			BlockPos pos, Player player) {
		return stateChecker.test(state, data) && state.getDestroySpeed(level, pos) != Block.INDESTRUCTIBLE && hasEditPermission(player, level, pos);
	}

	/** Original {@code WorldHelper.harvestVein}: a 26-neighbour BFS capped at {@link #MAX_VEIN_SIZE} blocks. */
	public static <DATA> int harvestVein(Level level, Player player, ItemStack stack, AABB area, List<ItemStack> currentDrops,
			DATA data, BiPredicate<BlockState, DATA> stateChecker) {
		record TargetInfo(BlockPos pos, BlockState state, BlockEntity blockEntity) {
		}
		int numMined = 0;
		Set<BlockPos> traversed = new HashSet<>();
		Queue<TargetInfo> frontier = new ArrayDeque<>();
		boolean clientSide = level.isClientSide();
		for (BlockPos pos : getPositionsInBox(area)) {
			BlockState state = level.getBlockState(pos);
			BlockPos immutable = pos.immutable();
			boolean isValid = validState(data, stateChecker, state, level, immutable, player)
					&& (clientSide || checkBreakPermission((ServerPlayer) player, level, immutable));
			if (isValid) {
				if (clientSide) {
					return 1;
				}
				BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(immutable) : null;
				frontier.add(new TargetInfo(immutable, state, blockEntity));
			}
			traversed.add(immutable);
		}
		while (!frontier.isEmpty()) {
			TargetInfo targetInfo = frontier.poll();
			BlockPos pos = targetInfo.pos();
			BlockState state = targetInfo.state();
			if (!net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.invoker()
					.beforeBlockBreak(level, player, pos, state, targetInfo.blockEntity())) {
				continue;
			}
			List<ItemStack> blockDrops = Block.getDrops(state, (ServerLevel) level, pos, targetInfo.blockEntity(), player, stack);
			if (level.removeBlock(pos, false)) {
				player.awardStat(net.minecraft.stats.Stats.BLOCK_MINED.get(state.getBlock()));
				net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.invoker()
						.afterBlockBreak(level, player, pos, state, targetInfo.blockEntity());
				currentDrops.addAll(blockDrops);
				if (++numMined >= MAX_VEIN_SIZE) {
					break;
				}
				for (BlockPos nextPos : positionsAround(pos, 1)) {
					nextPos = nextPos.immutable();
					if (traversed.add(nextPos)) {
						BlockState nextState = level.getBlockState(nextPos);
						if (validState(data, stateChecker, nextState, level, nextPos, player)
								&& checkBreakPermission((ServerPlayer) player, level, nextPos)) {
							BlockEntity blockEntity = nextState.hasBlockEntity() ? level.getBlockEntity(nextPos) : null;
							frontier.add(new TargetInfo(nextPos, nextState, blockEntity));
						}
					}
				}
			}
		}
		return numMined;
	}

	// ---------------------------------------------------------------------------------------------
	// Attack helpers
	// ---------------------------------------------------------------------------------------------

	/** Original {@code PEDamageTypes.BYPASS_ARMOR_PLAYER_ATTACK}: armour-bypassing player damage. */
	public static DamageSource bypassArmorPlayerAttack(LivingEntity source) {
		Level level = source.level();
		var holder = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE)
				.getOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE,
						Identifier.fromNamespaceAndPath("projecte", "player_attack")));
		return new DamageSource(holder, source);
	}

	/** Original {@code ToolHelper.attackWithCharge}: charged hits are armour piercing and gain {@code +charge} damage. */
	public static void attackWithCharge(ItemStack stack, LivingEntity damaged, LivingEntity damager, float baseDmg) {
		if (!(damager instanceof Player player) || damager.level().isClientSide()) {
			return;
		}
		DamageSource source;
		int charge = getCharge(stack);
		float totalDmg = baseDmg;
		if (charge > 0) {
			source = bypassArmorPlayerAttack(player);
			totalDmg += charge;
		} else {
			source = damager.damageSources().playerAttack(player);
		}
		damaged.hurtServer((ServerLevel) damager.level(), source, totalDmg);
	}

	/** Original {@code ToolHelper.attackAOE}: the charge only scales the radius, never the damage. */
	public static void attackAOE(ItemStack stack, Player player, boolean slayAll, float damage, long emcCost, InteractionHand hand) {
		Level level = player.level();
		if (level.isClientSide()) {
			return;
		}
		int charge = getCharge(stack);
		List<Entity> toAttack = level.getEntities(player, player.getBoundingBox().inflate(2.5F * charge), slayAll ? SLAY_ALL : SLAY_MOB);
		DamageSource source = bypassArmorPlayerAttack(player);
		boolean hasAction = false;
		for (Entity entity : toAttack) {
			entity.hurtServer((ServerLevel) level, source, damage);
			hasAction = true;
		}
		if (hasAction) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("charge"), SoundSource.PLAYERS, 1.0F, 1.0F);
			player.swing(hand, true);
		}
	}

	/** Original {@code ToolHelper.shearEntityAOE}: drops are doubled, and every entity has a 1% chance to spawn a baby duplicate. */
	public static InteractionResult shearEntityAOE(Player player, InteractionHand hand, long emcCost) {
		Level level = player.level();
		ItemStack stack = player.getItemInHand(hand);
		int offset = (int) Math.pow(2, 2 + getCharge(stack));
		List<Entity> list = level.getEntitiesOfClass(Entity.class, player.getBoundingBox().inflate(offset, offset / 2.0, offset), SHEARABLE);
		boolean hasAction = false;
		List<ItemStack> drops = new ArrayList<>();
		for (Entity entity : list) {
			if (!(entity instanceof LivingEntity living)) {
				continue;
			}
			if (level.isClientSide()) {
				if (living instanceof Shearable shearable && shearable.readyForShearing()) {
					return InteractionResult.SUCCESS;
				}
				continue;
			}
			if (shearOnce(living, (ServerLevel) level, stack, drops)) {
				entity.gameEvent(GameEvent.SHEAR, player);
				hasAction = true;
			}
			if (Math.random() < 0.01) {
				Entity clone = entity.getType().create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
				if (clone != null) {
					clone.setPos(entity.getX(), entity.getY(), entity.getZ());
					if (clone instanceof Mob mob) {
						mob.finalizeSpawn((ServerLevel) level, ((ServerLevel) level).getCurrentDifficultyAt(entity.blockPosition()),
								net.minecraft.world.entity.EntitySpawnReason.EVENT, null);
					}
					if (clone instanceof Sheep sheepClone) {
						sheepClone.setColor(DyeColor.byId(level.random.nextInt(16)));
					}
					if (clone instanceof net.minecraft.world.entity.AgeableMob ageable) {
						ageable.setAge(net.minecraft.world.entity.AgeableMob.BABY_START_AGE);
					}
					level.addFreshEntity(clone);
				}
			}
		}
		if (hasAction) {
			//Every sheared entity drops its loot twice (the original adds the same list twice)
			int size = drops.size();
			for (int i = 0; i < size; i++) {
				drops.add(drops.get(i).copy());
			}
			createLootDrop(drops, level, player.position());
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	/**
	 * Shears a single entity once, collecting its loot instead of spawning it. Mirrors the original
	 * {@code IShearable#onSheared}: the sound is played, sheep get their sheared flag, mooshrooms convert to cows.
	 *
	 * @return {@code true} when the entity was actually sheared
	 */
	public static boolean shearOnce(LivingEntity entity, ServerLevel level, ItemStack stack, List<ItemStack> drops) {
		if (entity instanceof Sheep sheep) {
			if (!sheep.readyForShearing()) {
				return false;
			}
			level.playSound(null, sheep, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
			collectFromShearingTable(sheep, level, BuiltInLootTables.SHEAR_SHEEP, stack, drops);
			sheep.setSheared(true);
			return true;
		}
		if (entity instanceof MushroomCow mooshroom) {
			if (!mooshroom.readyForShearing()) {
				return false;
			}
			level.playSound(null, mooshroom, SoundEvents.MOOSHROOM_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
			ResourceKey<LootTable> table = switch (mooshroom.getVariant()) {
				case RED -> BuiltInLootTables.SHEAR_RED_MOOSHROOM;
				case BROWN -> BuiltInLootTables.SHEAR_BROWN_MOOSHROOM;
				default -> BuiltInLootTables.SHEAR_MOOSHROOM;
			};
			collectFromShearingTable(mooshroom, level, table, stack, drops);
			mooshroom.convertTo(net.minecraft.world.entity.EntityType.COW,
					net.minecraft.world.entity.ConversionParams.single(mooshroom, false, false), mob -> {
					});
			return true;
		}
		if (entity instanceof Shearable shearable && shearable.readyForShearing()) {
			// Fabric Shearable#shear spawns its own loot. Capture the newly spawned ItemEntities around the
			// entity and double their stacks, matching the original "add the onSheared list twice" rule.
			java.util.Set<net.minecraft.world.entity.item.ItemEntity> before =
					new java.util.HashSet<>(level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
							entity.getBoundingBox().inflate(8.0D)));
			shearable.shear(level, SoundSource.PLAYERS, stack);
			for (net.minecraft.world.entity.item.ItemEntity item : level.getEntitiesOfClass(
					net.minecraft.world.entity.item.ItemEntity.class, entity.getBoundingBox().inflate(8.0D))) {
				if (!before.contains(item)) {
					ItemStack drop = item.getItem();
					if (!drop.isEmpty()) {
						item.setItem(drop.copyWithCount(Math.min(drop.getMaxStackSize(), drop.getCount() * 2)));
					}
				}
			}
			return true;
		}
		return false;
	}

	@SuppressWarnings("unchecked")
	private static void collectFromShearingTable(LivingEntity entity, ServerLevel level, ResourceKey<LootTable> table, ItemStack stack,
			List<ItemStack> drops) {
		if (DROP_FROM_SHEARING == null) {
			return;
		}
		try {
			DROP_FROM_SHEARING.invoke(entity, level, table, stack, (BiConsumer<ServerLevel, ItemStack>) (lvl, drop) -> drops.add(drop));
		} catch (ReflectiveOperationException exception) {
			PE211.LOGGER.warn("ProjectE failed to read the shearing loot table for {}", entity, exception);
		}
	}

	// ---------------------------------------------------------------------------------------------
	// Item attribute / tool rule helpers
	// ---------------------------------------------------------------------------------------------

	/**
	 * Original {@code PESword} Tool component: {@code deniesDrops(incorrect)}, {@code minesAndDrops(PE_SWORD tag, material speed)}
	 * and {@code overrideSpeed(SWORD_EFFICIENT, 1.5)}. Vanilla's {@code Properties#sword} already adds the
	 * {@code SWORD_INSTANTLY_MINES} rule, so the whole component is replaced to match the original exactly.
	 */
	public static Tool peSwordTool(float materialSpeed, TagKey<Block> incorrectTag) {
		HolderSet<Block> incorrect = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK).getOrThrow(incorrectTag);
		HolderSet<Block> cobweb = HolderSet.direct(net.minecraft.world.level.block.Blocks.COBWEB.builtInRegistryHolder());
		HolderSet<Block> swordEfficient = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK)
				.getOrThrow(BlockTags.SWORD_EFFICIENT);
		return new Tool(List.of(
				Tool.Rule.deniesDrops(incorrect),
				Tool.Rule.minesAndDrops(cobweb, materialSpeed),
				Tool.Rule.overrideSpeed(swordEfficient, 1.5F)
		), 1.0F, 2, true);
	}

	/**
	 * Original {@code PEShears} Tool component: cobweb mined at the matter speed, leaves 15, wool 5, vines 2.
	 */
	public static Tool peShearsTool(float materialSpeed, TagKey<Block> incorrectTag) {
		HolderSet<Block> incorrect = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK).getOrThrow(incorrectTag);
		HolderSet<Block> cobweb = HolderSet.direct(net.minecraft.world.level.block.Blocks.COBWEB.builtInRegistryHolder());
		HolderSet<Block> leaves = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK).getOrThrow(BlockTags.LEAVES);
		HolderSet<Block> wool = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK).getOrThrow(BlockTags.WOOL);
		HolderSet<Block> vines = HolderSet.direct(
				net.minecraft.world.level.block.Blocks.VINE.builtInRegistryHolder(),
				net.minecraft.world.level.block.Blocks.GLOW_LICHEN.builtInRegistryHolder());
		return new Tool(List.of(
				Tool.Rule.deniesDrops(incorrect),
				Tool.Rule.minesAndDrops(cobweb, materialSpeed),
				Tool.Rule.overrideSpeed(leaves, 15.0F),
				Tool.Rule.overrideSpeed(wool, 5.0F),
				Tool.Rule.overrideSpeed(vines, 2.0F)
		), 1.0F, 1, true);
	}

	/**
	 * Original {@code PETool} Tool component (used by hammer / morning star / katar): {@code deniesDrops(incorrect)} plus
	 * {@code minesAndDrops(the tool's own tag, material speed)}.
	 */
	public static Tool matterTool(TagKey<Block> blocks, float materialSpeed, TagKey<Block> incorrectTag) {
		HolderSet<Block> incorrect = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK).getOrThrow(incorrectTag);
		HolderSet<Block> mineable = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK).getOrThrow(blocks);
		return new Tool(List.of(
				Tool.Rule.deniesDrops(incorrect),
				Tool.Rule.minesAndDrops(mineable, materialSpeed)
		), 1.0F, 1, true);
	}

	public interface RayTracePointer {

		BlockHitResult rayTrace(Level level, Player player, ClipContext.Fluid fluidMode);
	}
}
