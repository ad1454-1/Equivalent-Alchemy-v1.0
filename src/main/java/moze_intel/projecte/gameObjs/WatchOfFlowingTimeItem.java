package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.NyliumBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/**
 * Watch of flowing time, ported from the original {@code TimeWatch}. It has two independent controls:
 * a day/night direction (OFF / FAST_FORWARD / REWIND) and an ACTIVE flag that speeds up the area around the player.
 * Only ACTIVE consumes EMC and accelerates blocks/block entities/random ticks; the day/night mode alone does not.
 */
public class WatchOfFlowingTimeItem extends Item {

	private static final TagKey<Block> BLACKLIST_TIME_WATCH_BLOCK = TagKey.create(
			Registries.BLOCK, Identifier.fromNamespaceAndPath("projecte", "blacklist/time_watch"));
	private static final TagKey<BlockEntityType<?>> BLACKLIST_TIME_WATCH_BLOCK_ENTITY = TagKey.create(
			Registries.BLOCK_ENTITY_TYPE, Identifier.fromNamespaceAndPath("projecte", "blacklist/time_watch"));

	public WatchOfFlowingTimeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!moze_intel.projecte.config.ProjectEConfig.Server.Items.enableTimeWatch) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide() && player instanceof ServerPlayer) {
			ItemStack stack = player.getItemInHand(hand);
			int mode = (stack.getOrDefault(PEDataComponents.MODE, 0) + 1) % 3;
			stack.set(PEDataComponents.MODE, mode);
			player.displayClientMessage(Component.literal("怀表模式: " + modeLabel(mode)), true);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		super.inventoryTick(stack, level, entity, slot);
		if (!moze_intel.projecte.config.ProjectEConfig.Server.Items.enableTimeWatch) {
			return;
		}
		if (!(entity instanceof ServerPlayer player) || !isHotbarOrOffhand(player, stack, slot)) {
			return;
		}
		int mode = stack.getOrDefault(PEDataComponents.MODE, 0);
		// Day/night control only exists in the overworld; the nether/end have no visible day cycle.
		if (mode != 0 && level.dimension() == Level.OVERWORLD
				&& level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME)) {
			long scaledCharge = 4L * (stack.getOrDefault(PEDataComponents.CHARGE, 0) + 1);
			long now = level.getDayTime();
			if (mode == 2) {
				// Vanilla adds +1 to dayTime every tick, so subtract scaledCharge + 2 to make the net speed
				// -5 / -9 / -13, the exact opposite of the +5 / +9 / +13 forward speeds.
				level.setDayTime(Math.max(now - scaledCharge - 2L, 0L));
			} else {
				level.setDayTime(now > Long.MAX_VALUE - scaledCharge ? Long.MAX_VALUE : now + scaledCharge);
			}
		}
		// Important: the original only accelerates while ACTIVE. Merely selecting FAST/REWIND only changes time.
		if (!stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			return;
		}
		int charge = stack.getOrDefault(PEDataComponents.CHARGE, 0);
		if (!EmcFuel.consumeFractional(player, stack, (charge + 2) / 2.0D)) {
			// Original keeps ACTIVE on and retries next tick instead of switching itself off.
			return;
		}
		accelerate(player, charge);
	}

	private static boolean isHotbarOrOffhand(ServerPlayer player, ItemStack stack, EquipmentSlot slot) {
		if (slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) {
			return true;
		}
		for (int i = 0; i < net.minecraft.world.entity.player.Inventory.getSelectionSize(); i++) {
			if (player.getInventory().getItem(i) == stack) {
				return true;
			}
		}
		return player.getOffhandItem() == stack;
	}

	private static String modeLabel(int mode) {
		return switch (mode) {
			case 1 -> "加速时间流逝";
			case 2 -> "加速时间倒流";
			default -> "关闭";
		};
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display,
			java.util.function.Consumer<Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
		super.appendHoverText(stack, context, display, tooltip, flag);
		tooltip.accept(Component.translatable("tooltip.projecte.time_watch.2"));
		tooltip.accept(Component.literal("怀表模式: " + modeLabel(stack.getOrDefault(PEDataComponents.MODE, 0))));
	}

	/** Original pedestal behaviour: the pedestal uses the same block-entity + random-tick acceleration as the held watch. */
	public static int pedestalEffect(ServerLevel level, AABB bounds, int bonusTicks, double mobSlowdown) {
		int ticked = speedUpBlocks(level, bounds, bonusTicks);
		slowMobs(level, bounds, mobSlowdown);
		return ticked;
	}

	public static int accelerate(ServerPlayer player, int charge) {
		int bonusTicks = charge <= 0 ? 8 : charge == 1 ? 12 : 16;
		double mobSlowdown = charge <= 0 ? 0.25D : charge == 1 ? 0.16D : 0.12D;
		AABB bounds = player.getBoundingBox().inflate(8.0D);
		int ticked = speedUpBlocks((ServerLevel) player.level(), bounds, bonusTicks);
		slowMobs((ServerLevel) player.level(), bounds, mobSlowdown);
		return ticked;
	}

	/** Legacy entry point used by the accessory/pedestal code. */
	public static int accelerate(ServerPlayer player) {
		return accelerate(player, 0);
	}

	/** Original {@code speedUpBlocks}: extra ticks for block entities plus random ticks inside the bounds. */
	private static int speedUpBlocks(ServerLevel level, AABB bounds, int bonusTicks) {
		if (bonusTicks <= 0) {
			return 0;
		}
		int ticked = speedUpBlockEntities(level, bounds, bonusTicks);
		ticked += speedUpRandomTicks(level, bounds, bonusTicks);
		return ticked;
	}

	/**
	 * Original {@code speedUpBlockEntities}: every block entity inside the bounds gets {@code bonusTicks} extra
	 * ticker calls, except the {@code projecte:blacklist/time_watch} block-entity type.
	 */
	private static int speedUpBlockEntities(ServerLevel level, AABB bounds, int bonusTicks) {
		int ticked = 0;
		for (BlockPos cursor : BlockPos.betweenClosed(
				BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
				BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ))) {
			BlockPos pos = cursor.immutable();
			BlockEntity blockEntity = level.getBlockEntity(pos);
			if (blockEntity == null || blockEntity.isRemoved()
					|| blockEntity.getType().builtInRegistryHolder().is(BLACKLIST_TIME_WATCH_BLOCK_ENTITY)) {
				continue;
			}
			BlockState state = level.getBlockState(pos);
			if (!(state.getBlock() instanceof EntityBlock entityBlock)) {
				continue;
			}
			@SuppressWarnings("unchecked")
			BlockEntityTicker<BlockEntity> ticker = (BlockEntityTicker<BlockEntity>) entityBlock.getTicker(
					level, state, (BlockEntityType<BlockEntity>) blockEntity.getType());
			if (ticker == null) {
				continue;
			}
			for (int i = 0; i < bonusTicks; i++) {
				ticker.tick(level, pos, state, blockEntity);
			}
			ticked++;
		}
		return ticked;
	}

	/** Original {@code speedUpRandomTicks}: crops are excluded (Harvest Goddess owns them), as are fluids and blacklisted blocks. */
	private static int speedUpRandomTicks(ServerLevel level, AABB bounds, int bonusTicks) {
		int ticked = 0;
		for (BlockPos cursor : BlockPos.betweenClosed(
				BlockPos.containing(bounds.minX, bounds.minY, bounds.minZ),
				BlockPos.containing(bounds.maxX, bounds.maxY, bounds.maxZ))) {
			BlockPos pos = cursor.immutable();
			BlockState state = level.getBlockState(pos);
			if (!state.isRandomlyTicking() || state.is(BLACKLIST_TIME_WATCH_BLOCK) || isCrop(state)) {
				continue;
			}
			FluidState fluid = state.getFluidState();
			if (!fluid.isEmpty() && !fluid.isSource()) {
				continue;
			}
			for (int i = 0; i < bonusTicks; i++) {
				state.randomTick(level, pos, level.random);
			}
			ticked++;
		}
		return ticked;
	}

	/** Mirrors {@code WorldHelper.isCrop}: bonemealable plants, except blocks that bonemeal a different block. */
	private static boolean isCrop(BlockState state) {
		Block block = state.getBlock();
		if (block instanceof BonemealableBlock) {
			return !(block instanceof GrassBlock || block instanceof NyliumBlock);
		}
		return false;
	}

	private static void slowMobs(ServerLevel level, AABB bounds, double mobSlowdown) {
		if (mobSlowdown >= 1.0D) {
			return;
		}
		List<Mob> mobs = new ArrayList<>(level.getEntitiesOfClass(Mob.class, bounds));
		for (Mob mob : mobs) {
			mob.setDeltaMovement(mob.getDeltaMovement().multiply(mobSlowdown, 1.0D, mobSlowdown));
		}
	}
}
