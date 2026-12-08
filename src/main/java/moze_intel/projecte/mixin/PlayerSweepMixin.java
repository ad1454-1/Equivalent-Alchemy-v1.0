package moze_intel.projecte.mixin;

import moze_intel.projecte.gameObjs.DarkMatterSwordItem;
import moze_intel.projecte.gameObjs.KatarItem;
import moze_intel.projecte.gameObjs.ToolHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Restores the original {@code PESword#getSweepHitBox}: vanilla 1.21.11 hardcodes the sweep box as
 * {@code target.getBoundingBox().inflate(1.0, 0.25, 1.0)} inside the private {@code Player#doSweepAttack}, while
 * ProjectE inflates by the sword's charge level ({@code charge, charge/4, charge}).
 *
 * <p>Target is {@code net.minecraft.class_1657} (Player), method {@code doSweepAttack} → intermediary
 * {@code method_7263}; the redirected call is {@code AABB.inflate(DDD)} → {@code class_238.method_1009}.</p>
 */
@Mixin(targets = "net.minecraft.class_1657")
public abstract class PlayerSweepMixin {

	@Redirect(method = "method_7263",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/class_238;method_1009(DDD)Lnet/minecraft/class_238;"))
	private AABB projecte$sweepBox(AABB box, double x, double y, double z) {
		Player self = (Player) (Object) this;
		ItemStack stack = self.getMainHandItem();
		if (stack.getItem() instanceof DarkMatterSwordItem || stack.getItem() instanceof KatarItem) {
			int charge = ToolHelper.getCharge(stack);
			return box.inflate(charge, charge / 4.0D, charge);
		}
		return box.inflate(x, y, z);
	}
}
