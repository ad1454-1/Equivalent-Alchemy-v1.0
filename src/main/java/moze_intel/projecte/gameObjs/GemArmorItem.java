package moze_intel.projecte.gameObjs;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Gem armour tooltip: original lore plus night-vision / step-assist state. */
public class GemArmorItem extends Item {

	private final EquipmentSlot slot;

	public GemArmorItem(Properties properties, EquipmentSlot slot) {
		super(properties);
		this.slot = slot;
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, display, tooltip, flag);
		String lore = switch (slot) {
			case HEAD -> "gem.projecte.lore.helm";
			case CHEST -> "gem.projecte.lore.chest";
			case LEGS -> "gem.projecte.lore.legs";
			case FEET -> "gem.projecte.lore.feet";
			default -> "gem.projecte.lore.chest";
		};
		tooltip.accept(Component.translatable(lore).withStyle(ChatFormatting.DARK_GREEN));
		if (slot == EquipmentSlot.HEAD) {
			boolean on = stack.getOrDefault(PEDataComponents.NIGHT_VISION, false);
			tooltip.accept(Component.translatable("gem.projecte.night_vision",
					Component.translatable(on ? "gem.projecte.enabled" : "gem.projecte.disabled"))
					.withStyle(ChatFormatting.GRAY));
		} else if (slot == EquipmentSlot.FEET) {
			boolean on = stack.getOrDefault(PEDataComponents.STEP_ASSIST, false);
			tooltip.accept(Component.translatable("gem.projecte.step_assist",
					Component.translatable(on ? "gem.projecte.enabled" : "gem.projecte.disabled"))
					.withStyle(ChatFormatting.GRAY));
		}
	}
}
