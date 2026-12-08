package moze_intel.projecte.client;

import moze_intel.projecte.gameObjs.RelayMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

public class RelayScreen extends ScaledContainerScreen<RelayMenu> {

	private static final Identifier[] TEXTURES = {
			Identifier.fromNamespaceAndPath("projecte", "textures/gui/relay1.png"),
			Identifier.fromNamespaceAndPath("projecte", "textures/gui/relay2.png"),
			Identifier.fromNamespaceAndPath("projecte", "textures/gui/relay3.png")
	};

	public RelayScreen(RelayMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, RelayMenu.guiWidth(menu.getStorageSize()), RelayMenu.guiHeight(menu.getStorageSize()));
		int tier = menu.getStorageSize() >= 20 ? 2 : menu.getStorageSize() >= 12 ? 1 : 0;
		this.titleLabelX = tier == 2 ? 38 : tier == 1 ? 28 : 10;
		this.titleLabelY = (6);

	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		int tier = 0;
		if (this.minecraft != null && this.minecraft.level != null) {
			var state = this.minecraft.level.getBlockState(this.menu.getPos());
			if (state.is(moze_intel.projecte.PE211.RELAY_MK3)) {
				tier = 2;
			} else if (state.is(moze_intel.projecte.PE211.RELAY_MK2)) {
				tier = 1;
			}
		}
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURES[tier], this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
		int shift = tier == 2 ? 37 : tier == 1 ? 17 : 0;
		int vOffset = tier == 2 ? 195 : tier == 1 ? 183 : 177;
		int barX = tier == 2 ? 105 : tier == 1 ? 86 : 64;
		int progress = (int) ((double) this.menu.getEmc() / Math.max(1L, this.menu.getMaxEmc()) * (102));
		if (progress > 0) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURES[tier], this.leftPos + (barX + shift), this.topPos + (6),
					30, vOffset, progress, (10), 256, 256);
		}
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		int tier = this.menu.getStorageSize() >= 20 ? 2 : this.menu.getStorageSize() >= 12 ? 1 : 0;
		graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
		graphics.drawString(this.font, Long.toString(this.menu.getEmc()), tier == 2 ? 125 : tier == 1 ? 107 : 88,
				tier == 2 ? 39 : tier == 1 ? 25 : 24, 0xFF404040, false);
	}

}
