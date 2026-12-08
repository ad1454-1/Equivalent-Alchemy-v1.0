package moze_intel.projecte.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Base screen that draws its whole GUI - background texture, slots, item icons, labels and widgets - with a single uniform scale, so the background and the
 * contents can never drift apart. Everything inside is positioned in native texture pixels: {@code leftPos} and {@code topPos} are pinned to 0, and the pose is
 * scaled around the GUI origin instead.
 * <p>
 * The GUI uses the native vanilla GUI scale (1 texture pixel = 1 GUI pixel) and is centered in the window, so it matches\n * vanilla inventory/container sizes and JEI's default ingredient-list placement.
 */
public abstract class ScaledContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {

	public static final float MIN_SCALE = 0.5F;
	public static final float MAX_SCALE = 2.0F;

	protected final int uiWidth;
	protected final int uiHeight;
	protected float uiScale = 1.0F;
	protected int uiX;
	protected int uiY;

	protected ScaledContainerScreen(T menu, Inventory inventory, Component title, int uiWidth, int uiHeight) {
		super(menu, inventory, title);
		this.uiWidth = uiWidth;
		this.uiHeight = uiHeight;
		this.imageWidth = uiWidth;
		this.imageHeight = uiHeight;
	}

	@Override
	protected void init() {
		this.layoutGui();
		super.init();
		this.leftPos = this.uiX;
		this.topPos = this.uiY;
	}

	/** One texture pixel is one GUI pixel; the vanilla leftPos/topPos carry the origin. */
	protected void layoutGui() {
		this.uiScale = 1.0F;
		this.uiX = Math.round((this.width - this.uiWidth) * 0.5F);
		this.uiY = Math.round((this.height - this.uiHeight) * 0.5F);
	}

	protected int toUiX(double mouseX) {
		return (int) Math.round(mouseX - this.uiX);
	}

	protected int toUiY(double mouseY) {
		return (int) Math.round(mouseY - this.uiY);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		this.renderUiForeground(graphics, this.toUiX(mouseX), this.toUiY(mouseY), partialTick);
		this.renderTooltip(graphics, mouseX, mouseY);
	}

	/** Drawn after the vanilla screen, in absolute screen coordinates. */
	protected void renderUiForeground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}
}
