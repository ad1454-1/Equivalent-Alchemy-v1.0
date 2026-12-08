package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class TransmutationTabletItem extends Item {

	public TransmutationTabletItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			open(serverPlayer, hand);
		}
		return InteractionResult.SUCCESS;
	}

	public static void open(ServerPlayer player) {
		open(player, null);
	}

	public static void open(ServerPlayer player, InteractionHand hand) {
		player.openMenu(new TransmutationMenuProvider(BlockPos.ZERO,
				Component.translatable("transmutation.projecte.transmute"), hand));
	}
}
