package moze_intel.projecte.gameObjs;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Original {@code EntityNovaPrimed}: a primed TNT whose fuse is a quarter of the vanilla 80 ticks (20 ticks) and whose
 * explosion is a {@link NovaExplosion} (no fire, concentrated drops) with a configurable power.
 *
 * <p>Vanilla 1.21.11 made {@code PrimedTnt#explode()} private, so {@code PrimedTntMixin} intercepts it and forwards the
 * explosion to {@link #detonate()}.</p>
 */
public class NovaPrimedEntity extends PrimedTnt {

	private float power = 16.0F;

	public NovaPrimedEntity(EntityType<NovaPrimedEntity> type, Level level) {
		super((EntityType<? extends PrimedTnt>) (EntityType<?>) type, level);
		setupEntity();
	}

	/** Original {@code EntityNovaPrimed#setupEntity}: block state for rendering plus the quarter fuse. */
	private void setupEntity() {
		setFuse(getFuse() / 4);
		setBlockState(novaBlockState());
	}

	public void setPower(float power) {
		this.power = power;
	}

	public float getPower() {
		return this.power;
	}

	private BlockState novaBlockState() {
		return power >= 48.0F ? moze_intel.projecte.PE211.NOVA_CATACLYSM.defaultBlockState()
				: moze_intel.projecte.PE211.NOVA_CATALYST.defaultBlockState();
	}

	@Override
	public void setBlockState(BlockState state) {
		super.setBlockState(state);
	}

	/** Called from {@code PrimedTntMixin} instead of the vanilla explosion. */
	public void detonate() {
		if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
			NovaExplosion.create(serverLevel, this, getX(), getY(0.0625D), getZ(), power);
		}
		discard();
	}
}
