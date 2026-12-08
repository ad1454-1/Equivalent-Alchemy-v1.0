package moze_intel.projecte.client;

import moze_intel.projecte.gameObjs.EnergyCollectorMenu;
import moze_intel.projecte.gameObjs.KleinStarItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class EnergyCollectorScreen extends ScaledContainerScreen<EnergyCollectorMenu> {

	private static final Identifier[] TEXTURES = {
			Identifier.fromNamespaceAndPath("projecte", "textures/gui/collector1.png"),
			Identifier.fromNamespaceAndPath("projecte", "textures/gui/collector2.png"),
			Identifier.fromNamespaceAndPath("projecte", "textures/gui/collector3.png")
	};

	public EnergyCollectorScreen(EnergyCollectorMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, EnergyCollectorMenu.guiWidth(menu.getInputSlots()), 165);
		this.titleLabelX = (8);
		this.titleLabelY = (6);
		this.inventoryLabelX = (8);
		this.inventoryLabelY = (71);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		// Original collector GUI has no title/inventory labels; the texture has no space for them.
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		int tier = 0;
		if (this.minecraft != null && this.minecraft.level != null) {
			var state = this.minecraft.level.getBlockState(this.menu.getPos());
			if (state.is(moze_intel.projecte.PE211.COLLECTOR_MK3)) {
				tier = 2;
			} else if (state.is(moze_intel.projecte.PE211.COLLECTOR_MK2)) {
				tier = 1;
			}
		}
		Identifier texture = TEXTURES[tier];
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
		int bonus = tier == 2 ? 34 : tier == 1 ? 16 : 0;
		int progress = (int) ((double) this.menu.getEmc() / Math.max(1L, this.menu.getMaxEmc()) * (48));
		if (progress > 0) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + 64 + bonus, this.topPos + 18,
					0, 166, progress, (10), 256, 256);
		}
	}








	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		// The port input grid is wider than vanilla; place both readings in the empty area to its right.
		// MK3 also has 16 input slots, so tier must come from capacity, not slot count.
		boolean mk3 = this.menu.getMaxEmc() >= 60_000L;
		int bonus = mk3 ? 34 : this.menu.getInputSlots() >= 12 ? 16 : 0;
		int numbersX = this.leftPos + 70 + bonus + (mk3 ? 26 : 0);
		long displayedEmc = Math.max(0L, Math.min(this.menu.getEmc(), this.menu.getMaxEmc()));
		drawSmall(graphics, Long.toString(displayedEmc), numbersX, this.topPos + 33);
		ItemStack upgrading = this.menu.getSlot(this.menu.getInputSlots()).getItem();
		if (upgrading.getItem() instanceof KleinStarItem) {
			long stored = KleinStarItem.stored(upgrading);
			if (stored > 0) {
				drawSmall(graphics, Long.toString(stored), numbersX, this.topPos + 49);
			}
		}
	}

	private void drawSmall(GuiGraphics graphics, String text, int x, int y) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(0.8F, 0.8F);
		graphics.drawString(this.font, text, 0, 0, 0xFF404040, false);
		graphics.pose().popMatrix();
	}

}