package moze_intel.projecte.gameObjs;

/**
 * Implemented by the block entities that buffer EMC, so generic integrations (Jade and friends) can read the value without knowing each machine type.
 */
public interface EmcStorage {

	long getEmc();

	default long getMaxEmc() {
		return Long.MAX_VALUE;
	}

	/** Inserts up to {@code amount} EMC, returning how much was accepted. Machines that accept external EMC override this. */
	default long acceptEmc(long amount) {
		return 0L;
	}
}
