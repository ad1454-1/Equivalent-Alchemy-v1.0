package moze_intel.projecte.client;

/** Last exact EMC balance received from the server. */
public final class ClientEmc {
	private static volatile long value;
	private ClientEmc() {}
	public static void set(long emc) { value = Math.max(0L, emc); }
	public static long get() { return value; }
}
