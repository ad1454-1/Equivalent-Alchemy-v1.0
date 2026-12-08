package moze_intel.projecte.client;

import moze_intel.projecte.gameObjs.MercurialEyeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class MercurialEyeScreen extends AbstractContainerScreen<MercurialEyeMenu> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("projecte", "textures/gui/mercurial_eye.png");

	public MercurialEyeScreen(MercurialEyeMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		this.imageWidth = 171;
		this.imageHeight = 134;
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		// Original draws the item title centered below the panel; there is no inventory label.
		graphics.drawString(this.font, this.title,
				(this.imageWidth - this.font.width(this.title)) / 2, this.imageHeight + 4,
				0xFF404040, false);
	}
	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		this.renderTooltip(graphics, mouseX, mouseY);
	}
	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
	}
}
