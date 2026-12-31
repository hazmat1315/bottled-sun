package works.halden.replay.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.data.ModelData;
import works.halden.replay.core.Pal;
import works.halden.replay.core.Shape;

/** Real block models and textures for a replay's palette, made when first needed. Render thread only, except for the flags. */
final class Shapes implements Shape.Book {
    private static final int MOST_QUADS = 48;
    private static final Shape NOTHING = new Shape();
    private static final ResourceLocation PLAIN = ResourceLocation.withDefaultNamespace("block/white_concrete");

    private final Pal[] palette;
    private final Shape[] shapes;
    private final TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);

    Shapes(List<Pal> palette) {
        this.palette = palette.toArray(new Pal[0]);
        shapes = new Shape[this.palette.length];
    }

    @Override
    public int flags(int pal) {
        return pal < 1 || pal > palette.length ? Pal.NATURAL : palette[pal - 1].flags();
    }

    @Override
    public Shape of(int pal) {
        if (pal < 1 || pal > shapes.length) return NOTHING;
        Shape s = shapes[pal - 1];
        if (s == null) {
            Pal p = palette[pal - 1];
            try {
                s = make(p, Blocks.parse(p.key()));
            } catch (RuntimeException | LinkageError e) {   // somebody else's model code, called without a world
                Recorder.LOG.debug("Halden Works Replay: no model for {}", p.key(), e);
                s = block(p, null);
            }
            shapes[pal - 1] = s;
        }
        return s;
    }

    private Shape make(Pal p, BlockState state) {
        if (state == null) return block(p, null);
        if ((p.flags() & Pal.FLUID) != 0) return fluid(p, state);
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        RandomSource random = RandomSource.create(42);
        List<List<Shape.Quad>> sides = new ArrayList<>();
        for (int i = 0; i < 6; i++) sides.add(new ArrayList<>());
        List<Shape.Quad> free = new ArrayList<>();
        for (int d = -1; d < 6; d++) {
            random.setSeed(42);
            for (BakedQuad q : model.getQuads(state, d < 0 ? null : Direction.values()[d], random, ModelData.EMPTY, null)) sort(quad(q, state), q.getDirection().ordinal(), sides, free);
        }
        Shape s = new Shape();
        int faces = 0;
        for (int d = 1; d < 6; d++) {
            s.sides[d] = sides.get(d).toArray(new Shape.Quad[0]);
            for (Shape.Quad q : s.sides[d]) if (q.area() > 0.98F) {
                faces++;
                break;
            }
        }
        VoxelShape outline = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        if (faces == 0 && free.isEmpty() && sides.stream().allMatch(List::isEmpty)) return outline.isEmpty() ? NOTHING : boxes(p, state, model, outline);
        free.sort((a, b) -> Float.compare(b.area(), a.area()));
        s.free = (free.size() > MOST_QUADS ? free.subList(0, MOST_QUADS) : free).toArray(new Shape.Quad[0]);
        s.cube = faces == 5;
        s.glass = model.getRenderTypes(state, random, ModelData.EMPTY).contains(RenderType.translucent());
        s.solid = s.cube && !s.glass && state.canOcclude() && Block.isShapeFullBlock(state.getOcclusionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
        s.glow = state.getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) >= 10;
        return s;
    }

    /** Faces that lie on the edge of the block can hide behind a neighbour, whatever the model says. Faces nobody can see from above go. */
    private static void sort(Shape.Quad q, int dir, List<List<Shape.Quad>> sides, List<Shape.Quad> free) {
        int axis = dir < 2 ? 1 : dir < 4 ? 2 : 0;
        float edge = dir % 2, first = q.p()[axis];
        boolean flat = true, onEdge = true;
        for (int i = 0; i < 4; i++) {
            float v = q.p()[i * 3 + axis];
            flat &= Math.abs(v - first) < 0.001F;
            onEdge &= Math.abs(v - edge) < 0.001F;
        }
        if (dir == Shape.DOWN && flat) return;
        if (onEdge) sides.get(dir).add(q);
        else free.add(q);
    }

    private static Shape.Quad quad(BakedQuad q, BlockState state) {
        int[] v = q.getVertices();
        int stride = v.length / 4;
        float[] p = new float[12], uv = new float[8];
        for (int i = 0; i < 4; i++) {
            for (int k = 0; k < 3; k++) p[i * 3 + k] = Float.intBitsToFloat(v[i * stride + k]);
            uv[i * 2] = Float.intBitsToFloat(v[i * stride + 4]);
            uv[i * 2 + 1] = Float.intBitsToFloat(v[i * stride + 5]);
        }
        int rgb = 0xFFFFFF;
        if (q.isTinted()) try {
            rgb = Minecraft.getInstance().getBlockColors().getColor(state, null, null, q.getTintIndex()) & 0xFFFFFF;
        } catch (RuntimeException e) {
            rgb = 0xFFFFFF;   // a tint that needs a world
        }
        return new Shape.Quad(p, uv, rgb, q.isShade() ? q.getDirection().ordinal() : -1);
    }

    private Shape fluid(Pal p, BlockState state) {
        IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(state.getFluidState());
        int tint = p.rgb() == 0x3F76E4 ? 0x3F76E4 : look.getTintColor() & 0xFFFFFF;
        Shape s = new Shape();
        box(s, new AABB(0, 0, 0, 1, 1, 1), atlas.getSprite(look.getStillTexture()), tint, true);
        s.fluid = s.cube = true;
        s.glow = state.getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) >= 10;
        s.glass = !s.glow;
        return s;
    }

    /** For blocks drawn by special renderers: their outline, wearing the texture of their crumbs. */
    private Shape boxes(Pal p, BlockState state, BakedModel model, VoxelShape outline) {
        Shape s = new Shape();
        TextureAtlasSprite skin = model.getParticleIcon(ModelData.EMPTY);
        boolean missing = skin == null || skin.contents().name().equals(MissingTextureAtlasSprite.getLocation());
        List<AABB> parts = outline.toAabbs();
        if (parts.size() > 8) parts = List.of(outline.bounds());
        boolean full = parts.size() == 1 && Block.isShapeFullBlock(outline);
        for (AABB b : parts) box(s, b, missing ? atlas.getSprite(PLAIN) : skin, missing ? p.rgb() : 0xFFFFFF, full);
        s.solid = s.cube = full;
        s.glow = state.getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) >= 10;
        return s;
    }

    /** A block that is no longer in the game keeps its place and its map colour. */
    private Shape block(Pal p, BlockState state) {
        Shape s = new Shape();
        boolean fluid = (p.flags() & Pal.FLUID) != 0;
        box(s, new AABB(0, 0, 0, 1, 1, 1), atlas.getSprite(PLAIN), p.rgb(), true);
        s.solid = s.cube = true;
        s.fluid = fluid;
        return s;
    }

    private static void box(Shape s, AABB b, TextureAtlasSprite skin, int rgb, boolean full) {
        float x0 = (float) b.minX, y0 = (float) b.minY, z0 = (float) b.minZ, x1 = (float) b.maxX, y1 = (float) b.maxY, z1 = (float) b.maxZ;
        Shape.Quad[] q = {
            new Shape.Quad(new float[] {x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0}, uv(skin, x0, z0, x1, z1), rgb, Shape.UP),
            new Shape.Quad(new float[] {x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0}, uv(skin, x0, 1 - y1, x1, 1 - y0), rgb, Shape.NORTH),
            new Shape.Quad(new float[] {x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1}, uv(skin, x0, 1 - y1, x1, 1 - y0), rgb, Shape.SOUTH),
            new Shape.Quad(new float[] {x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1}, uv(skin, z0, 1 - y1, z1, 1 - y0), rgb, Shape.WEST),
            new Shape.Quad(new float[] {x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0}, uv(skin, z0, 1 - y1, z1, 1 - y0), rgb, Shape.EAST)};
        if (full) for (int i = 0; i < 5; i++) s.sides[i + 1] = new Shape.Quad[] {q[i]};
        else {
            Shape.Quad[] all = java.util.Arrays.copyOf(s.free, s.free.length + 5);
            System.arraycopy(q, 0, all, s.free.length, 5);
            s.free = all;
        }
    }

    private static float[] uv(TextureAtlasSprite t, float a, float b, float c, float d) {
        float u0 = t.getU(in(a)), v0 = t.getV(in(b)), u1 = t.getU(in(c)), v1 = t.getV(in(d));
        return new float[] {u0, v0, u0, v1, u1, v1, u1, v0};
    }

    private static float in(float v) {
        return Math.max(0, Math.min(1, v));
    }
}
