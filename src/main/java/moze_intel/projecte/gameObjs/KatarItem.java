package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Original {@code PEKatar}: the C key unleashes the death aura (radius {@code 2.5 * charge}, damage from
 * {@code katarDeathAura}), right-clicking air shears every entity in a {@code 2^(2+charge)} box (drops doubled, 1% baby
 * chance), right-clicking a block runs the axe / hoe / shears / mass-clear chain, and hitting an entity shears it once.
 */
public class KatarItem extends DarkMatterSwordItem {

	public KatarItem(Properties properties) {
		super(properties, 4, 1);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		int charge = ToolHelper.getCharge(stack);
		// DarkMatterSwordItem already added 14*charge; undo it to evaluate the original raw shortcut value, then
		// PETool adds 14*charge exactly once.
		float base = super.getDestroySpeed(stack, state) - 14 * charge;
		if (base == 1.0F && state.is(BlockTags.SWORD_EFFICIENT)) {
			//Original getShortCutDestroySpeed: swords get 1.5 on blocks they otherwise cannot harvest
			base = 1.5F;
		}
		return ToolHelper.getDestroySpeed(base, 14, charge);
	}

	/** Original {@code PEKatar#useOn}: strip / scrape / wax off / till / mass clear logs / mass clear leaves. */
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
		result = ToolHelper.tillAOE(context, state);
		if (result.consumesAction()) {
			return result;
		}
		// Original order: strip -> scrape -> waxOff -> till -> mass-clear LOGS -> clear LEAVES. A waxed log is both
		// in #logs and in WAX_OFF_BY_BLOCK; it must be de-waxed, not consumed by the mass-clear branch.
		if (state.is(BlockTags.LOGS)) {
			result = ToolHelper.clearTagAOE(level, player, hand, stack, 0, BlockTags.LOGS);
			if (result.consumesAction()) {
				return result;
			}
		}
		if (state.is(BlockTags.LEAVES)) {
			result = ToolHelper.clearTagAOE(level, player, hand, stack, 0, BlockTags.LEAVES);
			if (result.consumesAction()) {
				return result;
			}
		}
		return InteractionResult.PASS;
	}

	/** Original {@code PEKatar#use}: shear every entity in range. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return ToolHelper.shearEntityAOE(player, hand, 0);
	}

	/** Original {@code PEKatar#interactLivingEntity}: a plain single-entity shear (no drop doubling). */
	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if (!(target instanceof Shearable shearable) || !shearable.readyForShearing()) {
			return InteractionResult.PASS;
		}
		if (!(player.level() instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		List<ItemStack> drops = new ArrayList<>();
		if (ToolHelper.shearOnce(target, serverLevel, stack, drops)) {
			for (ItemStack drop : drops) {
				target.spawnAtLocation(serverLevel, drop);
			}
			target.gameEvent(net.minecraft.world.level.gameevent.GameEvent.SHEAR, player);
		}
		return InteractionResult.SUCCESS;
	}

	/** Original {@code PEKatar#doExtraFunction}: C key death aura, needs a fully charged attack. */
	public static boolean extraFunction(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof KatarItem)) {
			return false;
		}
		if (player.getAttackStrengthScale(0F) != 1.0F) {
			return false;
		}
		boolean slayAll = stack.getOrDefault(PEDataComponents.MODE, 0) == 1;
		float damage = moze_intel.projecte.config.ProjectEConfig.Server.Difficulty.katarDeathAura;
		ToolHelper.attackAOE(stack, player, slayAll, damage, 0, InteractionHand.MAIN_HAND);
		player.resetAttackStrengthTicker();
		return true;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BLOCK;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return 72_000;
	}
}
