package moze_intel.projecte.mixin;

import moze_intel.projecte.gameObjs.ToolControl;
import moze_intel.projecte.gameObjs.ToolHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Original {@code PETool}/{@code PESword} implement {@code IBarHelper}: every chargeable ProjectE item shows a durability-like
 * charge bar ({@code 13 * charge / numCharges}) coloured by the charge percentage. 1.21.11 has no capability for this, so we
 * inject into the vanilla {@link Item} bar methods and only take over items that report {@code numCharges > 0}.
 */
@Mixin(targets = "net.minecraft.class_1792")
public abstract class ItemBarMixin {

	@Inject(method = "method_31567", at = @At("HEAD"), cancellable = true)
	private void projecte$chargeBarVisible(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (ToolControl.numCharges(stack) > 0) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "method_31569", at = @At("HEAD"), cancellable = true)
	private void projecte$chargeBarWidth(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
		int max = ToolControl.numCharges(stack);
		if (max > 0) {
			int charge = ToolHelper.getCharge(stack);
			cir.setReturnValue(Math.round(13.0F * charge / (float) max));
		}
	}

	@Inject(method = "method_31571", at = @At("HEAD"), cancellable = true)
	private void projecte$chargeBarColor(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
		int max = ToolControl.numCharges(stack);
		if (max > 0) {
			float percent = ToolHelper.getCharge(stack) / (float) max;
			cir.setReturnValue(Mth.hsvToRgb(Math.max(0.0F, percent) / 3.0F, 1.0F, 1.0F));
		}
	}
}
