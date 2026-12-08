package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import moze_intel.projecte.EmcValues;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Divining rod: right-click a block and scan a 3x3 column going into the clicked face.
 * LOW/MEDIUM/HIGH use depths 3/16/64 (36/153/585 blocks), exactly like the original
 * {@code WorldHelper.getDeepBox(clickedPos, face, mode.range)}.
 */
public class DiviningRodItem extends Item {

	private final int maxModes;

	public DiviningRodItem(Properties properties, int maxModes) {
		super(properties);
		this.maxModes = maxModes;
	}

	/** LOW has two modes, MEDIUM/HIGH have all three; never expose the nonexistent fourth mode. */
	public int modeCap() {
		return Math.min(this.maxModes + 1, 3);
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
		ItemStack stack = context.getItemInHand();
		int mode = Math.min(stack.getOrDefault(PEDataComponents.MODE, 0), modeCap() - 1);
		long totalEmc = 0L;
		int numBlocks = 0;
		List<Long> distinct = new ArrayList<>();
		for (BlockPos pos : positions(player, context.getClickedPos(), context.getClickedFace(), mode)) {
			BlockState state = level.getBlockState(pos);
			if (state.isAir()) {
				continue;
			}
			List<ItemStack> drops = Block.getDrops(state, (ServerLevel) level, pos,
					level.getBlockEntity(pos), player, stack);
			if (drops.isEmpty()) {
				continue;
			}
			long value = EmcValues.value(drops.getFirst().getItem());
			if (value == 0L) {
				value = EmcValues.value(state.getBlock().asItem());
			}
			numBlocks++;
			totalEmc += value;
			if (value != 0L && !distinct.contains(value)) {
				distinct.add(value);
			}
		}
		if (numBlocks == 0) {
			return InteractionResult.FAIL;
		}
		player.sendSystemMessage(Component.translatable("divining_rod.projecte.avg_emc", numBlocks,
				totalEmc / numBlocks));
		if (this == moze_intel.projecte.PE211.DIVINING_ROD_2 || this == moze_intel.projecte.PE211.DIVINING_ROD_3) {
			distinct.sort(Comparator.reverseOrder());
			player.sendSystemMessage(Component.translatable("divining_rod.projecte.second_max",
					valueOrOne(distinct, 0)));
			if (this == moze_intel.projecte.PE211.DIVINING_ROD_3) {
				player.sendSystemMessage(Component.translatable("divining_rod.projecte.second_max",
						valueOrOne(distinct, 1)));
				player.sendSystemMessage(Component.translatable("divining_rod.projecte.third_max",
						valueOrOne(distinct, 2)));
			}
		}
		return InteractionResult.CONSUME;
	}

	private static long valueOrOne(List<Long> values, int index) {
		return index < values.size() ? values.get(index) : 1L;
	}

	private static int depthForMode(int mode) {
		return switch (mode) {
			case 0 -> 3;
			case 1 -> 16;
			default -> 64;
		};
	}

	/** The clicked 3x3 deep box, not a cube centered on the player. */
	public static List<BlockPos> positions(ServerPlayer player, BlockPos clicked, Direction face, int mode) {
		int depth = depthForMode(Math.max(0, Math.min(mode, 2)));
		List<BlockPos> positions = new ArrayList<>();
		for (BlockPos pos : ToolHelper.getPositionsInBox(ToolHelper.getBroadDeepBox(clicked, face, 1, depth))) {
			positions.add(pos.immutable());
		}
		return positions;
	}

	/** Number of non-air blocks in the clicked deep box; used by the selftest and by the rod output. */
	public static int scan(ServerPlayer player, BlockPos clicked, Direction face, int mode) {
		int count = 0;
		for (BlockPos pos : positions(player, clicked, face, mode)) {
			if (!player.level().getBlockState(pos).isAir()) {
				count++;
			}
		}
		return count;
	}

	/** EMC values of the blocks in the clicked deep box, descending (original unique-value list). */
	public static List<Long> values(ServerPlayer player, BlockPos clicked, Direction face, int mode) {
		List<Long> values = new ArrayList<>();
		for (BlockPos pos : positions(player, clicked, face, mode)) {
			BlockState state = player.level().getBlockState(pos);
			if (state.isAir()) {
				continue;
			}
			long value = EmcValues.value(state.getBlock().asItem());
			if (value != 0L) {
				values.add(value);
			}
		}
		values.sort(Comparator.reverseOrder());
		return values;
	}
}

