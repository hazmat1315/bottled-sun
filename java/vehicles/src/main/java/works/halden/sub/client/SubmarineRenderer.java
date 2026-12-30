package works.halden.sub.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import works.halden.sub.HaldenSub;
import works.halden.sub.HullType;
import works.halden.sub.SubmarineEntity;

public class SubmarineRenderer extends EntityRenderer<SubmarineEntity> {
    private static final ResourceLocation[] SKINS = new ResourceLocation[HullType.values().length];

    static {
        for (HullType hull : HullType.values()) SKINS[hull.ordinal()] = HaldenSub.id("textures/entity/submarine_" + hull.id + ".png");
    }

    private final SubmarineModel model;

    public SubmarineRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.1F;
        this.model = new SubmarineModel(context.bakeLayer(SubmarineModel.LAYER));
    }

    @Override
    public ResourceLocation getTextureLocation(SubmarineEntity sub) {
        return SKINS[sub.hullType().ordinal()];
    }

    @Override
    public void render(SubmarineEntity sub, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft mc = Minecraft.getInstance();
        boolean inside = mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && mc.getCameraEntity().getVehicle() == sub;
        float comfort = inside ? 0.3F : 1F;
        float tilt = Mth.lerp(partial, sub.tiltO, sub.tilt);
        float lean = Mth.lerp(partial, sub.leanO, sub.lean);
        float hurt = Math.max(0F, sub.hurtTime - partial);

        pose.pushPose();
        pose.translate(0F, SubmarineModel.AXIS / 16F, 0F);
        pose.mulPose(Axis.YP.rotationDegrees(180F - yaw));
        pose.mulPose(Axis.XP.rotationDegrees(tilt * comfort));
        pose.mulPose(Axis.ZP.rotationDegrees((-lean + Mth.sin(hurt * 1.6F) * hurt * 0.5F) * comfort));
        pose.scale(-1F, -1F, 1F);

        model.pose(Mth.lerp(partial, sub.propellerO, sub.propeller), tilt, lean);
        ResourceLocation skin = getTextureLocation(sub);
        model.solid.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(skin)), light, OverlayTexture.NO_OVERLAY);
        model.lamps.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(skin)), sub.isVehicle() ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY);
        // keep the sea out of the cabin while the boat floats
        if (sub.isInWater() && !sub.isUnderWater()) {
            model.waterMask.render(pose, buffers.getBuffer(RenderType.waterMask()), light, OverlayTexture.NO_OVERLAY);
        }
        model.glass.render(pose, buffers.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(sub, yaw, partial, pose, buffers, light);
    }
}
