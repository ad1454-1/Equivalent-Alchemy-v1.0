package moze_intel.projecte.mixin;

import moze_intel.projecte.gameObjs.NovaBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restores the NeoForge {@code Block#onCaughtFire} behaviour for nova blocks. Vanilla fire only primes blocks that are
 * {@code instanceof TntBlock} inside {@code FireBlock#checkBurnOut}, and the block has already been removed by the time
 * {@code TntBlock#prime} runs. This mixin inspects the neighbour before vanilla burns it: a NovaBlock is never replaced
 * by fire, it is primed with roughly the vanilla TNT odds (ignite 15 / burn 100 → {@code nextInt(chance) < 100}).
 *
 * <p>Target is {@code net.minecraft.class_2358} (FireBlock), {@code checkBurnOut} → intermediary
 * {@code method_10196}.</p>
 */
@Mixin(targets = "net.minecraft.class_2358")
public abstract class FireBlockMixin {

	@Inject(method = "method_10196", at = @At("HEAD"), cancellable = true)
	private void projecte$novaCaughtFire(Level level, BlockPos pos, int chance, RandomSource random, int factor, CallbackInfo ci) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		BlockState state = level.getBlockState(pos);
		if (state.getBlock() instanceof NovaBlock nova) {
			//Never let fire consume/replace the nova block; only prime it, with vanilla TNT's ignite odds
			ci.cancel();
			if (random.nextInt(Math.max(1, chance)) < 100) {
				nova.primeFromFire(serverLevel, pos);
				level.removeBlock(pos, false);
			}
		}
	}
}
