package moze_intel.projecte.gameObjs;

/**
 * Mirrors the original {@code moze_intel.projecte.gameObjs.blocks.IMatterBlock}: a block made of (and only correctly
 * harvestable by) a given matter tier.
 */
public interface IMatterBlock {

	/** 0 = dark matter, 1 = red matter. */
	int getMatterTier();
}
