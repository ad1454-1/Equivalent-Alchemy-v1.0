package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** EMC network helper, mirroring the original {@code sendToAllAcceptors}: 6-face push to every adjacent EMC acceptor. */
public final class EmcNetwork {

	private EmcNetwork() {
	}

	/**
	 * Pushes {@code emc} to every adjacent {@link EmcStorage}, returning how much was sent. When {@code skipRelays} is true
	 * adjacent relays are skipped (the original forbids relay-to-relay transfers).
	 */
	public static long sendToAllAcceptors(Level level, BlockPos pos, long emc, boolean skipRelays) {
		long remaining = emc;
		for (Direction direction : Direction.values()) {
			BlockEntity blockEntity = level.getBlockEntity(pos.relative(direction));
			if (blockEntity instanceof EmcStorage storage) {
				if (skipRelays && blockEntity instanceof RelayBlockEntity) {
					continue;
				}
				long accepted = storage.acceptEmc(remaining);
				if (accepted > 0) {
					remaining -= accepted;
				}
			}
		}
		return emc - remaining;
	}
}
