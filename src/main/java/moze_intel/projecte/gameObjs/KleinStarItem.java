package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Klein star: the only ProjectE item that is an external EMC container (original {@code IItemEmcHolder}). EMC is stored in the
 * {@code projecte:stored_emc} component (original {@code PEDataComponentTypes.STORED_EMC}); the tier caps are the original
 * {@code KleinTier.maxEmc} values. Charging happens in energy collectors and the transmutation table's left slots only.
 */
public class KleinStarItem extends Item {

	public static final long TIER_EIN = 50_000L;
	public static final long TIER_ZWEI = 200_000L;
	public static final long TIER_DREI = 800_000L;
	public static final long TIER_VIER = 3_200_000L;
	public static final long TIER_SPHERE = 12_800_000L;
	public static final long TIER_OMEGA = 51_200_000L;

	public KleinStarItem(Properties properties) {
		super(properties);
	}

	/** Original {@code KleinTier.maxEmc}. */
	public static long capacity(ItemStack stack) {
		Item item = stack.getItem();
		if (item == PE211.KLEIN_STAR_EIN) return TIER_EIN;
		if (item == PE211.KLEIN_STAR_ZWEI) return TIER_ZWEI;
		if (item == PE211.KLEIN_STAR_DREI) return TIER_DREI;
		if (item == PE211.KLEIN_STAR_VIER) return TIER_VIER;
		if (item == PE211.KLEIN_STAR_SPHERE) return TIER_SPHERE;
		if (item == PE211.KLEIN_STAR_OMEGA) return TIER_OMEGA;
		return 0L;
	}

	public static long stored(ItemStack stack) {
		//Legacy migration: older builds stored the charge in the damage value
		if (!stack.has(PEDataComponents.STORED_EMC) && stack.getDamageValue() > 0) {
			long legacy = Math.min(stack.getDamageValue(), capacity(stack));
			stack.set(PEDataComponents.STORED_EMC, legacy);
			stack.setDamageValue(0);
		}
		return stack.getOrDefault(PEDataComponents.STORED_EMC, 0L);
	}

	public static long addStored(ItemStack stack, long amount) {
		long cap = capacity(stack);
		long stored = stored(stack);
		long moved = Math.max(0L, Math.min(cap - stored, amount));
		if (moved > 0L) {
			stack.set(PEDataComponents.STORED_EMC, stored + moved);
		}
		return moved;
	}

	/** Removes up to {@code amount} EMC from the star, returning how much was actually removed. */
	public static long removeStored(ItemStack stack, long amount) {
		long take = Math.min(stored(stack), amount);
		if (take > 0L) {
			stack.set(PEDataComponents.STORED_EMC, stored(stack) - take);
		}
		return take;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		// Original KleinStar#use only fills in a development environment (PECore.PRODUCTION == false) and creative.
		if (!level.isClientSide() && player.isCreative()
				&& net.fabricmc.loader.api.FabricLoader.getInstance().isDevelopmentEnvironment()) {
			player.getItemInHand(hand).set(PEDataComponents.STORED_EMC, capacity(player.getItemInHand(hand)));
		}
		return InteractionResult.PASS;
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return stored(stack) > 0L;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		long cap = capacity(stack);
		return cap <= 0L ? 0 : (int) Math.round(13.0D * stored(stack) / cap);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		long cap = capacity(stack);
		float fill = cap <= 0L ? 0.0F : Math.min(1.0F, stored(stack) / (float) cap);
		// Original IBarHelper: HSV hue 0 (red) at empty -> 1/3 (green) at full.
		return net.minecraft.util.Mth.hsvToRgb(fill / 3.0F, 1.0F, 1.0F);
	}
}
