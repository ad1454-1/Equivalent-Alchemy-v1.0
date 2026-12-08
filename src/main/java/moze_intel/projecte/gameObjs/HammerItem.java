package moze_intel.projecte.gameObjs;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Original {@code PEHammer}: right-click digs a {@code (2*charge+1)^3} cube into the clicked face, hits add an
 * armour-piercing bonus through {@code attackWithCharge}. No mode.
 */
public class HammerItem extends Item {

	private final int numCharges;
	private final int matterTier;

	public HammerItem(Properties properties, int numCharges, int matterTier) {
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
		if (ToolHelper.canMatterMine(matterTier, state.getBlock())) {
			return 1_200_000.0F;
		}
		return ToolHelper.getDestroySpeed(super.getDestroySpeed(stack, state), chargeModifier(), ToolHelper.getCharge(stack));
	}

	@Override
	public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
		return super.isCorrectToolForDrops(stack, state)
				|| state.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE);
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		ToolHelper.attackWithCharge(stack, target, attacker, 1.0F);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() == null) {
			return InteractionResult.PASS;
		}
		return ToolHelper.digAOE(context.getLevel(), context.getPlayer(), context.getHand(), context.getItemInHand(),
				context.getClickedPos(), context.getClickedFace(), true, 0);
	}
}
