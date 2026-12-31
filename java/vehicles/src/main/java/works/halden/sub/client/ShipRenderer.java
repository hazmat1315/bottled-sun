package works.halden.sub.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import works.halden.sub.HaldenSub;
import works.halden.sub.ShipEntity;
import works.halden.sub.ShipType;

public class ShipRenderer extends EntityRenderer<ShipEntity> {
    /** How much of the banking you feel from the pilot's seat. */
    static final float INSIDE_BANK = 0.3F;

    private final ShipModel model;
    private final ResourceLocation skin;

    public ShipRenderer(EntityRendererProvider.Context context, ShipType type) {
        super(context);
        this.model = new ShipModel(context.bakeLayer(type == ShipType.HAULER ? ShipModel.HAULER : ShipModel.SHUTTLE));
        this.skin = HaldenSub.id("textures/entity/" + type.id + ".png");
        this.shadowRadius = type == ShipType.HAULER ? 2.2F : 1.5F;
    }

    @Override
    public ResourceLocation getTextureLocation(ShipEntity ship) {
        return skin;
    }

    /** Pitch and roll around the pivot. Used for the hull and, from outside, for the people in it. */
    static void attitude(PoseStack pose, ShipEntity ship, float yaw, float partial, float share) {
        float hurt = Math.max(0F, ship.hurtTime - partial);
        pose.mulPose(Axis.YP.rotationDegrees(180F - yaw));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partial, ship.xRotO, ship.getXRot())));
        pose.mulPose(Axis.ZP.rotationDegrees((-Mth.lerp(partial, ship.leanO, ship.lean) + Mth.sin(hurt * 1.6F) * hurt * 0.4F) * share));
    }

    @Override
    public void render(ShipEntity ship, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft mc = Minecraft.getInstance();
        boolean inside = mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && mc.getCameraEntity().getVehicle() == ship;
        float thrust = Mth.lerp(partial, ship.thrustO, ship.thrust);
        float flicker = Mth.sin((ship.tickCount + partial) * 2.7F) * 0.5F + Mth.sin((ship.tickCount + partial) * 4.3F) * 0.5F;

        pose.pushPose();
        pose.translate(0.0, ship.shipType().pivot, 0.0);
        attitude(pose, ship, yaw, partial, inside ? INSIDE_BANK : 1F);
        pose.scale(-1F, -1F, 1F);
        model.pose(Mth.lerp(partial, ship.gearO, ship.gear), thrust, flicker);

        VertexConsumer solid = buffers.getBuffer(RenderType.entityCutoutNoCull(skin));
        model.solid.render(pose, solid, light, OverlayTexture.NO_OVERLAY);
        boolean on = ship.isVehicle() && ship.getFuel() > 0;
        model.glow.render(pose, solid, on ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY);
        float heat = Mth.clamp(thrust, 0F, 1F);
        int tint = FastColor.ARGB32.colorFromFloat(1F, 0.35F + 0.65F * heat, 0.35F + 0.65F * heat, 0.4F + 0.6F * heat);
        model.engine.render(pose, solid, heat > 0.05F ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY, tint);
        if (!inside && thrust > 0.05F) {
            model.flame.render(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(skin)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        model.glass.render(pose, buffers.getBuffer(RenderType.entityTranslucent(skin)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();

        if (ship.beamEnd != null) beam(ship, partial, pose, buffers);
        super.render(ship, yaw, partial, pose, buffers, light);
    }

    /** Two thin crossed ribbons, a wide faint pair and a narrow bright pair. */
    private static void beam(ShipEntity ship, float partial, PoseStack pose, MultiBufferSource buffers) {
        Vec3 from = ship.muzzle();
        Vec3 to = ship.beamEnd.subtract(ship.getPosition(partial));
        Vec3 way = to.subtract(from);
        if (way.lengthSqr() < 0.01) return;
        Vec3 a = way.cross(Math.abs(way.y) > Math.abs(way.x) + Math.abs(way.z) ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        Vec3 b = way.cross(a).normalize();
        float pulse = 0.85F + 0.15F * Mth.sin((ship.tickCount + partial) * 1.9F);
        VertexConsumer out = buffers.getBuffer(RenderType.lightning());
        Matrix4f at = pose.last().pose();
        for (Vec3 side : new Vec3[] {a, b}) {
            ribbon(out, at, from, to, side.scale(0.11 * pulse), 255, 90, 60, 90);
            ribbon(out, at, from, to, side.scale(0.035), 255, 225, 190, 230);
        }
    }

    private static void ribbon(VertexConsumer out, Matrix4f at, Vec3 from, Vec3 to, Vec3 half, int r, int g, int b, int alpha) {
        Vec3[] p = {from.add(half), to.add(half), to.subtract(half), from.subtract(half)};
        for (Vec3 v : p) out.addVertex(at, (float) v.x, (float) v.y, (float) v.z).setColor(r, g, b, alpha);
        for (int i = 3; i >= 0; i--) out.addVertex(at, (float) p[i].x, (float) p[i].y, (float) p[i].z).setColor(r, g, b, alpha);
    }

    /** Tilts a rider with the hull, around the eyes, which is where the seat keeps them. */
    static void tiltRider(PoseStack pose, LivingEntity rider, ShipEntity ship, float partial) {
        float yaw = Mth.rotLerp(partial, ship.yRotO, ship.getYRot());
        float eye = rider.getEyeHeight();
        pose.translate(0F, eye, 0F);
        attitude(pose, ship, yaw, partial, 1F);
        pose.mulPose(Axis.YP.rotationDegrees(yaw - 180F));
        pose.translate(0F, -eye, 0F);
    }
}
