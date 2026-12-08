package moze_intel.projecte.client;

import com.mojang.blaze3d.vertex.PoseStack;
import moze_intel.projecte.PE211;
import moze_intel.projecte.gameObjs.DarkMatterPedestalBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Renders the item stored on the dark matter pedestal, bobbing and spinning above the pedestal. */
public class PedestalRenderer implements BlockEntityRenderer<DarkMatterPedestalBlockEntity, PedestalRenderer.State> {

	public static class State extends BlockEntityRenderState {
		final ItemStackRenderState item = new ItemStackRenderState();
		float rotation;
	}

	private final net.minecraft.client.renderer.item.ItemModelResolver itemModelResolver;

	public PedestalRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(DarkMatterPedestalBlockEntity pedestal, State state, float partialTick,
			Vec3 cameraPos, net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(pedestal, state, partialTick, cameraPos, breakProgress);
		ItemStack stack = pedestal.getInventory().getItem(0);
		state.item.clear();
		if (!stack.isEmpty()) {
			this.itemModelResolver.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED,
					pedestal.getLevel(), null, 0);
			state.rotation = (pedestal.getLevel() == null ? 0.0F : pedestal.getLevel().getGameTime() + partialTick) * 2.0F;
		}
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState cameraState) {
		if (state.item.isEmpty()) {
			return;
		}
		pose.pushPose();
		pose.translate(0.5D, 1.05D, 0.5D);
		pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(state.rotation));
		pose.scale(0.75F, 0.75F, 0.75F);
		state.item.submit(pose, collector, state.lightCoords, 0, 0);
		pose.popPose();
	}
}
