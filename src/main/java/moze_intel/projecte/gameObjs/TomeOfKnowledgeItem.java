package moze_intel.projecte.gameObjs;

import moze_intel.projecte.EmcStore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

/**
 * Tome of knowledge: right click to learn every item at once (the player is flagged as having full knowledge and the tome is consumed).
 */
public class TomeOfKnowledgeItem extends Item {

	public TomeOfKnowledgeItem(Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context,
			net.minecraft.world.item.component.TooltipDisplay display,
			java.util.function.Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable("tooltip.projecte.tome"));
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		//Original ProjectE: the tome is used in the transmutation table's consume/unlearn slots, not by right clicking.
		return InteractionResult.PASS;
	}

	public static void read(ServerPlayer player) {
		EmcStore.grantFullKnowledge(player.getUUID());
		player.displayClientMessage(Component.literal("你已学会所有可转化物品"), true);
	}
}
