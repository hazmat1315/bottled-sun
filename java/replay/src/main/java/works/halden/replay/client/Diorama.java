package works.halden.replay.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;
import works.halden.replay.core.Camera;
import works.halden.replay.core.Mesher;
import works.halden.replay.core.Rect;
import works.halden.replay.core.Shape;
import works.halden.replay.core.Show;
import works.halden.replay.core.Tile;

/** Draws a show. One vertex buffer for each chunk, redone only when that chunk changes, and one small one for the blocks popping in. */
final class Diorama implements AutoCloseable {
    private static final int TILE_LIMIT = 12_000, TOTAL_LIMIT = 420_000;

    private static final class Mesh {
        VertexBuffer solid, glass;
        int quads;

        void close() {
            if (solid != null) solid.close();
            if (glass != null) glass.close();
            solid = glass = null;
        }
    }

    final Show show;
    private final Mesher mesher;
    private final Long2ObjectOpenHashMap<Mesh> meshes = new Long2ObjectOpenHashMap<>();
    private final ByteBufferBuilder solidBytes = new ByteBufferBuilder(1 << 18), glassBytes = new ByteBufferBuilder(1 << 15);
    private VertexBuffer popSolid, popGlass;
    private int total;

    Diorama(Show show, Shape.Book book) {
        this.show = show;
        mesher = new Mesher(book);
    }

    int quads() {
        return total;
    }

    /** Redraws changed chunks until the time is used up. Returns true when nothing is left to do. */
    boolean build(double millis) {
        long end = System.nanoTime() + (long) (millis * 1e6);
        Rect r = show.rect();
        while (!show.dirty.isEmpty()) {
            long k = show.dirty.removeFirstLong();
            if (r == null || !r.has(Tile.x(k), Tile.z(k))) {
                Mesh gone = meshes.remove(k);
                if (gone != null) {
                    total -= gone.quads;
                    gone.close();
                }
                continue;
            }
            Mesh m = meshes.computeIfAbsent(k, i -> new Mesh());
            total -= m.quads;
            boolean lite = total > TOTAL_LIMIT;
            m.quads = tile(m, k, lite);
            if (m.quads > TILE_LIMIT && !lite) m.quads = tile(m, k, true);
            total += m.quads;
            if (System.nanoTime() > end) return show.dirty.isEmpty();
        }
        return true;
    }

    private int tile(Mesh m, long k, boolean lite) {
        int cx = Tile.x(k), cz = Tile.z(k);
        Pen pen = new Pen(cx * 16, cz * 16, 1);
        int n = mesher.tile(show, cx, cz, lite, pen);
        m.solid = upload(m.solid, pen.solid, VertexBuffer.Usage.STATIC);
        m.glass = upload(m.glass, pen.glass, VertexBuffer.Usage.STATIC);
        return n;
    }

    /** An empty mesh frees the buffer. */
    private static VertexBuffer upload(VertexBuffer to, BufferBuilder from, VertexBuffer.Usage usage) {
        MeshData data = from == null ? null : from.build();
        if (data == null) {
            if (to != null) to.close();
            return null;
        }
        if (to == null) to = new VertexBuffer(usage);
        to.bind();
        to.upload(data);
        VertexBuffer.unbind();
        return to;
    }

    /** Writes quads as vertices relative to a corner of the site, so far away places keep their precision. */
    private final class Pen implements Mesher.Sink {
        private final int ox, oz;
        float size;
        BufferBuilder solid, glass;

        Pen(int ox, int oz, float size) {
            this.ox = ox;
            this.oz = oz;
            this.size = size;
        }

        @Override
        public void quad(boolean g, float x, float y, float z, float sy, Shape.Quad q, float[] s) {
            BufferBuilder b;
            if (g) b = glass != null ? glass : (glass = new BufferBuilder(glassBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR));
            else b = solid != null ? solid : (solid = new BufferBuilder(solidBytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR));
            float[] p = q.p(), uv = q.uv();
            // whole numbers come off first: far from the origin a float has no room for both
            float bx = (int) x - ox, bz = (int) z - oz;
            int rgb = q.rgb();
            for (int i = 0; i < 4; i++) {
                float px = p[i * 3], py = p[i * 3 + 1] * sy, pz = p[i * 3 + 2];
                if (size != 1) {
                    px = 0.5F + (px - 0.5F) * size;
                    py *= size;
                    pz = 0.5F + (pz - 0.5F) * size;
                }
                b.addVertex(bx + px, y + py, bz + pz).setUv(uv[i * 2], uv[i * 2 + 1])
                        .setColor(tone(rgb >> 16, s[i]), tone(rgb >> 8, s[i]), tone(rgb, s[i]), 255);
            }
        }

        private static int tone(int c, float s) {
            return Math.min(255, (int) ((c & 255) * s));
        }
    }

    /** Draws into whatever is bound, for a picture w by h units with y down, using the top viewH of it. Clears depth before and after. */
    void draw(Camera cam, float w, float h, float viewH) {
        Rect r = show.rect();
        if (r == null) return;
        int ox = r.x() * 16, oz = r.z() * 16;
        Pen pen = new Pen(ox, oz, 1);
        for (Show.Popping p : show.pops()) {
            pen.size = show.size(p);
            if (pen.size > 0.02F) mesher.loose(show, p, pen);
        }
        popSolid = upload(popSolid, pen.solid, VertexBuffer.Usage.DYNAMIC);
        popGlass = upload(popGlass, pen.glass, VertexBuffer.Usage.DYNAMIC);

        Matrix4f flat = Camera.flat(w, h), view = cam.view(w, viewH);
        AbstractTexture atlas = Minecraft.getInstance().getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS);
        atlas.setFilter(false, Minecraft.getInstance().options.mipmapLevels().get() > 0);
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        ShaderInstance shader = RenderSystem.getShader();
        if (shader == null) return;
        RenderSystem.clear(256, Minecraft.ON_OSX);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(515);
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        for (Long2ObjectMap.Entry<Mesh> e : meshes.long2ObjectEntrySet()) draw(e.getValue().solid, view, flat, shader, cam, Tile.x(e.getLongKey()) * 16, Tile.z(e.getLongKey()) * 16);
        draw(popSolid, view, flat, shader, cam, ox, oz);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.depthMask(false);
        for (Long2ObjectMap.Entry<Mesh> e : meshes.long2ObjectEntrySet()) draw(e.getValue().glass, view, flat, shader, cam, Tile.x(e.getLongKey()) * 16, Tile.z(e.getLongKey()) * 16);
        draw(popGlass, view, flat, shader, cam, ox, oz);
        VertexBuffer.unbind();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.clear(256, Minecraft.ON_OSX);
    }

    private static void draw(VertexBuffer b, Matrix4f view, Matrix4f flat, ShaderInstance shader, Camera cam, int x, int z) {
        if (b == null || b.isInvalid()) return;
        b.bind();
        b.drawWithShader(new Matrix4f(view).translate((float) (x - cam.middleX()), -cam.middleY(), (float) (z - cam.middleZ())), flat, shader);
    }

    @Override
    public void close() {
        meshes.values().forEach(Mesh::close);
        meshes.clear();
        if (popSolid != null) popSolid.close();
        if (popGlass != null) popGlass.close();
        popSolid = popGlass = null;
        solidBytes.close();
        glassBytes.close();
    }
}
