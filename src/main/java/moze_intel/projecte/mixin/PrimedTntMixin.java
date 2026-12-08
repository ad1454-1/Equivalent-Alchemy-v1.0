package moze_intel.projecte.mixin;

import moze_intel.projecte.gameObjs.NovaPrimedEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla 1.21.11 made {@code PrimedTnt#explode()} private, so ProjectE's nova cannot override it like the NeoForge
 * version does. This mixin redirects the explosion of {@link NovaPrimedEntity} to the nova explosion (no fire, drops
 * collected at the centre).
 *
 * <p>Target is {@code net.minecraft.class_1541} (PrimedTnt) and the method is its private {@code explode()} →
 * intermediary {@code method_6971}. (Earlier this mixin pointed at {@code class_1548}, which is Creeper.)</p>
 */
@Mixin(targets = "net.minecraft.class_1541")
public abstract class PrimedTntMixin {

	@Inject(method = "method_6971", at = @At("HEAD"), cancellable = true)
	private void projecte$novaExplosion(CallbackInfo ci) {
		if ((Object) this instanceof NovaPrimedEntity nova) {
			nova.detonate();
			ci.cancel();
		}
	}
}
