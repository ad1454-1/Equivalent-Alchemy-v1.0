package moze_intel.projecte.gameObjs;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Original {@code PESword}: every hit adds an extra armour-piercing {@code 1 + charge} damage through
 * {@code attackWithCharge}, and the C key (extra function) hits every hostile entity in a {@code 2.5 * charge} radius
 * with the player's current attack damage. The dark matter sword never has a SLAY_ALL mode.
 */
public class DarkMatterSwordItem extends Item {

	private final int numCharges;
	private final int matterTier;

	public DarkMatterSwordItem(Properties properties) {
		this(properties, 2, 0);
	}

	protected DarkMatterSwordItem(Properties properties, int numCharges, int matterTier) {
		super(properties);
		this.numCharges = numCharges;
		this.matterTier = matterTier;
	}

	public int numCharges() {
		return numCharges;
	}

	public int matterTier() {
		return matterTier;
	}

	private int chargeModifier() {
		return matterTier == 1 ? 14 : 12;
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state) {
		return ToolHelper.getDestroySpeed(super.getDestroySpeed(stack, state), chargeModifier(), ToolHelper.getCharge(stack));
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		ToolHelper.attackWithCharge(stack, target, attacker, 1.0F);
	}

	/** Original {@code PESword#slayAll}: the dark matter sword is hardcoded to hostile mobs only. */
	public boolean slayAll(ItemStack stack) {
		return false;
	}

	/** Original {@code PESword#doExtraFunction}: C key AOE, requires a fully charged attack. */
	public static boolean extraFunction(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (player.getAttackStrengthScale(0F) != 1.0F) {
			return false;
		}
		if (!(stack.getItem() instanceof DarkMatterSwordItem sword)) {
			return false;
		}
		float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
		ToolHelper.attackAOE(stack, player, sword.slayAll(stack), damage, 0, net.minecraft.world.InteractionHand.MAIN_HAND);
		player.resetAttackStrengthTicker();
		return true;
	}
}
