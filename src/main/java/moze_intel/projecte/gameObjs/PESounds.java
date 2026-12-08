package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/**
 * ProjectE sound events imported from the reference jar (sounds.json).
 */
public final class PESounds {

	private PESounds() {
	}

	public static SoundEvent get(String path) {
		return SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("projecte", path));
	}

	public static void play(Level level, BlockPos pos, String path, float volume, float pitch) {
		level.playSound(null, pos, get(path), SoundSource.PLAYERS, volume, pitch);
	}
}
