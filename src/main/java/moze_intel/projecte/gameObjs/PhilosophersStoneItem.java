package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.List;
import moze_intel.projecte.EmcStore;
import moze_intel.projecte.EmcValues;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Philosopher's stone: right click a block to transmute an area (cube or panel, radius grows with charge); sneak + right click transmutes only the clicked block.
 * The EMC difference between the source and target blocks is charged to the player. Right click air toggles cube/panel mode.
 */
public class PhilosophersStoneItem extends Item {

	public PhilosophersStoneItem(Properties properties) {
		super(properties);
	}


	/**
	 * Original {@code PhilosophersStone#onItemUseFirst}: invoked before the block's own right-click handler, so chests,
	 * signs and doors can still be transmuted. Fabric's {@code UseBlockCallback} is injected at the head of
	 * {@code ServerPlayerInteractionManager#interactBlock}, which is the exact equivalent hook.
	 */
	public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(stack.getItem() instanceof PhilosophersStoneItem)) {
			return InteractionResult.PASS;
		}
		boolean alt = player.isSecondaryUseActive();
		BlockPos pos = hit.getBlockPos();
		net.minecraft.core.Direction face = hit.getDirection();
		if (alt) {
			BlockHitResult fluidHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
			if (fluidHit.getType() == HitResult.Type.BLOCK && !fluidHit.getBlockPos().equals(pos)) {
				pos = fluidHit.getBlockPos();
				face = fluidHit.getDirection();
			}
		}
		if (WorldTransmutations.target(level.getBlockState(pos).getBlock(), alt) == null) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.PASS;
		}
		int mode = stack.getOrDefault(PEDataComponents.MODE, 0);
		int charge = stack.getOrDefault(PEDataComponents.CHARGE, 0);
		int changed = transmuteArea(serverPlayer, pos, mode == 1, charge, mode == 2, face, alt);
		return changed > 0 ? InteractionResult.SUCCESS : InteractionResult.PASS;
	}

	/** Original C-key ({@code doExtraFunction}) opens a portable crafting menu that stays valid while moving. */
	public static void openCrafting(ServerPlayer player) {
		ItemStack held = player.getMainHandItem();
		player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new CraftingMenu(id, inventory,
				ContainerLevelAccess.create(player.level(), player.blockPosition())) {
			@Override
			public boolean stillValid(Player p) {
				return true;
			}
		}, held.getHoverName()));
	}

	/** Original {@code PhilosophersStone} has no right-click entity action; the randomizer is the R-key projectile. */
	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		return InteractionResult.PASS;
	}

	public static boolean transmuteEntity(ServerPlayer player, LivingEntity target) {
		EntityType<?> next = EntityRandomizer.pick(target.getType(), player.level().getRandom());
		if (next == null) {
			return false;
		}
		Entity created = next.create(player.level(), EntitySpawnReason.TRIGGERED);
		if (created == null) {
			return false;
		}
		created.snapTo(target.getX(), target.getY(), target.getZ(), target.getYRot(), target.getXRot());
		target.discard();
		player.level().addFreshEntity(created);
		return true;
	}

	public static boolean transmute(ServerPlayer player, BlockPos pos) {
		return transmute(player, pos, false);
	}

	public static boolean transmute(ServerPlayer player, BlockPos pos, boolean alt) {
		Level level = player.level();
		BlockState state = level.getBlockState(pos);
		Block target = WorldTransmutations.target(state.getBlock(), alt);
		if (target == null) {
			return false;
		}
		if (!ToolHelper.hasBreakPermission(player, level, pos)) {
			return false;
		}
		// Original world transmutation is free of charge.
		level.setBlockAndUpdate(pos, target.defaultBlockState());
		PESounds.play(level, pos, "transmute", 1.0F, 1.0F);
		return true;
	}

	public static int transmuteArea(ServerPlayer player, BlockPos center) {
		return transmuteArea(player, center, false, 1);
	}

	public static int transmuteArea(ServerPlayer player, BlockPos center, boolean panel, int radius) {
		return transmuteArea(player, center, panel, radius, false);
	}

	/** {@code line} restricts the area to one horizontal row along the player's facing, like the original LINE mode. */
	public static int transmuteArea(ServerPlayer player, BlockPos center, boolean panel, int radius, boolean line) {
		return transmuteArea(player, center, panel, radius, line, net.minecraft.core.Direction.UP);
	}

	/**
	 * Original PANEL mode flattens along the axis of the clicked face (sideHit), while CUBE ignores the face.
	 */
	public static int transmuteArea(ServerPlayer player, BlockPos center, boolean panel, int radius, boolean line,
			net.minecraft.core.Direction face) {
		return transmuteArea(player, center, panel, radius, line, face, false);
	}

	public static int transmuteArea(ServerPlayer player, BlockPos center, boolean panel, int radius, boolean line,
			net.minecraft.core.Direction face, boolean alt) {
		Level level = player.level();
		net.minecraft.core.Direction.Axis lineAxis = line ? player.getDirection().getAxis() : null;
		net.minecraft.core.Direction.Axis panelAxis = panel && face != null ? face.getAxis() : null;
		List<BlockPos> positions = new ArrayList<>();
		List<BlockState> targets = new ArrayList<>();
		for (BlockPos cursor : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
			BlockPos pos = cursor.immutable();
			if (panelAxis != null) {
				int pdx = pos.getX() - center.getX();
				int pdy = pos.getY() - center.getY();
				int pdz = pos.getZ() - center.getZ();
				int along = switch (panelAxis) {
					case X -> pdx;
					case Y -> pdy;
					default -> pdz;
				};
				if (along != 0) {
					continue;
				}
			}
			if (lineAxis != null) {
				int ddx = pos.getX() - center.getX();
				int ddy = pos.getY() - center.getY();
				int ddz = pos.getZ() - center.getZ();
				if (ddy != 0 || (lineAxis == net.minecraft.core.Direction.Axis.X ? ddz != 0 : ddx != 0)) {
					continue;
				}
			}
			BlockState state = level.getBlockState(pos);
			Block target = WorldTransmutations.target(state.getBlock(), alt);
			if (target == null || !ToolHelper.hasBreakPermission(player, level, pos)) {
				continue;
			}
			positions.add(pos);
			targets.add(target.withPropertiesOf(state));
		}
		if (positions.isEmpty()) {
			return 0;
		}
		for (int i = 0; i < positions.size(); i++) {
			level.setBlockAndUpdate(positions.get(i), targets.get(i));
		}
		player.displayClientMessage(Component.literal("已转化 " + positions.size() + " blocks"), true);
		PESounds.play(level, center, "transmute", 1.0F, 1.0F);
		return positions.size();
	}
}
