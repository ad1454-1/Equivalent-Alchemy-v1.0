package moze_intel.projecte.gameObjs;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * Dark/red matter armour piece: adds the original damage reduction line to the tooltip.
 */
public class ProjectEArmorItem extends Item {

	private final double reductionPercent;

	public ProjectEArmorItem(Properties properties, double reductionPercent) {
		super(properties);
		this.reductionPercent = reductionPercent;
	}

	public double reduction() {
		return this.reductionPercent;
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, display, tooltip, flag);
		tooltip.accept(Component.translatable("tooltip.projecte.armor.reduction",
				String.format("%.0f", reductionPercent * 100.0D))
				.withStyle(net.minecraft.ChatFormatting.DARK_GREEN));
	}
}
