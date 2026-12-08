package moze_intel.projecte.util;

/** Compact EMC number formatting: 999 / 1.2K / 1.2M / 1.2B, matching how the original shortens large values. */
public final class EmcFormat {

	private EmcFormat() {
	}

	public static String format(long value) {
		long abs = Math.abs(value);
		if (abs < 1_000L) {
			return Long.toString(value);
		}
		if (abs < 1_000_000L) {
			return trim(value / 1_000.0D) + "K";
		}
		if (abs < 1_000_000_000L) {
			return trim(value / 1_000_000.0D) + "M";
		}
		return trim(value / 1_000_000_000.0D) + "B";
	}

	/** One decimal place, no trailing ".0". */
	private static String trim(double scaled) {
		String text = String.format(java.util.Locale.ROOT, "%.1f", scaled);
		return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
	}

	/** Rounded percentage, clamped to 0..100. */
	public static int percent(long part, long total) {
		if (total <= 0L) {
			return 0;
		}
		long value = Math.round(part * 100.0D / total);
		return (int) Math.max(0L, Math.min(100L, value));
	}
}
