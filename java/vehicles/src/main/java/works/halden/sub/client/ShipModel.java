package works.halden.sub.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import works.halden.sub.HaldenSub;

/** The shuttle and the hauler. Units are pixels, y points down, the nose points to -z, the origin is the ship's pivot. */
public class ShipModel {
    public static final ModelLayerLocation SHUTTLE = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HaldenSub.ID, "shuttle"), "main");
    public static final ModelLayerLocation HAULER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HaldenSub.ID, "hauler"), "main");

    public final ModelPart solid;
    public final ModelPart glow;
    public final ModelPart engine;
    public final ModelPart flame;
    public final ModelPart glass;
    private final ModelPart gear;

    public ShipModel(ModelPart root) {
        solid = root.getChild("solid");
        gear = solid.getChild("gear");
        glow = root.getChild("glow");
        engine = root.getChild("engine");
        flame = root.getChild("flame");
        glass = root.getChild("glass");
    }

    /** gear 1 is down, 0 is up; thrust 1 is full engine, more with boost. */
    public void pose(float gearDown, float thrust, float flicker) {
        gear.visible = gearDown > 0.04F;
        gear.y = -9F * (1F - gearDown);
        flame.visible = thrust > 0.05F;
        flame.getAllParts().filter(p -> p != flame).forEach(p -> p.zScale = Math.max(0.05F, thrust * (0.9F + flicker * 0.2F)));
    }

    private static final class Parts {
        final Shaper s = new Shaper();
        final PartDefinition solid = s.group("solid"), glow = s.group("glow"), engine = s.group("engine"), flame = s.group("flame"), glass = s.group("glass");
        final PartDefinition gear = solid.addOrReplaceChild("gear", net.minecraft.client.model.geom.builders.CubeListBuilder.create(), PartPose.ZERO);

        void flame(float x, float y, float z, float size, float length) {
            s.box(flame, "flame", -size / 2, -size / 2, 0, size, size, length, PartPose.offset(x, y, z));
            s.box(flame, "flamecore", -size / 4, -size / 4, 0, size / 2, size / 2, length * 1.45F, PartPose.offset(x, y, z));
        }

        /** Cushion, back and pedestal for eyes at the given height and depth. */
        void seat(float x, float hips, float eyeZ, float back) {
            s.box(solid, "seat", x - 4.5F, hips, eyeZ - 4F, 9, 2, 9);
            s.box(solid, "seat", x - 4.5F, hips - back, eyeZ + 4.6F, 9, back + 2, 1.5F);
        }
    }

    public static LayerDefinition shuttle() {
        return shuttleParts().s.done();
    }

    public static LayerDefinition hauler() {
        return haulerParts().s.done();
    }

    /** For tools/ModelDump.java. */
    public static java.util.List<String> layout(boolean hauler) {
        return (hauler ? haulerParts() : shuttleParts()).s.layout;
    }

    private static Parts shuttleParts() {
        Parts p = new Parts();
        Shaper s = p.s;
        PartDefinition b = p.solid;
        // hull tub
        s.box(b, "hull", -9, 7, -20, 18, 3, 50);
        s.pair(b, "hull", 9, -1, -19, 2, 10, 48);
        s.pair(b, "stripe", 10.6F, 1.5F, -18, 0.8F, 2, 30);
        s.box(b, "deck", -9, 6, -19, 18, 1, 36);
        // wedge nose
        s.box(b, "hull", -9, 1.5F, -26, 18, 8, 7);
        s.box(b, "hull", -7.5F, 3, -31, 15, 6, 5);
        s.box(b, "trim", -5.5F, 4.5F, -34, 11, 4, 3);
        PartPose hood = PartPose.offsetAndRotation(0, -0.8F, -18.5F, 0.32F, 0, 0);
        s.box(b, "hull", -8.8F, -0.6F, -8.1F, 17.6F, 1.2F, 8.1F, hood);
        s.box(b, "hull", -7.3F, -0.5F, -13.2F, 14.6F, 1.1F, 5.1F, hood);
        s.box(b, "hull", -8.8F, 0, -21.5F, 17.6F, 1.6F, 2.5F);
        // back of the cabin and spine
        s.box(b, "hull", -10, -12, 17.5F, 20, 19, 12);
        s.box(b, "trim", -6, -15.5F, 16.5F, 12, 4, 11);
        s.box(b, "dark", -8, -8, 29.5F, 16, 14, 2.5F);
        s.box(b, "liner", -9, -15, 17, 18, 21, 0.6F);
        // canopy frame and glass
        float side = 0.197F;
        s.pair(b, "trim", 6.4F, -17, -6, 1.4F, 1.4F, 24);
        s.box(b, "trim", -7, -17, -6.8F, 14, 1.2F, 1.4F);
        s.pair(b, "trim", -0.6F, -15.4F, 5, 1.2F, 15.4F, 1.4F, 10, -1, 0, -side);
        PartPose screen = PartPose.offsetAndRotation(0, -1, -19, -0.714F, 0, 0);
        s.box(p.glass, "clear", -7.6F, -19.6F, -0.2F, 15.2F, 19.6F, 0.4F, screen);
        for (int i = -1; i <= 1; i += 2) {
            s.box(b, "trim", -0.7F, -20, -0.6F, 1.4F, 20, 1.4F, PartPose.offsetAndRotation(i * 9.1F, -1, -19, -0.714F, 0, i * -0.1F));
        }
        s.box(p.glass, "glass", -6.6F, -16.4F, -6, 13.2F, 0.4F, 23.5F);
        s.pair(p.glass, "glass", -0.2F, -15.3F, -6, 0.4F, 15.3F, 23.5F, 10, -1, 0, -side);
        s.pair(p.glass, "glass", -0.2F, -10.5F, -10, 0.4F, 10.5F, 4, 10, -1, 0, -side);
        s.pair(p.glass, "glass", -0.2F, -5.5F, -14.5F, 0.4F, 5.5F, 4.5F, 10, -1, 0, -side);
        // cabin
        p.seat(0, 3.6F, -3.2F, 10);
        p.seat(0, 3.6F, 11.2F, 10);
        s.box(b, "dash", -8.5F, -0.8F, -18.5F, 17, 7, 4);
        s.box(b, "dark", -0.7F, 0, -12.5F, 1.4F, 6, 1.4F);
        s.pair(p.glow, "screen", 1.2F, -0.2F, -14.6F, 5.5F, 3.5F, 0.3F);
        // swept wings
        s.pair(b, "hull", 11, 2, 5.5F, 8, 2.6F, 21.5F);
        s.pair(b, "hull", 19, 2.3F, 11, 7, 2, 16);
        s.pair(b, "hull", 26, 2.6F, 14, 5, 1.5F, 13);
        s.swept(b, "hull", 5, 2.15F, 0, 19, 2.2F, 7, 11, 0, -1, 0.611F);
        s.swept(b, "hull", 0, 2.15F, 0, 5, 2.2F, 3, 11, 0, -1, 0.611F);
        s.pair(b, "hull", 11, 2.1F, 2.4F, 5, 2.4F, 4);
        s.swept(b, "trim", 0, 2.6F, -1, 24.2F, 1.3F, 1.2F, 11, 0, -1, 0.611F);
        s.pair(b, "stripe", -0.6F, -9, 15, 1.2F, 13, 12, 31, 4, 0, 0.14F);
        // engine pods on the wings
        for (int i = -1; i <= 1; i += 2) {
            s.pipe(b, "hull", i * 14.5F, -3.2F, 11, 5.4F, 1, 18);
            s.pipe(b, "trim", i * 14.5F, -3.2F, 9.6F, 5.7F, 1.4F, 2);
            s.disc(b, "dark", i * 14.5F, -3.2F, 12, 4.6F, 0.6F);
            s.pipe(b, "dark", i * 14.5F, -3.2F, 29, 4.9F, 1, 3.5F);
            s.disc(p.engine, "engine", i * 14.5F, -3.2F, 29.6F, 4.1F, 0.4F);
            p.flame(i * 14.5F, -3.2F, 30.5F, 5.6F, 13);
        }
        // tail fins in a V
        s.pair(b, "stripe", -0.7F, -15, 18, 1.4F, 15, 10, 7, -10, 0, 0.5F);
        // feet
        s.box(p.gear, "dark", -1, 9, -22, 2, 8, 2);
        s.box(p.gear, "trim", -2.5F, 16.5F, -23.5F, 5, 1.5F, 5);
        s.pair(p.gear, "dark", 11, 4, 18, 2, 13, 2);
        s.pair(p.gear, "trim", 9.5F, 16.5F, 16.5F, 5, 1.5F, 5);
        // mining laser and lights
        s.box(b, "dark", -1.6F, 9.3F, -30, 3.2F, 2.6F, 13);
        s.box(p.glow, "laser", -0.9F, 9.8F, -30.8F, 1.8F, 1.8F, 0.9F);
        s.pair(p.glow, "lamp", 4.6F, 5.2F, -31.5F, 2.4F, 2, 0.6F);
        s.pair(p.glow, "beacon", -0.9F, -10.1F, 19, 1.8F, 1.4F, 3, 31, 4, 0, 0.14F);
        // manoeuvring jets beside the nose
        s.pair(b, "dark", 8.6F, 3, -24.5F, 1.2F, 2.4F, 3.4F);
        return p;
    }

    private static Parts haulerParts() {
        Parts p = new Parts();
        Shaper s = p.s;
        PartDefinition b = p.solid;
        // cab
        s.box(b, "hull", -14, 12, -30, 28, 2.5F, 36);
        s.box(b, "deck", -13, 11.4F, -29, 26, 0.6F, 33);
        s.box(b, "hull", -14, -23.2F, -27.5F, 28, 2.2F, 33.5F);
        s.pair(b, "hull", 13, -4, -30, 2, 16, 36);
        s.pair(b, "hull", 13, -21.2F, -8, 2, 17.2F, 14);
        s.pair(b, "hull", 13, -21.2F, -27.5F, 2, 2.2F, 19.5F);
        s.pair(b, "trim", 13.2F, -21, -9.6F, 2.2F, 17, 1.8F);
        s.pair(p.glass, "glass", 13.8F, -19, -28.5F, 0.4F, 15, 19);
        s.box(b, "hull", -13, -2, -31, 26, 14, 2);
        PartPose rake = PartPose.offsetAndRotation(0, -2, -30.5F, -0.2F, 0, 0);
        s.box(p.glass, "clear", -13, -19.4F, -0.2F, 26, 19.4F, 0.4F, rake);
        s.box(b, "trim", -0.7F, -19.6F, -0.6F, 1.4F, 19.6F, 1.2F, rake);
        s.box(b, "trim", -14.8F, -19.6F, -0.8F, 2, 19.6F, 2, rake);
        s.box(b, "trim", 12.8F, -19.6F, -0.8F, 2, 19.6F, 2, rake);
        s.box(b, "hazard", -15.5F, 7, -33.5F, 31, 6, 3);
        s.box(b, "liner", -13, -21, 3.4F, 26, 33, 0.6F);
        s.box(b, "hull", -13, -21, 4, 26, 33, 2);
        s.box(b, "dash", -13, 0, -29, 26, 8, 4);
        s.box(p.glow, "screen", 1.5F, 0.8F, -25.2F, 10, 4, 0.3F);
        s.box(p.glow, "screen", -11.5F, 0.8F, -25.2F, 10, 4, 0.3F);
        for (int i = -1; i <= 1; i += 2) {
            p.seat(i * 7.2F, -0.4F, -20, 9);
            p.seat(i * 7.2F, -0.4F, -4.8F, 11);
            s.box(b, "dark", i * 7.2F - 2.5F, 1.6F, -22.5F, 5, 10, 5);
            s.box(b, "dark", i * 7.2F - 2.5F, 1.6F, -7.3F, 5, 10, 5);
        }
        // roof clutter
        s.box(b, "dark", -9, -25.5F, -18, 10, 2.4F, 14);
        s.box(b, "trim", 5, -34, -2, 1, 11, 1);
        s.box(p.glow, "beacon", 4.5F, -35.5F, -2.5F, 2, 2, 2);
        // spine, frames and four containers
        s.box(b, "dark", -5, -10, 6, 10, 16, 44);
        for (float z : new float[] {6.2F, 26.4F, 46.6F}) {
            s.box(b, "trim", -18, -14, z, 36, 2, 1.6F);
            s.box(b, "trim", -18, 9, z, 36, 2, 1.6F);
            s.pair(b, "trim", 16, -12, z, 2, 21, 1.6F);
        }
        s.box(b, "boxa", 5, -11.6F, 8, 12, 20.4F, 18.2F);
        s.box(b, "boxb", -17, -11.6F, 8, 12, 20.4F, 18.2F);
        s.box(b, "boxb", 5, -11.6F, 28.2F, 12, 20.4F, 18.2F);
        s.box(b, "boxa", -17, -11.6F, 28.2F, 12, 20.4F, 18.2F);
        // tanks on top
        for (int i = -1; i <= 1; i += 2) {
            s.pipe(b, "tank", i * 7, -18.6F, 9, 4.6F, 1, 36);
            s.disc(b, "trim", i * 7, -18.6F, 8.4F, 4.4F, 0.8F);
            s.disc(b, "trim", i * 7, -18.6F, 44.8F, 4.4F, 0.8F);
        }
        // engine block with four square bells
        s.box(b, "hull", -16, -14, 48.4F, 32, 25, 9);
        s.box(b, "hazard", -16.4F, -4, 49.5F, 32.8F, 4, 6.5F);
        for (int i = -1; i <= 1; i += 2) {
            for (float y : new float[] {-8, 5}) {
                s.box(b, "dark", i * 8.5F - 5, y - 5, 57.4F, 10, 1.4F, 5);
                s.box(b, "dark", i * 8.5F - 5, y + 3.6F, 57.4F, 10, 1.4F, 5);
                s.box(b, "dark", i * 8.5F - 5, y - 3.6F, 57.4F, 1.4F, 7.2F, 5);
                s.box(b, "dark", i * 8.5F + 3.6F, y - 3.6F, 57.4F, 1.4F, 7.2F, 5);
                s.box(p.engine, "engine", i * 8.5F - 3.6F, y - 3.6F, 57.6F, 7.2F, 7.2F, 0.6F);
                p.flame(i * 8.5F, y, 58.4F, 6, 14);
            }
        }
        // radiators, raised like stubby wings, and manoeuvring jets on the shoulders of the cab
        s.pair(b, "dark", 0, -0.5F, 49.6F, 11, 1, 7, 15.5F, -11, 0, -0.45F);
        s.pair(b, "trim", 11, -0.8F, 49.2F, 1.2F, 1.6F, 7.8F, 15.5F, -11, 0, -0.45F);
        s.pair(b, "trim", 15, -16, -3, 1, 6, 6);
        s.pair(b, "dark", 16, -15, -2, 1.4F, 4, 4);
        // feet
        for (float z : new float[] {-24, 40}) {
            s.pair(p.gear, "dark", 11.5F, 9, z, 3, 15, 3);
            s.pair(p.gear, "hazard", 9.5F, 24, z - 2, 7, 2, 7);
        }
        // mining laser and lights
        s.box(b, "dark", -2.2F, 14.4F, -29.6F, 4.4F, 3.4F, 12);
        s.box(p.glow, "laser", -1.2F, 15, -30.5F, 2.4F, 2.2F, 1);
        s.pair(p.glow, "lamp", 9, 8.4F, -34, 4, 3, 0.6F);
        return p;
    }
}
