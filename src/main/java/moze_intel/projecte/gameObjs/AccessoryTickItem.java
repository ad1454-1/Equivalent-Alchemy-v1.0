package moze_intel.projecte.gameObjs;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Implemented by items whose Curios/accessory tick must not be gated by hotbar/offhand slot checks. */
public interface AccessoryTickItem {

	void onAccessoryTick(ServerPlayer player, ItemStack stack);
}
