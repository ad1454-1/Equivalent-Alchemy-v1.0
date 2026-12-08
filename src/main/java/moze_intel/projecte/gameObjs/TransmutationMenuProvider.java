package moze_intel.projecte.gameObjs;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Opens the transmutation menu. {@link BlockPos#ZERO} means "portable" (transmutation tablet): the menu does not check the distance to a block.
 * A non-null {@code hand} binds the actual tablet slot (main selected hotbar or offhand) so it cannot be moved out while open.
 */
public record TransmutationMenuProvider(BlockPos pos, Component title, InteractionHand hand)
		implements MenuProvider, ExtendedScreenHandlerFactory<BlockPos> {

	public TransmutationMenuProvider(BlockPos pos, Component title) {
		this(pos, title, null);
	}

	@Override
	public Component getDisplayName() {
		return title;
	}

	@Override
	public AbstractContainerMenu createMenu(int windowId, Inventory inventory, Player player) {
		if (hand != null) {
			return new TransmutationMenu(windowId, inventory, pos, hand, inventory.getSelectedSlot());
		}
		return new TransmutationMenu(windowId, inventory, player, pos);
	}

	@Override
	public BlockPos getScreenOpeningData(ServerPlayer player) {
		return pos;
	}
}
