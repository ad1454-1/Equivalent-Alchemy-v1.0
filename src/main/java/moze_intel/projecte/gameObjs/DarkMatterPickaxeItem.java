package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Original {@code PEPickaxe}: the left-click mode shapes are applied by {@code ToolHelper.digBasedOnMode}, right-clicking
 * an ore vein-mines it, and (when {@code pickaxeAoeVeinMining} is enabled) right-clicking air mines every ore around the
 * player. The mode AOE is always three blocks and never scales with charge.
 */
public class DarkMatterPickaxeItem extends Item {

	private final int numCharges;
	private final int matterTier;

	public DarkMatterPickaxeItem(Properties properties) {
		this(properties, 2, 0);
	}

	protected DarkMatterPickaxeItem(Properties properties, int numCharges, int matterTier) {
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

	/** Original {@code ToolHelper.getDestroySpeed}: matter blocks are broken instantly, the rest gets {@code +modifier*charge}. */
	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		if (ToolHelper.canMatterMine(matterTier, state.getBlock())) {
			return 1_200_000.0F;
		}
		return ToolHelper.getDestroySpeed(super.getDestroySpeed(stack, state), chargeModifier(), ToolHelper.getCharge(stack));
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (moze_intel.projecte.config.ProjectEConfig.Server.Items.pickaxeAoeVeinMining) {
			return ToolHelper.mineOreVeinsInAOE(player, hand);
		}
		return InteractionResult.PASS;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null || moze_intel.projecte.config.ProjectEConfig.Server.Items.pickaxeAoeVeinMining) {
			//If the pickaxe mines ores around the player the click is handled by use()
			return InteractionResult.PASS;
		}
		BlockPos pos = context.getClickedPos();
		if (context.getLevel().getBlockState(pos).is(ToolHelper.ORES)) {
			return ToolHelper.tryVeinMine(player, context.getItemInHand(), pos, context.getClickedFace());
		}
		return InteractionResult.PASS;
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity living) {
		ToolHelper.digBasedOnMode(stack, level, pos, living,
				DarkMatterPickaxeItem::getPlayerPOVHitResult, stack.getOrDefault(PEDataComponents.MODE, 0), matterTier);
		return true;
	}
}
