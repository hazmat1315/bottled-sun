package works.halden.ponder;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.element.InputElementBuilder;
import net.createmod.ponder.api.element.ParrotElement;
import net.createmod.ponder.api.element.ParrotPose;
import net.createmod.ponder.api.element.TextElementBuilder;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.instruction.TickingInstruction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * What the scenes are written in. It is Ponder's own builder with three things added:
 * text that stays up for as long as it takes to read, belts that keep moving while it does,
 * and blocks and items by name, so that a missing one leaves a gap instead of a crash.
 */
public final class Stage {
    public final CreateSceneBuilder b;
    public final SceneBuildingUtil u;
    private final List<Loop> loops = new ArrayList<>();
    private long now;

    /** @param id must be unique in this mod. It is the name of the text in the lang file
     *  @param off how far the base plate starts from the edge of the schematic
     *  @param size width of the base plate */
    public Stage(SceneBuilder scene, SceneBuildingUtil util, String id, String title, int off, int size) {
        b = new CreateSceneBuilder(scene); u = util;
        b.title(id, title); b.configureBasePlate(off, off, size);
    }

    // ---- places
    public BlockPos at(int x, int y, int z) { return u.grid().at(x, y, z); }
    public Vec3 mid(int x, int y, int z) { return u.vector().centerOf(x, y, z); }
    public Vec3 top(int x, int y, int z) { return u.vector().topOf(x, y, z); }
    public Vec3 side(int x, int y, int z, Direction d) { return u.vector().blockSurface(at(x, y, z), d); }
    public Selection box(int x, int y, int z, int X, int Y, int Z) { return u.select().fromTo(x, y, z, X, Y, Z); }
    public Selection one(int x, int y, int z) { return u.select().position(x, y, z); }

    // ---- time
    /** Something that happens again and again while the scene goes on */
    public static final class Loop { private final int every; private long next; private final Runnable what; private boolean on = true; private Loop(int e, long n, Runnable w) { every = e; next = n; what = w; } public void stop() { on = false; } }
    public Loop every(int ticks, Runnable what) { Loop l = new Loop(ticks, now, what); loops.add(l); return l; }
    /** Something that happens once, later, without holding up the scene */
    public void after(int ticks, Runnable what) { Loop[] l = new Loop[1]; l[0] = new Loop(1, now + ticks, () -> { l[0].stop(); what.run(); }); loops.add(l[0]); }
    public void stopAll() { loops.clear(); }
    /** Lets time pass. Every wait in a scene must go through here, or the belts stop */
    public Stage wait(int ticks) {
        long end = now + ticks;
        while (true) {
            loops.removeIf(l -> !l.on);
            long t = end;
            for (Loop l : loops) t = Math.min(t, l.next);
            if (t > now) { b.idle((int) (t - now)); now = t; }
            if (now >= end) return this;
            for (Loop l : List.copyOf(loops)) if (l.on && l.next <= now) { l.next = now + l.every; l.what.run(); }
        }
    }
    static int reading(String s) { return Math.max(60, 34 + 6 * s.trim().split("\\s+").length); }

    // ---- words. No percent signs: the lang system treats them as gaps to fill in
    /** Text pointing at a place. Waits until it has been read. Each one is a stop on the time line */
    public Stage say(Vec3 where, String text) { return say(where, text, null); }
    public Stage say(Vec3 where, String text, PonderPalette colour) { int n = reading(text); TextElementBuilder t = b.overlay().showText(n).text(text).pointAt(where).placeNearTarget().attachKeyFrame(); if (colour != null) t.colored(colour); return wait(n + 12); }
    /** Text about a group of blocks, with a line around them */
    public Stage frame(Selection s, String text, PonderPalette colour) { int n = reading(text); b.overlay().showOutlineWithText(s, n).text(text).pointAt(s.getCenter()).placeNearTarget().colored(colour).attachKeyFrame(); return wait(n + 12); }
    /** A second thought, without its own stop on the time line */
    public Stage also(Vec3 where, String text) { int n = reading(text); b.overlay().showText(n).text(text).pointAt(where).placeNearTarget(); return wait(n + 12); }
    /** Text on its own, in the middle of the screen height. For last lines */
    public Stage tell(String text) { int n = reading(text); b.overlay().showText(n).text(text).independent(20).attachKeyFrame(); return wait(n + 12); }
    /** The mouse symbol, with or without an item. Does not wait */
    public InputElementBuilder click(Vec3 where, int ticks) { return b.overlay().showControls(where, Pointing.DOWN, ticks).rightClick(); }
    public void click(Vec3 where, String item, int ticks) { click(where, ticks).withItem(Things.item(item)); }
    public void done() { b.markAsFinished(); }

    // ---- blocks
    public void plate() { b.showBasePlate(); wait(8); }
    public void show(Selection s, Direction from) { b.world().showSection(s, from); }
    public ElementLink<WorldSectionElement> piece(Selection s, Direction from) { return b.world().showIndependentSection(s, from); }
    public void hide(Selection s, Direction to) { b.world().hideSection(s, to); }
    public void set(BlockPos p, String block, boolean dust) { b.world().setBlock(p, Things.block(block), dust); }
    public void set(Selection s, String block, boolean dust) { b.world().setBlocks(s, Things.block(block), dust); }
    /** Shows a stack of layers one after the other, from the bottom up */
    public void rise(int x, int y, int z, int X, int Y, int Z, int gap) { for (int i = y; i <= Y; i++) { show(box(x, i, z, X, i, Z), Direction.DOWN); wait(gap); } }

