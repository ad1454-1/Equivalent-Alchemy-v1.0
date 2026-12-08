package moze_intel.projecte.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/** Original {@code EntitySpriteRenderer}: a camera-facing billboard sprite, used by ProjectE projectiles. */
public class SpriteEntityRenderer<T extends Entity> extends EntityRenderer<T, EntityRenderState> {

	private final Identifier texture;

	public SpriteEntityRenderer(EntityRendererProvider.Context context, Identifier texture) {
		super(context);
		this.texture = texture;
	}

	@Override
	public EntityRenderState createRenderState() {
		return new EntityRenderState();
	}

	@Override
	public void submit(EntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState cameraState) {
		pose.pushPose();
		pose.scale(0.5F, 0.5F, 0.5F);
		pose.mulPose(cameraState.orientation);
		collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(this.texture), (entry, consumer) -> {
			vertex(consumer, entry, 0.0F, 0.0F, 0.0F, 1.0F);
			vertex(consumer, entry, 1.0F, 0.0F, 1.0F, 1.0F);
			vertex(consumer, entry, 1.0F, 1.0F, 1.0F, 0.0F);
			vertex(consumer, entry, 0.0F, 1.0F, 0.0F, 0.0F);
		});
		pose.popPose();
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float u, float v) {
		// 1.21.11 entityCutoutNoCull expects color + UV1 + UV2 + normal; a UV-only vertex crashes in VertexFormat validation.
		consumer.addVertex(pose, x - 0.5F, y, 0.0F)
				.setColor(0xFFFFFFFF)
				.setUv(u, v)
				.setUv1(0, 0)
				.setUv2(0, 0)
				.setNormal(pose, 0.0F, 0.0F, 1.0F);
	}
}
