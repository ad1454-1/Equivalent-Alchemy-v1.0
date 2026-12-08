package moze_intel.projecte.client;

import moze_intel.projecte.PE211;
import moze_intel.projecte.gameObjs.EternalDensityMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class EternalDensityScreen extends ScaledContainerScreen<EternalDensityMenu> {

	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("projecte", "textures/gui/eternal_density.png");
	private Button listButton;

	public EternalDensityScreen(EternalDensityMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 180, 180);
	}

	@Override
	protected void init() {
		super.init();
		this.listButton = this.addRenderableWidget(Button.builder(listLabel(), button -> {
			if (this.minecraft != null && this.minecraft.gameMode != null) {
				this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, EternalDensityMenu.BUTTON_TOGGLE_LIST);
			}
			button.setMessage(listLabel());
		}).pos(this.leftPos + (62), this.topPos + (4)).size((52), (20)).build());
		this.addRenderableWidget(Button.builder(Component.translatable("gui.projecte.target"), button -> {
			if (this.minecraft != null && this.minecraft.gameMode != null) {
				this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, EternalDensityMenu.BUTTON_CYCLE_TARGET);
			}
		}).pos(this.leftPos + (118), this.topPos + (4)).size((52), (20)).build());
	}

	private Component listLabel() {
		return Component.translatable(this.menu.isWhitelist() ? "gui.projecte.whitelist" : "gui.projecte.blacklist");
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
	}
}
