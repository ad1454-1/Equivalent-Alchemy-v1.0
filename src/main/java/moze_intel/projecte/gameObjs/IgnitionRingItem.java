package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Ignition ring, following the original {@code Ignition}: G toggles it; while active it places fire blocks in an
 * 8x5x8 box (1/128 chance per position per tick) and burns 0.32 EMC/tick; while inactive it extinguishes fire within
 * one block. Right-clicking a block lights it, exactly like {@code WorldHelper.igniteBlock}.
 */
public class IgnitionRingItem extends Item implements AccessoryTickItem {

	public static final long MIN_EMC = 64L;

	public IgnitionRingItem(Properties properties) {
		super(properties);
	}

	/** Original {@code PEToggleItem#changeMode}: G key, sound only, no right-click toggle. */
	public static boolean toggle(ServerPlayer player, ItemStack stack) {
		boolean active = !stack.getOrDefault(PEDataComponents.ACTIVE, false);
		stack.set(PEDataComponents.ACTIVE, active);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				PESounds.get(active ? "heal" : "uncharge"), SoundSource.PLAYERS, 1.0F, 1.0F);
		return true;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!(context.getPlayer() instanceof ServerPlayer player)) {
			return InteractionResult.FAIL;
		}
		return igniteBlock(player, context.getClickedPos(), context.getClickedFace(), context.getItemInHand());
	}

	/** Original {@code WorldHelper.igniteBlock}: fire at the clicked position, or ignite the block itself. */
	public static InteractionResult igniteBlock(ServerPlayer player, BlockPos pos, Direction face, ItemStack stack) {
		Level level = player.level();
		if (!ToolHelper.hasBreakPermission(player, level, pos)) {
			return InteractionResult.FAIL;
		}
		if (BaseFireBlock.canBePlacedAt(level, pos, face)) {
			level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
			level.playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("power"),
					SoundSource.PLAYERS, 1.0F, 1.0F);
			return InteractionResult.SUCCESS;
		}
		BlockState state = level.getBlockState(pos);
		if (state.getBlock() instanceof TntBlock) {
			level.removeBlock(pos, false);
			level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 4.0F,
					Level.ExplosionInteraction.TNT);
			return InteractionResult.SUCCESS;
		}
		// Blocks such as logs cannot be replaced by fire; put the fire on the clicked face instead.
		BlockPos firePos = pos.relative(face);
		if (level.isEmptyBlock(firePos) && BaseFireBlock.canBePlacedAt(level, firePos, face)) {
			level.setBlockAndUpdate(firePos, BaseFireBlock.getState(level, firePos));
			level.playSound(null, player.getX(), player.getY(), player.getZ(), PESounds.get("power"),
					SoundSource.PLAYERS, 1.0F, 1.0F);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (!(entity instanceof ServerPlayer player) || !AccessoryAbilities.isInActiveSlot(player, stack)) {
			return;
		}
		tickCarried(player, stack);
	}

	@Override
	public void onAccessoryTick(ServerPlayer player, ItemStack stack) {
		tickCarried(player, stack);
	}

	private static void tickCarried(ServerPlayer player, ItemStack stack) {
		if (stack.getOrDefault(PEDataComponents.ACTIVE, false)) {
			if (!EmcFuel.canPaySubUnit(player, stack, MIN_EMC)) {
				stack.set(PEDataComponents.ACTIVE, false);
				return;
			}
			igniteNearby(player);
			EmcFuel.consumeFractional(player, stack, 0.32D);
		} else {
			extinguishNearby(player);
		}
	}

	/** Original pedestal behaviour: every mob in the bounds takes 3 fire damage and burns for 8 seconds. */
	public static int pedestalEffect(ServerLevel level, AABB bounds) {
		int hit = 0;
		var fire = level.damageSources().inFire();
		for (net.minecraft.world.entity.Mob mob : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, bounds)) {
			mob.hurt(fire, 3.0F);
			mob.igniteForSeconds(8.0F);
			hit++;
		}
		return hit;
	}

	/** Original {@code WorldHelper.igniteNearby}: 1/128 of the air blocks in an 8x5x8 box become fire. */
	public static int igniteNearby(ServerPlayer player) {
		Level level = player.level();
		int placed = 0;
		AABB box = player.getBoundingBox().inflate(8.0D, 5.0D, 8.0D);
		for (BlockPos cursor : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
				BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
			if (level.random.nextInt(128) != 0 || !level.isEmptyBlock(cursor)) {
				continue;
			}
			level.setBlockAndUpdate(cursor.immutable(), Blocks.FIRE.defaultBlockState());
			placed++;
		}
		return placed;
	}

	/** Original {@code WorldHelper.extinguishNearby}: removes fire within one block of the player. */
	public static int extinguishNearby(ServerPlayer player) {
		Level level = player.level();
		int removed = 0;
		AABB box = player.getBoundingBox().inflate(1.0D);
		for (BlockPos cursor : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
				BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
			if (level.getBlockState(cursor).is(Blocks.FIRE)) {
				level.removeBlock(cursor.immutable(), false);
				removed++;
			}
		}
		return removed;
	}
}
