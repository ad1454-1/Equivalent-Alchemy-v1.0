package moze_intel.projecte.client;

import moze_intel.projecte.gameObjs.DarkMatterFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class DarkMatterFurnaceScreen extends ScaledContainerScreen<DarkMatterFurnaceMenu> {

	private static final Identifier DM_TEXTURE = Identifier.fromNamespaceAndPath("projecte", "textures/gui/dmfurnace.png");
	private static final Identifier RM_TEXTURE = Identifier.fromNamespaceAndPath("projecte", "textures/gui/rmfurnace.png");
	private boolean rmFurnace;

	public DarkMatterFurnaceScreen(DarkMatterFurnaceMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, menu.getInputSlots() == 13 ? 209 : 178, 165);
		this.titleLabelX = menu.getInputSlots() == 13 ? 76 : 57;
		this.inventoryLabelX = this.titleLabelX;
		this.inventoryLabelY = (71);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		boolean rm = this.minecraft != null && this.minecraft.level != null
				&& this.minecraft.level.getBlockState(this.menu.getPos()).is(moze_intel.projecte.PE211.RED_MATTER_FURNACE);
		this.rmFurnace = rm;
		Identifier texture = rm ? RM_TEXTURE : DM_TEXTURE;
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
		int burn = (int) ((double) this.menu.getBurnTime() / Math.max(1, this.menu.getBurnTotal()) * (24));
		if (burn > 0) {
			if (this.rmFurnace) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + (88), this.topPos + (34), 210, 14, burn, (16), 256, 256);
			} else {
				graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + (73), this.topPos + (34), 179, 14, burn, (16), 256, 256);
			}
		}
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		// Keep the furnace title, but drop the vanilla "Inventory" label (it overlaps the progress text).
		graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
	}

	@Override
	protected void renderUiForeground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		int percent = this.menu.getProgress() * 100 / Math.max(1, moze_intel.projecte.gameObjs.DarkMatterFurnaceBlockEntity.SMELT_TIME);
		graphics.drawString(this.font, Component.translatable("gui.projecte.progress", percent).getString(), this.leftPos + (82), this.topPos + (56), 0xFFFFFF80, false);
		graphics.drawString(this.font, Component.translatable("gui.projecte.burn", this.menu.getBurnTime(), this.menu.getBurnTotal()).getString(), this.leftPos + (82), this.topPos + (68), 0xFFFF7040, false);
	}
}
