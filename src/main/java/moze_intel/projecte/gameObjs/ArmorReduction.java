package moze_intel.projecte.gameObjs;

import moze_intel.projecte.PE211;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Per-damage-type mitigation for Dark Matter / Red Matter armor, mirroring the original {@code PEArmor.ReductionInfo} model:
 * every worn piece contributes {@code baseReduction * pieceEffectiveness} percent, capped at {@code maxAbsorb * pieceEffectiveness} damage.
 * <ul>
 *     <li>DM: base 80%, explosion 350, fall 5, drowning 5, helmet/boots 100, chest/legs 150</li>
 *     <li>RM: base 90%, explosion 500, fall 10, drowning 10, helmet/boots 250, chest/legs 350</li>
 * </ul>
 */
public final class ArmorReduction {

	private ArmorReduction() {
	}

	/** Guards against re-entrant damage while the reduced amount is being re-applied (see {@code PE211#ALLOW_DAMAGE}). */
	private static final java.util.Set<java.util.UUID> REDUCING = java.util.concurrent.ConcurrentHashMap.newKeySet();

	public static boolean isReducing(java.util.UUID id) {
		return REDUCING.contains(id);
	}

	public static void beginReducing(java.util.UUID id) {
		REDUCING.add(id);
	}

	public static void endReducing(java.util.UUID id) {
		REDUCING.remove(id);
	}

	private static float pieceEffectiveness(EquipmentSlot slot) {
		return switch (slot) {
			case HEAD, FEET -> 0.2F;
			case CHEST, LEGS -> 0.3F;
			default -> 0.0F;
		};
	}

	private static float fullSetBase(ItemStack stack) {
		if (isRedMatter(stack)) {
			return 0.9F;
		}
		if (isDarkMatter(stack)) {
			return 0.8F;
		}
		return 0.0F;
	}

	private static float maxAbsorb(ItemStack stack, EquipmentSlot slot, DamageSource source) {
		boolean red = isRedMatter(stack);
		if (!red && !isDarkMatter(stack)) {
			return 0.0F;
		}
		if (source.is(DamageTypeTags.BYPASSES_ARMOR)) {
			return 0.0F;
		}
		if (source.is(DamageTypeTags.IS_EXPLOSION)) {
			return red ? 500.0F : 350.0F;
		}
		float effectiveness = pieceEffectiveness(slot);
		if (effectiveness <= 0.0F) {
			return 0.0F;
		}
		if (slot == EquipmentSlot.FEET && source.is(DamageTypeTags.IS_FALL)) {
			return (red ? 10.0F : 5.0F) / effectiveness;
		}
		if (slot == EquipmentSlot.HEAD && source.is(DamageTypeTags.IS_DROWNING)) {
			return (red ? 10.0F : 5.0F) / effectiveness;
		}
		if (slot == EquipmentSlot.HEAD || slot == EquipmentSlot.FEET) {
			return red ? 250.0F : 100.0F;
		}
		return red ? 350.0F : 150.0F;
	}

	private static boolean isDarkMatter(ItemStack stack) {
		return stack.is(PE211.DARK_MATTER_HELMET) || stack.is(PE211.DARK_MATTER_CHESTPLATE)
				|| stack.is(PE211.DARK_MATTER_LEGGINGS) || stack.is(PE211.DARK_MATTER_BOOTS);
	}

	private static boolean isRedMatter(ItemStack stack) {
		return stack.is(PE211.RM_HELMET) || stack.is(PE211.RM_CHESTPLATE)
				|| stack.is(PE211.RM_LEGGINGS) || stack.is(PE211.RM_BOOTS);
	}

	/** Total damage that should be absorbed from {@code amount} for all worn pieces. */
	private static boolean isGem(ItemStack stack) {
		return stack.is(PE211.GEM_HELMET) || stack.is(PE211.GEM_CHESTPLATE)
				|| stack.is(PE211.GEM_LEGGINGS) || stack.is(PE211.GEM_BOOTS);
	}

	public static float absorb(LivingEntity player, DamageSource source, float amount) {
		if (amount <= 0.0F) {
			return 0.0F;
		}
		float percent = 0.0F;
		float max = 0.0F;
		for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			ItemStack stack = player.getItemBySlot(slot);
			boolean gem = isGem(stack);
			float base = gem ? 0.9F : fullSetBase(stack);
			float pieceMax = gem ? gemMaxAbsorb(slot, source) : maxAbsorb(stack, slot, source);
			if (base <= 0.0F || pieceMax <= 0.0F) {
				continue;
			}
			float effectiveness = pieceEffectiveness(slot);
			percent += base * effectiveness;
			max += pieceMax * effectiveness;
		}
		if (percent <= 0.0F || max <= 0.0F) {
			return 0.0F;
		}
		return Math.min(amount * Math.min(1.0F, percent), max);
	}

	/** Original GemArmorBase caps: explosion 750, fall/drowning 15/effectiveness, helmet/boots 400, chest/legs 500. */
	private static float gemMaxAbsorb(EquipmentSlot slot, DamageSource source) {
		if (source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)) {
			return 750.0F;
		}
		float effectiveness = pieceEffectiveness(slot);
		if (effectiveness <= 0.0F) {
			return 0.0F;
		}
		if (slot == EquipmentSlot.FEET && source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
			return 15.0F / effectiveness;
		}
		if (slot == EquipmentSlot.HEAD && source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)) {
			return 15.0F / effectiveness;
		}
		if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) {
			return 0.0F;
		}
		return (slot == EquipmentSlot.HEAD || slot == EquipmentSlot.FEET) ? 400.0F : 500.0F;
	}
}
