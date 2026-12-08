package moze_intel.projecte.gameObjs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared container bridge so vanilla hoppers and other automation can interact with ProjectE machines.
 */
public abstract class AutomatedBlockEntity extends BlockEntity implements Container {

	protected AutomatedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected abstract SimpleContainer automationInventory();

	@Override
	public int getContainerSize() {
		return automationInventory().getContainerSize();
	}

	@Override
	public boolean isEmpty() {
		return automationInventory().isEmpty();
	}

	@Override
	public ItemStack getItem(int slot) {
		return automationInventory().getItem(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		return automationInventory().removeItem(slot, amount);
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return automationInventory().removeItemNoUpdate(slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		automationInventory().setItem(slot, stack);
	}

	@Override
	public void setChanged() {
		super.setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return this.level != null && player.distanceToSqr(this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.5D,
				this.worldPosition.getZ() + 0.5D) <= 64.0D;
	}

	@Override
	public void clearContent() {
		automationInventory().clearContent();
	}

	/**
	 * Original {@code WorldHelper.dropInventory}: every stored stack is thrown out as an item entity at the block
	 * position. Blocks call this from {@code onRemove} so breaking a machine never deletes its contents.
	 */
	public void dropContents() {
		if (this.level != null) {
			dropContainer(this.level, this.worldPosition, automationInventory());
		}
	}

	public static void dropContainer(net.minecraft.world.level.Level level, BlockPos pos, SimpleContainer container) {
		for (int i = 0; i < container.getContainerSize(); i++) {
			ItemStack stack = container.getItem(i);
			if (!stack.isEmpty()) {
				level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level,
						pos.getX(), pos.getY(), pos.getZ(), stack.copy()));
				container.setItem(i, ItemStack.EMPTY);
			}
		}
	}
}
