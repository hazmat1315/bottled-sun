package works.halden.sub.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import works.halden.sub.HaldenSub;

/**
 * The hull is a set of octagonal rings made of flat plates around the long axis, so it is hollow and has real windows.
 * Units are pixels, y points down, the nose points to -z and the origin is on the axis of the hull.
 * Texture offsets are shared with tools/textures.py.
 */
public class SubmarineModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HaldenSub.ID, "submarine"), "main");
    /** Height of the hull's axis above the ground, in pixels. */
    public static final float AXIS = 17.5F;

    private static final float TAN = 0.41421356F; // tan 22.5
    private static final float STEP = Mth.PI / 4F;

    public final ModelPart solid;
    public final ModelPart glass;
    public final ModelPart lamps;
    public final ModelPart waterMask;
    private final ModelPart propeller;
    private final ModelPart rudder;
    private final ModelPart finLeft;
    private final ModelPart finRight;

    public SubmarineModel(ModelPart root) {
        solid = root.getChild("solid");
        glass = root.getChild("glass");
        lamps = root.getChild("lamps");
        waterMask = root.getChild("water_mask");
        propeller = solid.getChild("propeller");
        rudder = solid.getChild("rudder");
        finLeft = solid.getChild("fin_left");
        finRight = solid.getChild("fin_right");
    }

    public void pose(float spin, float tilt, float lean) {
        propeller.zRot = spin;
        rudder.yRot = -lean * 0.05F;
        finLeft.xRot = finRight.xRot = -tilt * 0.035F;
    }

    public static LayerDefinition create() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition solid = root.addOrReplaceChild("solid", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition glass = root.addOrReplaceChild("glass", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition lamps = root.addOrReplaceChild("lamps", CubeListBuilder.create(), PartPose.ZERO);

        // the tube: plain plates, two with a porthole, one with a keel
        for (int i = 0; i < 8; i++) {
            int u = i == 2 || i == 6 ? 92 : 0;
            int v = i == 4 ? 34 : 0;
            plate(solid, "tube" + i, i, 16F, -14F, 1F, 32F, u, v);
        }
        ring(solid, "collar_front", 17F, -16F, 2F, 3F, 184, 0);
        ring(solid, "collar_back", 16.6F, 16F, 2F, 2.4F, 184, 6);
        // rounded tail
        face(solid, "tail_step1", 16F, 17.2F, 2.5F, 1F, 124, 34);
        ring(solid, "tail1", 14.5F, 18F, 1F, 3F, 92, 34);
        face(solid, "tail_step2", 14.5F, 20.2F, 3F, 1F, 124, 39);
        ring(solid, "tail2", 12.5F, 21F, 1F, 3F, 92, 39);
        face(solid, "tail_step3", 12.5F, 23.2F, 3.5F, 1F, 124, 44);
        ring(solid, "tail3", 10F, 24F, 1F, 2.5F, 92, 44);
        face(solid, "tail_step4", 10F, 25.7F, 4F, 1F, 124, 49);
        ring(solid, "tail4", 7F, 26.5F, 1F, 2F, 92, 49);
        disc(solid, "tail_cap", 7F, 27.8F, 0.8F, 124, 55, 124, 55);
        // propeller guard
        ring(solid, "guard", 10.5F, 28.5F, 0.8F, 4F, 92, 54);
        for (int i = 0; i < 4; i++) {
            solid.addOrReplaceChild("strut" + i, CubeListBuilder.create().texOffs(210, 72).addBox(-0.5F, -10F, 26.5F, 1F, 3.5F, 4F),
                    PartPose.rotation(0F, 0F, STEP + i * Mth.HALF_PI));
        }
        PartDefinition propeller = solid.addOrReplaceChild("propeller",
                CubeListBuilder.create().texOffs(176, 82).addBox(-2F, -2F, -1.5F, 4F, 4F, 4F), PartPose.offset(0F, 0F, 30F));
        for (int i = 0; i < 4; i++) {
            PartDefinition arm = propeller.addOrReplaceChild("arm" + i, CubeListBuilder.create(), PartPose.rotation(0F, 0F, i * Mth.HALF_PI));
            arm.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(194, 82).addBox(-1.5F, -9F, -0.5F, 3F, 8F, 1F), PartPose.rotation(0F, 0.6F, 0F));
        }
        // fins
        solid.addOrReplaceChild("fin_right", CubeListBuilder.create().texOffs(102, 82).addBox(0F, -0.5F, -4F, 9F, 1F, 9F), PartPose.offset(-23.2F, 8.5F, 11F));
        solid.addOrReplaceChild("fin_left", CubeListBuilder.create().texOffs(102, 82).mirror().addBox(-9F, -0.5F, -4F, 9F, 1F, 9F), PartPose.offset(23.2F, 8.5F, 11F));
        solid.addOrReplaceChild("tail_fin", CubeListBuilder.create().texOffs(142, 82).addBox(-0.5F, -23F, 17F, 1F, 9.5F, 8F), PartPose.ZERO);
        solid.addOrReplaceChild("rudder", CubeListBuilder.create().texOffs(162, 82).addBox(-0.5F, -23F, 0F, 1F, 12F, 4F), PartPose.offset(0F, 0F, 25.2F));
        // skids
        solid.addOrReplaceChild("skid_right", CubeListBuilder.create().texOffs(102, 102).addBox(-9F, 15F, -10F, 2F, 2.5F, 21F), PartPose.ZERO);
        solid.addOrReplaceChild("skid_left", CubeListBuilder.create().texOffs(102, 102).mirror().addBox(7F, 15F, -10F, 2F, 2.5F, 21F), PartPose.ZERO);
        // hatch: four strips across each other make an octagon
        for (int i = 0; i < 4; i++) {
            solid.addOrReplaceChild("hatch" + i, CubeListBuilder.create()
                    .texOffs(150, 102).addBox(-7F, -19.5F - i * 0.02F, -2.9F, 14F, 4F, 5.8F)
                    .texOffs(150, 113).addBox(-6F, -20.5F - i * 0.02F, -2.5F, 12F, 1F, 5F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, i * STEP, 0F));
        }
        solid.addOrReplaceChild("wheel", CubeListBuilder.create().texOffs(196, 102)
                .addBox(-3F, -22F, -0.5F, 6F, 1F, 1F).addBox(-0.5F, -21.5F, -0.5F, 1F, 1.5F, 1F), PartPose.offset(0F, 0F, 6F));
        solid.addOrReplaceChild("wheel_cross", CubeListBuilder.create().texOffs(196, 102)
                .addBox(-3F, -22.02F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(0F, 0F, 6F, 0F, Mth.HALF_PI, 0F));
        // lamps on short arms, at ten past ten
        for (int side = -1; side <= 1; side += 2) {
            String name = side < 0 ? "right" : "left";
            PartPose at = PartPose.offset(side * 14.5F, -14F, -11F);
            solid.addOrReplaceChild("lamp_" + name, CubeListBuilder.create()
                    .texOffs(216, 82).addBox(-2.5F, -2.5F, -3F, 5F, 5F, 5F)
                    .texOffs(202, 92).addBox(side < 0 ? 0F : -3F, 1F, -1.5F, 3F, 3F, 2F), at);
            lamps.addOrReplaceChild("lens_" + name, CubeListBuilder.create().texOffs(216, 94).addBox(-2F, -2F, -3.4F, 4F, 4F, 0.5F), at);
        }
        // the cabin
        solid.addOrReplaceChild("cabin", CubeListBuilder.create()
                .texOffs(0, 68).addBox(-10F, 12F, -13.5F, 20F, 1F, 30F)
                .texOffs(102, 68).addBox(-5F, 7.5F, -9F, 10F, 2F, 9F)
                .texOffs(142, 68).addBox(-5F, -1.5F, 0F, 10F, 11F, 1.5F)
                .texOffs(102, 68).addBox(-5F, 7.5F, 6.5F, 10F, 2F, 9F)
                .texOffs(142, 68).addBox(-5F, -1.5F, 15.5F, 10F, 11F, 1.5F)
                .texOffs(168, 68).addBox(-8F, 4F, -14F, 16F, 8F, 3F)
                .texOffs(210, 68).addBox(-3F, 1.8F, -10.5F, 6F, 1F, 1F)
                .texOffs(210, 72).addBox(-0.5F, 2F, -12F, 1F, 2.5F, 1.5F), PartPose.ZERO);

        // the window: two glass rings and a clear front pane
        ring(glass, "bubble1", 14.6F, -19F, 0.6F, 3F, 184, 11);
        face(glass, "bubble_step", 14.6F, -19F, 2.8F, 0.5F, 184, 22);
        ring(glass, "bubble2", 12F, -21.5F, 0.6F, 2.5F, 184, 15);
        disc(glass, "pane", 12F, -21.9F, 0.4F, 184, 28, 184, 40);

        root.addOrReplaceChild("water_mask", CubeListBuilder.create().addBox(-14.5F, 0F, -14F, 29F, 0.5F, 31F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 128);
    }

    /** One side of an octagon of inner radius r around the z axis. */
    private static void plate(PartDefinition parent, String name, int i, float r, float z, float thick, float length, int u, int v) {
        float w = 2F * r * TAN;
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(-w / 2F, -r, z, w, thick, length), PartPose.rotation(0F, 0F, i * STEP));
    }

    private static void ring(PartDefinition parent, String name, float r, float z, float thick, float length, int u, int v) {
        for (int i = 0; i < 8; i++) plate(parent, name + i, i, r, z, thick, length, u, v);
    }

    /** A flat ring that closes the step between two hull rings. */
    private static void face(PartDefinition parent, String name, float r, float z, float inwards, float thick, int u, int v) {
        float edge = r - 0.05F;
        float w = 2F * edge * TAN;
        for (int i = 0; i < 8; i++) {
            parent.addOrReplaceChild(name + i, CubeListBuilder.create().texOffs(u, v)
                    .addBox(-w / 2F, -edge, z + (i % 2) * 0.02F, w, inwards, thick), PartPose.rotation(0F, 0F, i * STEP));
        }
    }

    private static void disc(PartDefinition parent, String name, float r, float z, float thick, int u, int v, int u2, int v2) {
        float edge = r - 0.05F;
        float w = 2F * edge * TAN;
        for (int i = 0; i < 4; i++) {
            parent.addOrReplaceChild(name + i, CubeListBuilder.create().texOffs(i == 0 ? u : u2, i == 0 ? v : v2)
                    .addBox(-edge, -w / 2F, z + i * 0.02F, 2F * edge, w, thick), PartPose.rotation(0F, 0F, i * STEP));
        }
    }
}
