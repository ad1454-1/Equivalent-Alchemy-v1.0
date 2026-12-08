package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Destruction catalyst: 5x5x5 area destruction (the original is more controlled; this is the core behaviour).
 */
public class DestructionCatalystItem extends Item {

	public DestructionCatalystItem(Properties properties) {
		super(properties);
	}


	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() instanceof ServerPlayer player) {
			int charge = context.getItemInHand().getOrDefault(PEDataComponents.CHARGE, 0);
			int depth = Math.max(0, depthForCharge(charge) - 1);
			return destroy(player, context.getClickedPos(), context.getClickedFace(), depth,
					context.getItemInHand()) > 0 ? InteractionResult.SUCCESS : InteractionResult.PASS;
		}
		return InteractionResult.SUCCESS;
	}

	/** Original {@code WorldHelper.getDeepBox}: 3x3 cross section perpendicular to {@code face}, {@code depth + 1} layers deep. */
	public static int destroy(ServerPlayer player, BlockPos pos, net.minecraft.core.Direction face, int depth, ItemStack catalyst) {
		int broken = 0;
		java.util.List<ItemStack> drops = new java.util.ArrayList<>();
		for (int layer = 0; layer <= depth; layer++) {
			// Original WorldHelper.getDeepBox expands towards -direction: the box goes *into* the clicked block.
			BlockPos center = pos.relative(face.getOpposite(), layer);
			for (int a = -1; a <= 1; a++) {
				for (int b = -1; b <= 1; b++) {
					BlockPos target = switch (face.getAxis()) {
						case X -> center.offset(0, a, b);
						case Y -> center.offset(a, 0, b);
						default -> center.offset(a, b, 0);
					};
					if (breakOne(player, target, catalyst, drops)) {
						broken++;
					}
				}
			}
		}
		if (broken > 0) {
			ToolHelper.createLootDrop(drops, player.level(), pos);
			PESounds.play(player.level(), pos, "destruct", 1.0F, 1.0F);
		}
		return broken;
	}

	private static boolean breakOne(ServerPlayer player, BlockPos target, ItemStack catalyst, java.util.List<ItemStack> drops) {
		net.minecraft.world.level.block.state.BlockState state = player.level().getBlockState(target);
		if (state.isAir()) {
			return false;
		}
		float hardness = state.getDestroySpeed(player.level(), target);
		if (hardness < 0.0F || hardness >= 50.0F) {
			return false;
		}
		if (!ToolHelper.hasBreakPermission(player, player.level(), target)) {
			return false;
		}
		if (catalyst != null && !payEmc(player, catalyst)) {
			return false;
		}
		drops.addAll(net.minecraft.world.level.block.Block.getDrops(state,
				(net.minecraft.server.level.ServerLevel) player.level(), target,
				player.level().getBlockEntity(target), player, catalyst));
		player.level().removeBlock(target, false);
		return true;
	}

	/** Original charges 8 EMC per block from the catalyst's own buffer, then inventory fuel/Klein stars. */
	private static boolean payEmc(ServerPlayer player, ItemStack catalyst) {
		return EmcFuel.consume(player, catalyst, 8L);
	}

	public static int destroy(ServerPlayer player, BlockPos pos) {
		return destroy(player, pos, 2);
	}

	/** Original depth: charge 0 gives 1 row, otherwise {@code 2^(1+charge)} rows. */
	protected int depthForCharge(int charge) {
		return charge <= 0 ? 1 : (int) Math.pow(2, 1 + charge);
	}

	/** Original {@code DestructionCatalyst.getNumCharges}: 3. */
	public int numCharges() {
		return 3;
	}

	/**
	 * Breaks the cube around the clicked block, charging 9 EMC per block from the catalyst itself and
	 * skipping unbreakable or very hard blocks (hardness {@code >= 50}).
	 */
	public static int destroy(ServerPlayer player, BlockPos pos, int radius, ItemStack catalyst) {
		int broken = 0;
		java.util.List<ItemStack> drops = new java.util.ArrayList<>();
		for (BlockPos cursor : BlockPos.betweenClosed(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))) {
			BlockPos target = cursor.immutable();
			net.minecraft.world.level.block.state.BlockState state = player.level().getBlockState(target);
			if (state.isAir()) {
				continue;
			}
			float hardness = state.getDestroySpeed(player.level(), target);
			if (hardness < 0.0F || hardness >= 50.0F) {
				continue;
			}
			if (!ToolHelper.hasBreakPermission(player, player.level(), target)) {
				continue;
			}
			if (catalyst != null && !EmcFuel.consume(player, catalyst, 8L)) {
				break;
			}
			drops.addAll(net.minecraft.world.level.block.Block.getDrops(state,
					(net.minecraft.server.level.ServerLevel) player.level(), target,
					player.level().getBlockEntity(target), player, catalyst));
			player.level().removeBlock(target, false);
			broken++;
		}
		if (broken > 0) {
			ToolHelper.createLootDrop(drops, player.level(), pos);
			PESounds.play(player.level(), pos, "destruct", 1.0F, 1.0F);
		}
		return broken;
	}

	public static int destroy(ServerPlayer player, BlockPos pos, int radius) {
		return destroy(player, pos, radius, null);
	}
}
