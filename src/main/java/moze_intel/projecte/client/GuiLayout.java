package moze_intel.projecte.client;

/** Shared UI scaling for ProjectE screens (mechanics/data are unchanged). */
public final class GuiLayout {
	public static final float MAX_SCALE = 1.2F;
	public static final float MIN_SCALE = 0.6F;
	private static float scale = MAX_SCALE;

	private GuiLayout() {}

	public static int s(int value) { return Math.round(value * scale); }

	public static float scale() { return scale; }

	/** Fit the widest ProjectE screen inside the current logical window, capped at 1.2x. */
	public static void updateForWidth(int logicalWidth) {
		float fit = (logicalWidth - 12) / 255.0F;
		scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, fit));
	}
}
