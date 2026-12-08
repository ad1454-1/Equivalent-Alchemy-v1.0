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
 * Volcanite amulet: toggle to extinguish the player every tick (fire resistance-like behaviour).
 */
public class VolcaniteAmuletItem extends Item {
	/** Original {@code IFireProtector}: hotbar, offhand, accessories, or worn gem chestplate. */
	public static boolean protects(net.minecraft.server.level.ServerPlayer player) {
		return AccessoryAbilities.shouldResistFire(player);
	}

	public VolcaniteAmuletItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() instanceof ServerPlayer player) {
			if (EmcFuel.canPay(player, context.getItemInHand(), 32L)
					&& FluidTankHelper.insert(player.level(), context.getClickedPos(), context.getClickedFace(),
							net.minecraft.world.level.material.Fluids.LAVA, 1000L) > 0L) {
				EmcFuel.consume(player, context.getItemInHand(), 32L);
				return InteractionResult.SUCCESS;
			}
			return placeLava(player, context.getClickedPos().relative(context.getClickedFace()), context.getItemInHand())
					? InteractionResult.SUCCESS : InteractionResult.PASS;
		}
		return InteractionResult.SUCCESS;
	}

	public static void clearWeather(net.minecraft.server.level.ServerLevel level) {
		level.setWeatherParameters(6000, 0, false, false);
	}

	public static boolean placeLava(ServerPlayer player, net.minecraft.core.BlockPos pos, ItemStack amulet) {
		if (player.level().getBlockState(pos).isAir()) {
			if (!ToolHelper.hasBreakPermission(player, player.level(), pos)) {
				return false;
			}
			// Original VolcaniteAmulet charges 32 EMC per lava placement from the amulet buffer, then fuel/Klein stars.
			if (!EmcFuel.consume(player, amulet, 32L)) {
				player.displayClientMessage(Component.literal("Need 32 EMC to place lava"), true);
				return false;
			}
			player.level().setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
			return true;
		}
		return false;
	}


}
