package moze_intel.projecte.gameObjs;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

/** Optional Fabric Transfer bridge: fill a fluid handler at the clicked block, if one exists. */
final class FluidTankHelper {

	private FluidTankHelper() {
	}

	static long insert(Level level, BlockPos pos, Direction face, Fluid fluid, long amount) {
		if (fluid == null || amount <= 0L) {
			return 0L;
		}
		Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, pos, face);
		if (storage == null) {
			return 0L;
		}
		try (Transaction transaction = Transaction.openOuter()) {
			long inserted = storage.insert(FluidVariant.of(fluid), amount, transaction);
			if (inserted > 0L) {
				transaction.commit();
			}
			return inserted;
		}
	}
}
