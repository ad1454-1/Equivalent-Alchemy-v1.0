package moze_intel.projecte.gameObjs;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Evertide amulet: toggle to keep the player's air supply full (water breathing).
 */
public class EvertideAmuletItem extends Item {

	public EvertideAmuletItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() instanceof ServerPlayer player) {
			// Original fills fluid handlers (tanks) first, then cauldrons, then places water.
			if (FluidTankHelper.insert(player.level(), context.getClickedPos(), context.getClickedFace(),
					net.minecraft.world.level.material.Fluids.WATER, 1000L) > 0L) {
				return InteractionResult.SUCCESS;
			}
			if (fillCauldron(player, context.getClickedPos())) {
				return InteractionResult.SUCCESS;
			}
			return placeWater(player, context.getClickedPos().relative(context.getClickedFace()))
					? InteractionResult.SUCCESS : InteractionResult.PASS;
		}
		return InteractionResult.SUCCESS;
	}

	/** Fills a cauldron with water, mirroring the original tank filling. */
	public static boolean fillCauldron(ServerPlayer player, net.minecraft.core.BlockPos pos) {
		if (!ToolHelper.hasBreakPermission(player, player.level(), pos)) {
			return false;
		}
		net.minecraft.world.level.block.state.BlockState state = player.level().getBlockState(pos);
		if (state.is(net.minecraft.world.level.block.Blocks.CAULDRON)
				|| state.getBlock() instanceof net.minecraft.world.level.block.LayeredCauldronBlock) {
			player.level().setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.WATER_CAULDRON.defaultBlockState()
					.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL_CAULDRON, 3));
			return true;
		}
		return false;
	}

	public static void makeRain(net.minecraft.server.level.ServerLevel level) {
		level.setWeatherParameters(6000, 6000, true, false);
	}

	public static boolean placeWater(ServerPlayer player, net.minecraft.core.BlockPos pos) {
		if (!ToolHelper.hasBreakPermission(player, player.level(), pos)) {
			return false;
		}
		if (!moze_intel.projecte.config.ProjectEConfig.Server.Items.opEvertide
				&& player.level().dimension() == Level.NETHER) {
			// Original opEvertide=false rejects water placement in ultra-warm dimensions.
			return false;
		}
		if (player.level().getBlockState(pos).isAir()) {
			player.level().setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
			return true;
		}
		return false;
	}


}
