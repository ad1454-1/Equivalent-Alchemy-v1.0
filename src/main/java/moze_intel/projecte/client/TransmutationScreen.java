package moze_intel.projecte.client;

import moze_intel.projecte.gameObjs.TransmutationMenu;
import moze_intel.projecte.network.SearchPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import moze_intel.projecte.EmcValues;

/**
 * Transmutation table. The texture is 228x196 with the GUI occupying the whole 0..228/0..196 area, and every slot coordinate below is the native texture pixel,
 * so background and contents are drawn by exactly the same transform (see {@link ScaledContainerScreen}).
 */
public class TransmutationScreen extends ScaledContainerScreen<TransmutationMenu> {

	public static final int UI_WIDTH = 228;
	public static final int UI_HEIGHT = 196;

	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("projecte", "textures/gui/transmute.png");
	/** Slightly below native 228x196 so the table/tablet reads at vanilla-inventory scale; all slots scale with it. */
	private static final float UI_SCALE = 1.0F;

	private EditBox searchBox;
	private Button previousButton;
	private Button nextButton;
	private static boolean LOGGED;

	public TransmutationScreen(TransmutationMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, UI_WIDTH, UI_HEIGHT);
		this.titleLabelX = 6;
		this.titleLabelY = 8;
	}

	@Override
	protected void layoutGui() {
		this.uiScale = UI_SCALE;
		this.uiX = Math.round((this.width - this.uiWidth * UI_SCALE) * 0.5F);
		this.uiY = Math.round((this.height - this.uiHeight * UI_SCALE) * 0.5F);
	}
	@Override
	protected void init() {
		super.init();

		this.searchBox = new EditBox(this.font, this.leftPos + 83, this.topPos + 8, 55, 10, Component.empty());
		this.searchBox.setMaxLength(48);
		this.searchBox.setBordered(true);
		this.searchBox.setHint(Component.literal("搜索"));
		this.searchBox.setTextColor(0xFFFFFFFF);
		this.searchBox.setResponder(text -> {
			if (this.minecraft.getConnection() != null) {
				ClientPlayNetworking.send(new SearchPayload(this.menu.containerId, text));
			}
		});
		this.addRenderableWidget(this.searchBox);
		this.previousButton = this.addRenderableWidget(Button.builder(Component.literal("<"), button -> {
			if (this.minecraft != null && this.minecraft.gameMode != null) {
				this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 2);
			}
		}).pos(this.leftPos + 125, this.topPos + 100).size(14, 14).build());
		this.nextButton = this.addRenderableWidget(Button.builder(Component.literal(">"), button -> {
			if (this.minecraft != null && this.minecraft.gameMode != null) {
				this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 3);
			}
		}).pos(this.leftPos + 193, this.topPos + 100).size(14, 14).build());
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (this.previousButton != null) {
			this.previousButton.active = this.menu.hasPreviousPage();
		}
		if (this.nextButton != null) {
			this.nextButton.active = this.menu.hasNextPage();
		}
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, UI_WIDTH, UI_HEIGHT, 256, 256);
	}

	/** Same labels as the original mod: title plus the EMC readout on the left of the inventory. No player inventory title. */
	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		if (!LOGGED) {
			LOGGED = true;
			moze_intel.projecte.PE211.LOGGER.info("[UILABEL] title='{}' width={} at=({},{}) image={}x{} scale={}",
					this.title.getString(), this.font.width(this.title), this.titleLabelX, this.titleLabelY,
					this.imageWidth, this.imageHeight, this.uiScale);
		}
		graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
		graphics.drawString(this.font, "EMC", 6, 92, 0xFFFFD700, true);
		graphics.drawString(this.font, String.format("%,d", this.menu.getEmc()), 6, 102, 0xFFFFD700, true);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.searchBox != null && this.searchBox.isFocused()) {
			return super.keyPressed(event);
		}
		return super.keyPressed(event);
	}
}
