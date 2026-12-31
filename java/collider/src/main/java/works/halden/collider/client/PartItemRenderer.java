package works.halden.collider.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import works.halden.collider.Kind;
import works.halden.collider.PartItem;
import works.halden.collider.RingShape;

/** The pieces of the ring as items: the same shapes, small and straight. */
final class PartItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** So big that a piece of it is straight. */
    private static final RingShape STRAIGHT = new RingShape(6000, 0);

    PartItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof PartItem item)) return;
        boolean fat = item.kind == Kind.DETECTOR;
        float size = fat ? 0.13F : 0.235F;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.scale(size, size, size);
        pose.translate(-STRAIGHT.radius, 0, 0);
        VertexConsumer out = buffers.getBuffer(RenderType.cutout());
        PoseStack.Pose at = pose.last();
        RingMesh mesh = new RingMesh((t, p, uv, n, tint, bright) -> RingGeometry.quad(out, at, t, p, uv, n, tint, bright, 0, 0, 0, (x, y, z) -> light), STRAIGHT);
        if (fat) mesh.detector(0, 0.3, 1, 1, 0, 0, true, true);
        else mesh.piece(0, item.kind, false, 0, true, true);
        pose.popPose();
    }
}
