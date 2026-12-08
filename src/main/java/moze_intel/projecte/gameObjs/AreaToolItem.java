package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Original {@code PEAxe} / {@code PEShovel} / {@code PEHoe} (they share the same area-action skeleton, only the action
 * chain differs). None of them has a mode and none has a left-click AOE: every area action is right-click only.
 */
public class AreaToolItem extends Item {

	public enum Kind {
		AXE, SHOVEL, HOE
	}

	private final Kind kind;
	private final int numCharges;
	private final int matterTier;

	public AreaToolItem(Properties properties, Kind kind, int numCharges, int matterTier) {
		super(properties);
		this.kind = kind;
		this.numCharges = numCharges;
		this.matterTier = matterTier;
	}

	/** Maximum charge level (0..numCharges inclusive), mirroring the original matter type (2 for DM, 3 for RM). */
	public int numCharges() {
		return numCharges;
	}

	public int matterTier() {
		return matterTier;
	}

	private int chargeModifier() {
		return matterTier == 1 ? 14 : 12;
	}

	/** Original {@code ToolHelper.getDestroySpeed}: charge adds the matter-type charge modifier to the mining speed. */
	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return ToolHelper.getDestroySpeed(super.getDestroySpeed(stack, state), chargeModifier(), ToolHelper.getCharge(stack));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}
		Level level = context.getLevel();
		BlockState state = level.getBlockState(context.getClickedPos());
		ItemStack stack = context.getItemInHand();
		InteractionHand hand = context.getHand();
		return switch (kind) {
			case AXE -> axeActions(context, state, stack, hand, level, player);
			case SHOVEL -> shovelActions(context, state, stack, hand, level);
			case HOE -> ToolHelper.tillAOE(context, state);
		};
	}

	/** Original {@code PEAxe#useOn}: strip logs, then scrape copper, then remove wax, then mass clear the tree. */
	private InteractionResult axeActions(UseOnContext context, BlockState state, ItemStack stack, InteractionHand hand, Level level, Player player) {
		InteractionResult result = ToolHelper.stripLogsAOE(context, state);
		if (result.consumesAction()) {
			return result;
		}
		result = ToolHelper.scrapeAOE(context, state);
		if (result.consumesAction()) {
			return result;
		}
		result = ToolHelper.waxOffAOE(context, state);
		if (result.consumesAction()) {
			return result;
		}
		if (state.is(BlockTags.LOGS)) {
			return ToolHelper.clearTagAOE(level, player, hand, stack, 0, BlockTags.LOGS);
		}
		return InteractionResult.PASS;
	}

	/** Original {@code PEShovel#useOn}: flatten, douse campfires, vein-mine clay/gravel, then flat dig. */
	private InteractionResult shovelActions(UseOnContext context, BlockState state, ItemStack stack, InteractionHand hand, Level level) {
		InteractionResult result = ToolHelper.flattenAOE(context, state);
		if (result.consumesAction()) {
			return result;
		}
		result = ToolHelper.dowseCampfire(context, state);
		if (result.consumesAction()) {
			return result;
		}
		if (state.is(ToolHelper.VEIN_SHOVEL)) {
			result = ToolHelper.tryVeinMine(context.getPlayer(), stack, context.getClickedPos(), context.getClickedFace());
			if (result.consumesAction() || result == InteractionResult.FAIL) {
				return result;
			}
		}
		return ToolHelper.digAOE(level, context.getPlayer(), hand, stack, context.getClickedPos(), context.getClickedFace(), false, 0);
	}

	/** Original {@code PEShovel} right-click chain signature kept for callers that need the face. */
	public static boolean isShovelFace(Direction face) {
		return face != Direction.DOWN;
	}
}
