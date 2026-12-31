package works.halden.ponder;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.createmod.catnip.client.render.model.BakedModelBufferer;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferBuilder;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.createmod.ponder.foundation.element.WorldSectionElementImpl;
import net.createmod.ponder.foundation.instruction.FadeIntoSceneInstruction;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A piece of a scene made of another mod's machines. It looks like an ordinary section, with four differences:
 * pipes and cables know what they are joined to (Ponder itself never asks for model data, so they would all be lonely cubes),
 * nothing in it ticks, so no hum starts and no machine looks for a world that is not there,
 * moving parts and fluids are only drawn when the mod itself would draw them (Ponder does not ask, and a Digital Miner answers with a box 21 blocks wide),
 * and anything that throws is left out from then on, with one line in the log.
 */
@SuppressWarnings("deprecation") // Ponder sets block states on block entities the same way
public final class ModSection extends AnimatedSceneElementBase implements WorldSectionElement {
    private static final Set<String> TOLD = new HashSet<>();
    /** These draw into the real world behind the screen instead of where they are asked to */
    private static final Set<String> NEVER = Set.of("mekanism.client.render.tileentity.RenderEnergyCube", "mekanism.client.render.tileentity.RenderSPS");
    private static final Eye EYE = new Eye();

    private final Selection section;
    private final WorldSectionElementImpl place;   // does the sums for offsets and for what the mouse points at
    private final Map<RenderType, SuperByteBuffer> looks = new HashMap<>();
    private final Set<BlockPos> dead = new HashSet<>();
    private final float start;
    private float spin;
    private float turned, before;

    /** @param spin degrees a tick for the moving parts, round the middle of their own block. 0 for nearly everything */
    public ModSection(Selection s, float spin) { section = s.copy(); place = new WorldSectionElementImpl(section); this.spin = start = spin; }

    /** Shows it the way Stage.show does. The link works with moveSection, rotateSection and hideIndependentSection */
    public static ElementLink<WorldSectionElement> show(Stage s, Selection what, Direction from, float spin) {
        var in = new FadeIntoSceneInstruction<WorldSectionElement>(15, from, new ModSection(what, spin)) { @Override protected Class<WorldSectionElement> getElementClass() { return WorldSectionElement.class; } };
        s.b.addInstruction(in);
        return in.createLink(s.b.getScene());
    }

    @Override public void tick(PonderScene scene) { super.tick(scene); place.setAnimatedOffset(place.getAnimatedOffset(), true); place.setAnimatedRotation(place.getAnimatedRotation(), true); before = turned; turned += spin; }
    @Override public void reset(PonderScene scene) { super.reset(scene); place.reset(scene); looks.clear(); dead.clear(); turned = before = 0; spin = start; }

    public void spin(float degrees) { spin = degrees; }

    // ---- the blocks
    @Override protected void renderLayer(PonderLevel world, MultiBufferSource buffer, RenderType type, GuiGraphics g, float fade, float pt) {
        SuperByteBuffer b = looks.computeIfAbsent(type, t -> look(world, t));
        if (b.isEmpty()) return;
        place.transformMS(b.getTransforms(), pt);
        b.light(lightCoordsFromFade(fade)).renderInto(g.pose(), buffer.getBuffer(type));
    }
    private SuperByteBuffer look(PonderLevel world, RenderType type) {
        SuperByteBufferBuilder out = new SuperByteBufferBuilder(); out.prepare();
        world.setMask(section); world.pushFakeLight(0);
        try { BakedModelBufferer.bufferBlocks(section.iterator(), new Knowing(world), null, true, (t, shade, mesh) -> { if (t == type) out.add(mesh, shade); }); }
        catch (RuntimeException | LinkageError x) { tell("the blocks", x); }
        finally { world.popLight(); world.clearMask(); }
        return out.build();
    }
    /** What a block entity wants its model to know, or nothing */
    public static ModelData data(PonderLevel world, BlockPos p) {
        try { BlockEntity e = world.getBlockEntity(p); if (e == null) return ModelData.EMPTY; e.setBlockState(world.getBlockState(p)); return e.getModelData(); }
        catch (RuntimeException | LinkageError x) { tell(world.getBlockState(p).getBlock().getDescriptionId(), x); return ModelData.EMPTY; }
    }

