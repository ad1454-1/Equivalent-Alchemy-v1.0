package moze_intel.projecte.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityMagicAccessor {

	@Invoker("method_6036")
	float projecte$getDamageAfterMagicAbsorb(DamageSource source, float amount);
}
