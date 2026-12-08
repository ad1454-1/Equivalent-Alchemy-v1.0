package moze_intel.projecte.mixin;

import moze_intel.projecte.gameObjs.ArmorReduction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Applies DM/RM absorption once on the post-armour/post-enchantment value, without re-entering hurt(). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {

	@Redirect(method = "method_6074", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/class_1309;method_6036(Lnet/minecraft/class_1282;F)F"))
	private float projecte$absorbPostArmor(LivingEntity self, DamageSource source, float amount) {
		float afterArmor = ((LivingEntityMagicAccessor) self).projecte$getDamageAfterMagicAbsorb(source, amount);
		float absorbed = ArmorReduction.absorb(self, source, afterArmor);
		return Math.max(0.0F, afterArmor - absorbed);
	}
}