    // ---- what moves, glows and sloshes
    @Override protected void renderFirst(PonderLevel world, MultiBufferSource buffer, GuiGraphics g, float fade, float pt) {
        BlockEntityRenderDispatcher all = Minecraft.getInstance().getBlockEntityRenderDispatcher();
        if (all != null) parts(all, world, buffer, g.pose(), fade, pt);
    }
    /** Split off so that the test can call it without a screen */
    public void parts(BlockEntityRenderDispatcher all, PonderLevel world, MultiBufferSource buffer, PoseStack at, float fade, float pt) {
        PoseStack base = copy(at); place.transformMS(base, pt);
        // Mekanism leaves out the sides of a fluid that the player cannot see, so it has to be told that the player is over here
        Vector3f d = base.last().pose().invert(new Matrix4f()).transformDirection(new Vector3f(0, 0, 1)); if (!d.isFinite() || d.length() < 1e-6f) d.set(-1, 1, -1); d.normalize(4000);
        Camera real = all.camera; all.camera = EYE; int light = LightTexture.pack((int) (15 * fade), (int) (15 * fade));
        try {
            for (BlockPos p : section) {
                if (dead.contains(p)) continue;
                BlockEntity e = world.getBlockEntity(p); if (e == null) continue;
                BlockEntityRenderer<BlockEntity> r = all.getRenderer(e); if (r == null || NEVER.contains(r.getClass().getName())) continue;
                try {
                    e.setBlockState(world.getBlockState(p)); Vec3 mid = Vec3.atCenterOf(p);
                    if (!r.shouldRender(e, mid)) continue;
                    EYE.at(mid.add(d.x, d.y, d.z)); PoseStack own = copy(base); own.translate(p.getX(), p.getY(), p.getZ());   // its own stack: one that throws half way cannot leave ours crooked
                    if (turned != 0) { own.translate(.5, 0, .5); own.mulPose(com.mojang.math.Axis.YP.rotationDegrees(before + (turned - before) * pt)); own.translate(-.5, 0, -.5); }
                    r.render(e, pt, own, buffer, light, OverlayTexture.NO_OVERLAY);
                } catch (RuntimeException | LinkageError x) { dead.add(p.immutable()); tell(r.getClass().getName(), x); }
            }
        } finally { all.camera = real; }
    }
    private static PoseStack copy(PoseStack a) { PoseStack b = new PoseStack(); b.last().pose().set(a.last().pose()); b.last().normal().set(a.last().normal()); return b; }
    private static void tell(String what, Throwable x) { if (TOLD.add(what)) HaldenPonder.LOG.warn("Ponder leaves out {}", what, x); }
    private static final class Eye extends Camera { void at(Vec3 p) { setPosition(p); } }

    /** The scene's world, except that it answers when a model asks what it is joined to */
    private record Knowing(PonderLevel w) implements BlockAndTintGetter {
        @Override public ModelData getModelData(BlockPos p) { return data(w, p); }
        @Override public float getShade(Direction d, boolean s) { return w.getShade(d, s); }
        @Override public LevelLightEngine getLightEngine() { return w.getLightEngine(); }
        @Override public int getBrightness(net.minecraft.world.level.LightLayer l, BlockPos p) { return w.getBrightness(l, p); }
        @Override public int getBlockTint(BlockPos p, ColorResolver c) { return w.getBlockTint(p, c); }
        @Override public BlockEntity getBlockEntity(BlockPos p) { return w.getBlockEntity(p); }
        @Override public BlockState getBlockState(BlockPos p) { return w.getBlockState(p); }
        @Override public FluidState getFluidState(BlockPos p) { return w.getFluidState(p); }
        @Override public int getHeight() { return w.getHeight(); }
        @Override public int getMinBuildHeight() { return w.getMinBuildHeight(); }
    }

    // ---- the rest is what every section can do
    public Selection blocks() { return section; }
    @Override public void queueRedraw() { looks.clear(); place.queueRedraw(); }
    @Override public void mergeOnto(WorldSectionElement e) { }
    @Override public void set(Selection s) { }
    @Override public void add(Selection s) { }
    @Override public void erase(Selection s) { }
    @Override public void setCenterOfRotation(Vec3 v) { place.setCenterOfRotation(v); }
    @Override public void stabilizeRotation(Vec3 v) { place.stabilizeRotation(v); }
    @Override public void selectBlock(BlockPos p) { place.selectBlock(p); }
    @Override public void resetSelectedBlock() { place.resetSelectedBlock(); }
    @Override public boolean isEmpty() { return false; }
    @Override public void setEmpty() { }
    @Override public void setAnimatedRotation(Vec3 v, boolean force) { place.setAnimatedRotation(v, force); }
    @Override public Vec3 getAnimatedRotation() { return place.getAnimatedRotation(); }
    @Override public void setAnimatedOffset(Vec3 v, boolean force) { place.setAnimatedOffset(v, force); }
    @Override public Vec3 getAnimatedOffset() { return place.getAnimatedOffset(); }
    @Override public Pair<Vec3, BlockHitResult> rayTrace(PonderLevel w, Vec3 a, Vec3 b) { return place.rayTrace(w, a, b); }
}
