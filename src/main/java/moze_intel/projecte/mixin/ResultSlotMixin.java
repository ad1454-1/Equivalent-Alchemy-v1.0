package moze_intel.projecte.mixin;

import moze_intel.projecte.gameObjs.ArcanaRingItem;
import moze_intel.projecte.gameObjs.EvertideAmuletItem;
import moze_intel.projecte.gameObjs.PhilosophersStoneItem;
import moze_intel.projecte.gameObjs.VolcaniteAmuletItem;
import moze_intel.projecte.gameObjs.ZeroRingItem;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla constructs recipe remainders with {@code new ItemStack(item)}, dropping components (charge, mode, stored EMC).
 * NeoForge passed the actual input stack to {@code getCraftingRemainingItem(ItemStack)}; preserve the original stack here.
 */
@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin {

	// Intermediary: ResultSlot#getRemainingItems(CraftingInput, Level)
	@Inject(method = "method_64650", at = @At("RETURN"))
	private void projecte$preserveRemainderComponents(CraftingInput input, Level level,
			CallbackInfoReturnable<NonNullList<ItemStack>> cir) {
		NonNullList<ItemStack> remainders = cir.getReturnValue();
		for (int i = 0; i < input.size() && i < remainders.size(); i++) {
			ItemStack original = input.getItem(i);
			if (!original.isEmpty() && (original.getItem() instanceof PhilosophersStoneItem
					|| original.getItem() instanceof EvertideAmuletItem
					|| original.getItem() instanceof VolcaniteAmuletItem
					|| original.getItem() instanceof ArcanaRingItem
					|| original.getItem() instanceof ZeroRingItem)) {
				remainders.set(i, original.copy());
			}
		}
	}
}
