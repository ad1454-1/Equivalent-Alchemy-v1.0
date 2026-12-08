package moze_intel.projecte.gameObjs;

import moze_intel.projecte.EmcStore;
import moze_intel.projecte.PE211;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Collector GUI: shows the stored EMC and button 0 collects it into the player's account.
 */
public class EnergyCollectorMenu extends AbstractContainerMenu {

	private final BlockPos pos;
	private final ServerPlayer serverPlayer;
	private final SimpleContainer aux;
	private final SimpleContainer input;
	private final int inputSlots;
	private final ContainerData data;
	private final long maxEmc;

	public EnergyCollectorMenu(int windowId, Inventory inventory, BlockPos pos) {
		this(windowId, inventory, pos, null);
	}

	public EnergyCollectorMenu(int windowId, Inventory inventory, Player player, BlockPos pos) {
		this(windowId, inventory, pos, player instanceof ServerPlayer serverPlayer ? serverPlayer : null);
	}

	private EnergyCollectorMenu(int windowId, Inventory inventory, BlockPos pos, ServerPlayer serverPlayer) {
		super(PE211.ENERGY_COLLECTOR_MENU, windowId);
		this.pos = pos;
		this.serverPlayer = serverPlayer;
		EnergyCollectorBlockEntity collector = collector();
		long maxEmc = collector == null ? 10_000L : collector.getMaxEmc();
		if (collector == null && inventory.player.level().getBlockState(pos).getBlock() instanceof EnergyCollectorBlock block) {
			maxEmc = block.tier().maxEmc;
		}
		this.maxEmc = maxEmc;
		int inputSlots = collector != null ? collector.getInputSlots() : 16;
		if (collector == null && inventory.player.level().getBlockState(pos).getBlock() instanceof EnergyCollectorBlock block) {
			inputSlots = block.tier().inputSlots;
		}
		this.aux = collector != null ? collector.getAux() : new SimpleContainer(3);
		this.inputSlots = inputSlots;
		this.input = collector != null ? collector.getInput() : new SimpleContainer(inputSlots);
		for (int i = 0; i < inputSlots; i++) {
			int columns = Math.max(1, inputSlots / 4);
			int startX = columns == 2 ? 20 : 18;
			this.addSlot(new Slot(this.input, i, startX + (i % columns) * 18, 8 + (i / columns) * 18));
		}
		int columns = Math.max(1, inputSlots / 4);
		int auxX = columns == 2 ? 124 : columns == 3 ? 140 : 158;
		int aux2X = columns == 2 ? 153 : columns == 3 ? 169 : 187;
		this.addSlot(new Slot(this.aux, 0, auxX, 58));
		this.addSlot(new Slot(this.aux, 1, auxX, 13) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});
		this.addSlot(new Slot(this.aux, 2, aux2X, 36));
		int invX = columns == 2 ? 8 : columns == 3 ? 20 : 30;
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(inventory, col + row * 9 + 9,
						invX + col * 18,
						(84 + row * 18)));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(inventory, col,
					invX + col * 18,
					(142)));
		}
		if (serverPlayer != null) {
			this.data = new ContainerData() {
				@Override
				public int get(int index) {
					EnergyCollectorBlockEntity collector = collector();
					long emc = collector == null ? 0L : collector.getEmc();
					return index == 0 ? (int) (emc & 0xFFFFFFFFL) : (int) ((emc >>> 32) & 0xFFFFFFFFL);
				}

				@Override
				public void set(int index, int value) {
				}

				@Override
				public int getCount() {
					return 2;
				}
			};
		} else {
			this.data = new SimpleContainerData(2);
		}
		this.addDataSlots(this.data);
	}

	public BlockPos getPos() {
		return this.pos;
	}

	private EnergyCollectorBlockEntity collector() {
		if (this.serverPlayer == null) {
			return null;
		}
		BlockEntity blockEntity = this.serverPlayer.level().getBlockEntity(this.pos);
		return blockEntity instanceof EnergyCollectorBlockEntity collector ? collector : null;
	}

	public long getMaxEmc() {
		return this.maxEmc;
	}

	public int getInputSlots() {
		return this.inputSlots;
	}

	/** Native GUI width of the tier texture: MK1 190, MK2 215, MK3 233. */
	public static int guiWidth(int inputSlots) {
		int columns = Math.max(1, inputSlots / 4);
		return columns == 2 ? 190 : columns == 3 ? 215 : 233;
	}

	public long getEmc() {
		return (this.data.get(0) & 0xFFFFFFFFL) | ((long) this.data.get(1) << 32);
	}


	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (slot == null || !slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		int machineSlots = this.inputSlots + 3;
		if (index < machineSlots) {
			if (!this.moveItemStackTo(stack, machineSlots, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (stack.getItem() instanceof KleinStarItem
				|| stack.is(moze_intel.projecte.PE211.ALCHEMICAL_COAL) || stack.is(moze_intel.projecte.PE211.MOBIUS_FUEL)
				|| stack.is(moze_intel.projecte.PE211.AETERNALIS_FUEL)) {
			if (!this.moveItemStackTo(stack, this.inputSlots, this.inputSlots + 1, false)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, 0, this.inputSlots, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return copy;
	}

	@Override
	public boolean stillValid(Player player) {
		return player.distanceToSqr(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) < 64.0D;
	}
}
