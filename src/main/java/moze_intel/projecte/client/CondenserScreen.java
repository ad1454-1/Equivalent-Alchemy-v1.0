package moze_intel.projecte.client;

import moze_intel.projecte.gameObjs.CondenserMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class CondenserScreen extends ScaledContainerScreen<CondenserMenu> {

	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("projecte", "textures/gui/condenser.png");

	public CondenserScreen(CondenserMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 255, 233);
		this.titleLabelX = (8);
		this.titleLabelY = (6);
		this.inventoryLabelX = (48);
		this.inventoryLabelY = (159);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
		int progress = this.menu.getProgressScaled();
		if (progress > 0) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos + (33), this.topPos + (10), 0, 235, progress, (10), 256, 256);
		}
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		long shown = Math.min(this.menu.getEmc(), this.menu.getRequiredEmc());
		graphics.drawString(this.font, "EMC: " + shown, 140, 10, 0xFF404040, false);
	}
}
