package works.halden.sub.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Builds the ship models out of boxes that only name their material. It hands out the space on the texture by itself and
 * remembers it, and tools/ModelDump.java writes that down for tools/ships.py, which paints it. Equal boxes share paint.
 * After changing a model run tools/ships.sh.
 */
final class Shaper {
    static final int WIDTH = 512;
    static final int HEIGHT = 256;
    private static final float TAN = 0.41421356F; // tan 22.5

    final MeshDefinition mesh = new MeshDefinition();
    final List<String> layout = new ArrayList<>();
    private final Map<String, int[]> placed = new HashMap<>();
    private int x, y, shelf, names;

    PartDefinition group(String name) {
        return mesh.getRoot().addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
    }

    LayerDefinition done() {
        return LayerDefinition.create(mesh, WIDTH, HEIGHT);
    }

    private int[] paint(String material, float w, float h, float d) {
        String key = String.format(Locale.ROOT, "%s %.2f %.2f %.2f", material, w, h, d);
        return placed.computeIfAbsent(key, k -> {
            int wide = Mth.ceil(2 * (w + d)) + 1, high = Mth.ceil(h + d) + 1;
            if (x + wide > WIDTH) {
                x = 0;
                y += shelf;
                shelf = 0;
            }
            int[] at = {x, y};
            x += wide;
            shelf = Math.max(shelf, high);
            if (y + high > HEIGHT) throw new IllegalStateException("the texture is full at " + k);
            layout.add(k + " " + at[0] + " " + at[1]);
            return at;
        });
    }

    void box(PartDefinition in, String material, float x, float y, float z, float w, float h, float d) {
        box(in, material, x, y, z, w, h, d, PartPose.ZERO);
    }

    void box(PartDefinition in, String material, float x, float y, float z, float w, float h, float d, PartPose pose) {
        int[] at = paint(material, w, h, d);
        in.addOrReplaceChild(material + names++, CubeListBuilder.create().texOffs(at[0], at[1]).addBox(x, y, z, w, h, d), pose);
    }

    /** The same box on both sides. The given one is on +x, which is the left wing. */
    void pair(PartDefinition in, String material, float x, float y, float z, float w, float h, float d) {
        pair(in, material, x, y, z, w, h, d, 0, 0, 0, 0);
    }

    /** As above, around a pivot and rolled by the given angle. */
    void pair(PartDefinition in, String material, float x, float y, float z, float w, float h, float d, float px, float py, float pz, float roll) {
        int[] at = paint(material, w, h, d);
        in.addOrReplaceChild(material + names++, CubeListBuilder.create().texOffs(at[0], at[1]).addBox(x, y, z, w, h, d), PartPose.offsetAndRotation(px, py, pz, 0, 0, roll));
        in.addOrReplaceChild(material + names++, CubeListBuilder.create().texOffs(at[0], at[1]).mirror().addBox(-x - w, y, z, w, h, d), PartPose.offsetAndRotation(-px, py, pz, 0, 0, -roll));
    }

    /** A box on both sides that is swept back by the given angle, for the leading edge of a wing. */
    void swept(PartDefinition in, String material, float x, float y, float z, float w, float h, float d, float px, float py, float pz, float sweep) {
        int[] at = paint(material, w, h, d);
        in.addOrReplaceChild(material + names++, CubeListBuilder.create().texOffs(at[0], at[1]).addBox(x, y, z, w, h, d), PartPose.offsetAndRotation(px, py, pz, 0, -sweep, 0));
        in.addOrReplaceChild(material + names++, CubeListBuilder.create().texOffs(at[0], at[1]).mirror().addBox(-x - w, y, z, w, h, d), PartPose.offsetAndRotation(-px, py, pz, 0, sweep, 0));
    }

    /** An octagonal pipe along z with inner radius r. */
    void pipe(PartDefinition in, String material, float cx, float cy, float z, float r, float thick, float length) {
        float w = 2F * r * TAN;
        for (int i = 0; i < 8; i++) {
            box(in, material, -w / 2F, -r, z, w, thick, length, PartPose.offsetAndRotation(cx, cy, 0, 0, 0, i * Mth.PI / 4F));
        }
    }

    /** A filled octagon facing along z. */
    void disc(PartDefinition in, String material, float cx, float cy, float z, float r, float thick) {
        float w = 2F * r * TAN;
        for (int i = 0; i < 4; i++) {
            box(in, material, -r, -w / 2F, z + i * 0.02F, 2F * r, w, thick, PartPose.offsetAndRotation(cx, cy, 0, 0, 0, i * Mth.PI / 4F));
        }
    }
}
