package moze_intel.projecte.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Original ItemPE.shouldCauseReequipAnimation: ACTIVE/MODE-only ProjectE stack changes do not replay the hand animation. */
@Mixin(targets = "net.minecraft.class_759")
public class HandRenderMixin {

	@Inject(method = "method_65910", at = @At("HEAD"), cancellable = true)
	private void projecte$suppressReequip(ItemStack previous, ItemStack current, CallbackInfoReturnable<Boolean> cir) {
		if (previous.isEmpty() || current.isEmpty() || !ItemStack.isSameItem(previous, current)) {
			return;
		}
		var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(current.getItem());
		if (id != null && "projecte".equals(id.getNamespace())) {
			//Only component changes (ACTIVE/MODE/CHARGE) happened; replace instantly instead of animating.
			cir.setReturnValue(true);
		}
	}
}
