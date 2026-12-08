package moze_intel.projecte.gameObjs;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Original {@code ToolHelper.applyChargeAttributes}: PE weapons (sword, katar, hammer, morning star) get
 * {@code +charge} attack damage while held. Fabric has no item attribute modifier event, so the modifier is
 * kept in sync with the main hand slot from the server tick instead.
 */
public final class ToolChargeAttribute {

	private static final Identifier ID = Identifier.fromNamespaceAndPath("projecte", "tool_charge");

	private ToolChargeAttribute() {
	}

	/** Items that implement the original {@code IHasConditionalAttributes}. */
	public static boolean supports(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof DarkMatterSwordItem || item instanceof RedMatterSwordItem
				|| item instanceof KatarItem || item instanceof MorningStarItem || item instanceof HammerItem;
	}

	public static void apply(ServerPlayer player) {
		AttributeInstance attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
		if (attack == null) {
			return;
		}
		ItemStack held = player.getMainHandItem();
		int charge = supports(held) ? held.getOrDefault(PEDataComponents.CHARGE, 0) : 0;
		AttributeModifier existing = attack.getModifier(ID);
		if (charge <= 0) {
			if (existing != null) {
				attack.removeModifier(ID);
			}
			return;
		}
		if (existing != null) {
			if (existing.amount() == charge) {
				return;
			}
			attack.removeModifier(ID);
		}
		attack.addTransientModifier(new AttributeModifier(ID, charge, AttributeModifier.Operation.ADD_VALUE));
	}
}
