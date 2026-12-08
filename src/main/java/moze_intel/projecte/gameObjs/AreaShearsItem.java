package moze_intel.projecte.gameObjs;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;

/**
 * Original {@code PEShears}: right-click shears every entity in a {@code 2^(2+charge)} box (drops doubled, 1% baby
 * chance); right-clicking leaves mass-clears them. There is no left-click AOE.
 */
public class AreaShearsItem extends ShearsItem {

	private final int numCharges;
	private final int matterTier;

	public AreaShearsItem(Properties properties, int numCharges, int matterTier) {
		super(properties);
		this.numCharges = numCharges;
		this.matterTier = matterTier;
	}

	/** Maximum charge level (0..numCharges inclusive). */
	public int numCharges() {
		return numCharges;
	}

	public int matterTier() {
		return matterTier;
	}

	private int chargeModifier() {
		return matterTier == 1 ? 14 : 12;
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return ToolHelper.getDestroySpeed(super.getDestroySpeed(stack, state), chargeModifier(), ToolHelper.getCharge(stack));
	}

	@Override
	public InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player,
			InteractionHand hand) {
		return ToolHelper.shearEntityAOE(player, hand, 0);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		ServerPlayer player = context.getPlayer() instanceof ServerPlayer serverPlayer ? serverPlayer : null;
		if (player != null) {
			if (context.getLevel().getBlockState(context.getClickedPos()).is(BlockTags.LEAVES)) {
				ToolHelper.clearTagAOE(context.getLevel(), player, context.getHand(), context.getItemInHand(), 0, BlockTags.LEAVES);
			}
		}
		//The original ignores the AOE result and always passes so the vanilla block interaction still runs
		return InteractionResult.PASS;
	}
}
