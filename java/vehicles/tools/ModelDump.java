import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.client.model.geom.ModelPart;
import works.halden.sub.client.ShipModel;
import works.halden.sub.client.SubmarineModel;

/**
 * Writes the baked models as "layer x y z u v nx ny nz" lines, four per quad, for tools/preview.py, and the texture
 * layout of the ships for tools/ships.py. Does not start the game. Usage: ModelDump folder
 */
public class ModelDump {
    public static void main(String[] a) throws Exception {
        Path out = Path.of(a[0]);
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(out.resolve("submarine.txt")))) {
            SubmarineModel m = new SubmarineModel(SubmarineModel.create().bakeRoot());
            m.pose(0.4F, 0F, 0F);
            print(w, "solid", m.solid); print(w, "lamps", m.lamps); print(w, "glass", m.glass);
        }
        for (boolean hauler : new boolean[] {false, true}) {
            String name = hauler ? "hauler" : "shuttle";
            Files.write(out.resolve(name + "_layout.txt"), ShipModel.layout(hauler));
            try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(out.resolve(name + ".txt")))) {
                ShipModel m = new ShipModel((hauler ? ShipModel.hauler() : ShipModel.shuttle()).bakeRoot());
                m.pose(1F, 1F, 0F);
                print(w, "solid", m.solid); print(w, "lamps", m.glow); print(w, "lamps", m.engine);
                print(w, "flame", m.flame); print(w, "glass", m.glass);
            }
        }
    }

    static void print(PrintWriter w, String layer, ModelPart part) {
        part.render(new PoseStack(), new VertexConsumer() {
            float x, y, z, u, v;
            public VertexConsumer addVertex(float x, float y, float z) { this.x = x * 16; this.y = y * 16; this.z = z * 16; return this; }
            public VertexConsumer setColor(int r, int g, int b, int al) { return this; }
            public VertexConsumer setUv(float u, float v) { this.u = u; this.v = v; return this; }
            public VertexConsumer setUv1(int u, int v) { return this; }
            public VertexConsumer setUv2(int u, int v) { return this; }
            public VertexConsumer setNormal(float nx, float ny, float nz) {
                w.printf(Locale.ROOT, "%s %.3f %.3f %.3f %.5f %.5f %.3f %.3f %.3f%n", layer, x, y, z, u, v, nx, ny, nz);
                return this;
            }
        }, 0, 0);
    }
}
