package moze_intel.projecte.gameObjs;

import java.util.List;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Backing container for the nine accessory slots, persisted through {@link AccessoryData}. */
public class AccessoryContainer extends SimpleContainer {

	private final Player player;

	public AccessoryContainer(Player player) {
		super(AccessoryData.SLOTS);
		this.player = player;
		List<ItemStack> saved = AccessoryData.get(player);
		for (int i = 0; i < AccessoryData.SLOTS; i++) {
			this.setItem(i, i < saved.size() ? saved.get(i).copy() : ItemStack.EMPTY);
		}
	}

	@Override
	public void setChanged() {
		super.setChanged();
		if (this.player != null) {
			AccessoryData.save(this.player, this.getItems());
		}
	}

	public Player player() {
		return this.player;
	}
}
