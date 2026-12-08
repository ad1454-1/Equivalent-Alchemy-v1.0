package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;

/**
 * Original {@code PEMorningStar}: reuses the pickaxe mode set, mines a {@code (2*charge+1)^3} cube on right-click (a
 * single flat layer for grass/sand/dirt), vein-mines clay/gravel and ores, douses campfires and has a {@code +48} mining
 * speed bonus on top of the red matter charge modifier.
 */
public class MorningStarItem extends Item {

	public MorningStarItem(Properties properties) {
		super(properties);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		if (ToolHelper.canMatterMine(1, state.getBlock())) {
			return 1_200_000.0F;
		}
		return ToolHelper.getDestroySpeed(super.getDestroySpeed(stack, state), 14, ToolHelper.getCharge(stack)) + 48.0F;
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		ToolHelper.attackWithCharge(stack, target, attacker, 1.0F);
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity living) {
		ToolHelper.digBasedOnMode(stack, level, pos, living,
				MorningStarItem::getPlayerPOVHitResult, stack.getOrDefault(PEDataComponents.MODE, 0), 1);
		return true;
	}

	/** Original {@code PEMorningStar#useOn}: six-step action chain. */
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

		InteractionResult result = ToolHelper.flattenAOE(context, state);
		if (result.consumesAction()) {
			return result;
		}
		result = ToolHelper.dowseCampfire(context, state);
		if (result.consumesAction()) {
			return result;
		}
		if (state.is(ToolHelper.VEIN_SHOVEL)) {
			result = moze_intel.projecte.config.ProjectEConfig.Server.Items.pickaxeAoeVeinMining
					? ToolHelper.digAOE(level, player, hand, stack, context.getClickedPos(), context.getClickedFace(), false, 0)
					: ToolHelper.tryVeinMine(player, stack, context.getClickedPos(), context.getClickedFace());
			if (result.consumesAction() || result == InteractionResult.FAIL) {
				return result;
			}
		}
		if (state.is(ToolHelper.ORES) && !moze_intel.projecte.config.ProjectEConfig.Server.Items.pickaxeAoeVeinMining) {
			result = ToolHelper.tryVeinMine(player, stack, context.getClickedPos(), context.getClickedFace());
			if (result.consumesAction() || result == InteractionResult.FAIL) {
				return result;
			}
		}
		boolean affectDepth = !(state.getBlock() instanceof GrassBlock) && !state.is(BlockTags.SAND) && !state.is(BlockTags.DIRT);
		return ToolHelper.digAOE(level, player, hand, stack, context.getClickedPos(), context.getClickedFace(), affectDepth, 0);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (moze_intel.projecte.config.ProjectEConfig.Server.Items.pickaxeAoeVeinMining) {
			return ToolHelper.mineOreVeinsInAOE(player, hand);
		}
		return InteractionResult.PASS;
	}
}
