package moze_intel.projecte.client;

import moze_intel.projecte.gameObjs.CondenserMK2BlockEntity;
import moze_intel.projecte.gameObjs.CondenserMK2Menu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class CondenserMK2Screen extends ScaledContainerScreen<CondenserMK2Menu> {

	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("projecte", "textures/gui/condenser_mk2.png");

	public CondenserMK2Screen(CondenserMK2Menu menu, Inventory inventory, Component title) {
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
	protected void renderUiForeground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		graphics.drawString(this.font, Component.translatable("gui.projecte.stored_emc", this.menu.getEmc()).getString(), this.leftPos + (140), this.topPos + (12), 0xFF404040, false);
	}
}
