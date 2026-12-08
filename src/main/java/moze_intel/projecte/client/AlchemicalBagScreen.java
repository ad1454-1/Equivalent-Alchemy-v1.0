package moze_intel.projecte.client;

import moze_intel.projecte.gameObjs.AlchemicalBagMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class AlchemicalBagScreen extends ScaledContainerScreen<AlchemicalBagMenu> {

	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("projecte", "textures/gui/alchchest.png");

	public AlchemicalBagScreen(AlchemicalBagMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 255, 230);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		//Same layout as the alchemical chest: no title/inventory labels.
	}
}