    // ---- turning things
    public void speed(Selection s, float rpm) { b.world().setKineticSpeed(s, rpm); }
    /** Turns every kinetic block in the scene to a share of the speed saved in its schematic. 0 stops the lot */
    public void power(Selection s, float share) { b.world().modifyKineticSpeed(s, v -> v * share); }
    /**
     * A belt that carries things into a barrel through a funnel, for as long as the scene goes on.
     * @param from first belt block. @param to last belt block, which has the funnel on top. @param side where the items come from
     */
    public Loop feed(BlockPos from, BlockPos to, Direction side, int every, String... items) {
        int[] n = {0};
        return every(every, () -> {
            if (n[0] > 0) { b.world().removeItemsFromBelt(to); b.world().flapFunnel(to.above(), false); }
            b.world().createItemOnBelt(from, side, Things.item(items[n[0]++ % items.length]));
        });
    }
    /** The other way: a funnel puts things on the belt, and the belt takes them to another funnel or off the edge */
    public Loop drain(BlockPos from, BlockPos to, Direction side, int every, String... items) {
        int[] n = {0};
        return every(every, () -> {
            if (n[0] > 0) { b.world().removeItemsFromBelt(to); if (!to.equals(from)) b.world().flapFunnel(to.above(), false); }
            b.world().flapFunnel(from.above(), true);
            b.world().createItemOnBelt(from, side, Things.item(items[n[0]++ % items.length]));
        });
    }
    /** After a feed or drain has been stopped: takes the last item off its belt */
    public void clear(BlockPos to) { b.world().removeItemsFromBelt(to); }

    // ---- loose items, flying items, birds
    public ElementLink<EntityElement> drop(Vec3 from, Vec3 push, String item) { return b.world().createItemEntity(from, push, Things.item(item)); }
    public void remove(ElementLink<EntityElement> e) { b.world().modifyEntity(e, net.minecraft.world.entity.Entity::discard); }
    /** Any item as a solid thing in the air, as big as you like. It hangs there until it is told to fly or go */
    public ElementLink<EntityElement> prop(Vec3 where, String item, float size) {
        ItemStack stack = Things.item(item);
        return b.world().createEntity(level -> {
            Display.ItemDisplay d = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level);
            CompoundTag t = new CompoundTag(), f = new CompoundTag();
            f.put("left_rotation", floats(0, 0, 0, 1)); f.put("right_rotation", floats(0, 0, 0, 1)); f.put("translation", floats(0, 0, 0)); f.put("scale", floats(size, size, size));
            t.put("transformation", f); t.put("item", stack.save(level.registryAccess()));
            d.load(t); d.setPos(where); d.xo = d.xOld = where.x; d.yo = d.yOld = where.y; d.zo = d.zOld = where.z;
            return d;
        });
    }
    private static ListTag floats(float... v) { ListTag l = new ListTag(); for (float x : v) l.add(FloatTag.valueOf(x)); return l; }
    /** Moves a prop in a straight line. ease 1 is steady, 2 or 3 starts slowly like a rocket, 0.5 slows down at the end */
    public void fly(ElementLink<EntityElement> e, Vec3 from, Vec3 to, int ticks, double ease) {
        b.addInstruction(new TickingInstruction(false, ticks) {
            @Override public void tick(PonderScene scene) {
                super.tick(scene);
                double k = Math.pow((totalTicks - remainingTicks) / (double) totalTicks, ease);
                EntityElement el = scene.resolve(e);
                if (el != null) el.ifPresent(x -> x.setPos(from.lerp(to, k)));
            }
        });
    }
    public ElementLink<ParrotElement> bird(Vec3 where, Supplier<? extends ParrotPose> pose) { return b.special().createBirb(where, pose); }

    // ---- sparks and smoke
    /** @param spread how far from the point, in blocks. @param a how many a tick (0.2 is one every five ticks) */
    public void dust(ParticleOptions p, Vec3 where, double spread, Vec3 push, float a, int ticks) {
        b.effects().emitParticles(where, (level, x, y, z) -> level.addParticle(p, x + jog(spread), y + jog(spread), z + jog(spread), push.x + jog(0.01), push.y, push.z + jog(0.01)), a, ticks);
    }
    private static double jog(double s) { return (Math.random() * 2 - 1) * s; }
    /** Particles over the length of a line, all at once every tick: beams, lightning, rays */
    public void beam(ParticleOptions p, Vec3 from, Vec3 to, float a, int ticks) {
        b.effects().emitParticles(from, (level, x, y, z) -> { Vec3 v = from.lerp(to, Math.random()); level.addParticle(p, v.x, v.y, v.z, 0, 0, 0); }, a, ticks);
    }
    public void yes(BlockPos p) { b.effects().indicateSuccess(p); }
    /** Same block, new state: used for lamps, doors and anything else with a switch */
    public void tweak(BlockPos p, String key, String value) {
        b.world().modifyBlock(p, st -> { var q = st.getBlock().getStateDefinition().getProperty(key); return q == null ? st : turn(st, q, value); }, false);
    }
    private static <T extends Comparable<T>> BlockState turn(BlockState st, net.minecraft.world.level.block.state.properties.Property<T> q, String v) { return q.getValue(v).map(x -> st.setValue(q, x)).orElse(st); }
    /** Spins a shaft that stands on its own */
    public void spin(BlockPos p, float rpm) { b.world().modifyBlockEntity(p, KineticBlockEntity.class, k -> k.setSpeed(rpm)); }
}
