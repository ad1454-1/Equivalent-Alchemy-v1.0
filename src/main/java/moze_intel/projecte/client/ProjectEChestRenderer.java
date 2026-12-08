package moze_intel.projecte.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import moze_intel.projecte.gameObjs.AlchemicalChestBlockEntity;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * Chest-shaped renderer for the alchemical chest, condenser MK1 and condenser MK2, ported from the original
 * {@code moze_intel.projecte.rendering.ChestRenderer} (vanilla chest model with the ProjectE texture).
 */
public class ProjectEChestRenderer<T extends BlockEntity & LidBlockEntity>
		implements BlockEntityRenderer<T, ProjectEChestRenderer.State> {

	public static class State extends BlockEntityRenderState {
		float lidAngle;
		float yRot;
	}

	private final ModelPart lid;
	private final ModelPart bottom;
	private final ModelPart lock;
	private final RenderType renderType;

	public ProjectEChestRenderer(BlockEntityRendererProvider.Context context, Identifier texture) {
		ModelPart model = context.bakeLayer(ModelLayers.CHEST);
		this.bottom = model.getChild("bottom");
		this.lid = model.getChild("lid");
		this.lock = model.getChild("lock");
		this.renderType = RenderTypes.entityCutout(texture);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T chest, State state, float partialTick, Vec3 cameraPos,
			net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(chest, state, partialTick, cameraPos, breakProgress);
		state.lidAngle = chest.getOpenNess(partialTick);
		state.yRot = 0.0F;
		if (chest.getLevel() != null && !chest.isRemoved()) {
			BlockState blockState = chest.getLevel().getBlockState(chest.getBlockPos());
			if (blockState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
				Direction facing = blockState.getValue(BlockStateProperties.HORIZONTAL_FACING);
				state.yRot = -facing.toYRot();
			}
		}
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState cameraState) {
		pose.pushPose();
		pose.translate(0.5D, 0.5D, 0.5D);
		pose.mulPose(Axis.YP.rotationDegrees(state.yRot));
		pose.translate(-0.5D, -0.5D, -0.5D);
		float angle = 1.0F - state.lidAngle;
		angle = 1.0F - angle * angle * angle;
		this.lid.xRot = -(angle * Mth.HALF_PI);
		this.lock.xRot = this.lid.xRot;
		collector.submitModelPart(this.lid, pose, this.renderType, state.lightCoords, 0, null);
		collector.submitModelPart(this.lock, pose, this.renderType, state.lightCoords, 0, null);
		collector.submitModelPart(this.bottom, pose, this.renderType, state.lightCoords, 0, null);
		pose.popPose();
	}
}
