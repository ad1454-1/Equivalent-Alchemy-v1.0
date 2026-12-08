package moze_intel.projecte.client;

import moze_intel.projecte.gameObjs.AccessoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Nine accessory slots, self-contained (no Curios requirement). */
public class AccessoryScreen extends ScaledContainerScreen<AccessoryMenu> {

	public static final int UI_WIDTH = 176;
	public static final int UI_HEIGHT = 166;
	private static final int TEXTURE_WIDTH = 176;
	private static final int TEXTURE_HEIGHT = 166;

	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("projecte", "textures/gui/accessories.png");

	public AccessoryScreen(AccessoryMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, UI_WIDTH, UI_HEIGHT);
		this.titleLabelX = 8;
		this.titleLabelY = 6;
		this.inventoryLabelY = 72;
	}


	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, UI_WIDTH, UI_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFFFFFFF, false);
		graphics.drawString(this.font, "饰品槽（9）", 8, 62, 0xFF404040, false);
	}
}
