package moze_intel.projecte.gameObjs;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class AlchemicalBagItem extends Item {

	private final DyeColor color;

	public DyeColor color() {
		return color;
	}

	public AlchemicalBagItem(Properties properties, DyeColor color) {
		super(properties);
		this.color = color;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			open(serverPlayer, this.color, hand);
		}
		return InteractionResult.SUCCESS;
	}

	public static void open(ServerPlayer player, DyeColor color) {
		open(player, color, InteractionHand.MAIN_HAND);
	}

	public static void open(ServerPlayer player, DyeColor color, InteractionHand hand) {
		player.openMenu(new Provider(color, hand));
	}

	private record Provider(DyeColor color, InteractionHand hand)
			implements MenuProvider, ExtendedScreenHandlerFactory<BlockPos> {

		@Override
		public Component getDisplayName() {
			return Component.translatable("item.projecte." + color.getName() + "_alchemical_bag");
		}

		@Override
		public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
			return new AlchemicalBagMenu(windowId, inventory, player, color, hand);
		}

		@Override
		public BlockPos getScreenOpeningData(ServerPlayer player) {
			return new BlockPos(color.getId(), 0, 0);
		}
	}
}
