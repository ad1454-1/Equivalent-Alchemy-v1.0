package moze_intel.projecte.mixin;

import moze_intel.projecte.gameObjs.EvertideAmuletItem;
import moze_intel.projecte.gameObjs.PhilosophersStoneItem;
import moze_intel.projecte.gameObjs.VolcaniteAmuletItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Restores the original crafting-remainder behaviour for items that are not consumed when used as a recipe ingredient
 * (philosopher's stone, evertide amulet, volcanite amulet). Vanilla 1.21.11 made {@code Item#getCraftingRemainder()}
 * final, so this mirrors the NeoForge {@code hasCraftingRemainingItem}/{@code getCraftingRemainingItem} overrides.
 */
@Mixin(targets = "net.minecraft.class_1792")
public abstract class ItemMixin {

	@Inject(method = "method_7858", at = @At("HEAD"), cancellable = true)
	private void projecte$selfRemainder(CallbackInfoReturnable<ItemStack> cir) {
		Item self = (Item) (Object) this;
		if (self instanceof PhilosophersStoneItem || self instanceof EvertideAmuletItem || self instanceof VolcaniteAmuletItem) {
			cir.setReturnValue(new ItemStack(self));
		}
	}
}
