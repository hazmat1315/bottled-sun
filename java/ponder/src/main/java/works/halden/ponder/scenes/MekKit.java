package works.halden.ponder.scenes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.LoggerFactory;
import works.halden.ponder.ModSection;
import works.halden.ponder.Stage;

/**
 * What the Mekanism scenes have in common. There is no Mekanism code in here: everything is said in the words of the packet the mod sends to its own clients,
 * so a changed version can only leave something undrawn. Every block entity is spoken to inside a try, and the first failure of each kind is logged.
 */
final class MekKit {
    private static final Set<String> TOLD = new HashSet<>();
    final Stage s;
    MekKit(Stage s) { this.s = s; }

    // ---- showing. Mekanism blocks must come through here and not through Stage.show, see ModSection
    ElementLink<WorldSectionElement> show(Selection what, Direction from) { return show(what, from, 0); }
    /** @param spin for rotors: degrees a tick */
    ElementLink<WorldSectionElement> show(Selection what, Direction from, float spin) {
        s.b.addInstruction(scene -> { for (BlockPos p : what) { BlockEntity e = scene.getWorld().getBlockEntity(p); if (e != null) safe(e, () -> { ItemStack i = new ItemStack(e.getBlockState().getBlock()); if (!i.isEmpty()) e.applyComponentsFromItemStack(i); }); } });   // sides set up as they are when a player puts it down
        return ModSection.show(s, what, from, spin);
    }
    void rise(int x, int y, int z, int X, int Y, int Z, int gap) { for (int i = y; i <= Y; i++) { show(s.box(x, i, z, X, i, Z), Direction.DOWN); s.wait(gap); } }
    void hide(ElementLink<WorldSectionElement> e, Direction to) { s.b.world().hideIndependentSection(e, to); }
    void on(BlockPos... ps) { for (BlockPos p : ps) s.tweak(p, "active", "true"); }
    void off(BlockPos... ps) { for (BlockPos p : ps) s.tweak(p, "active", "false"); }

    // ---- telling block entities things
    void sync(BlockPos p, Consumer<CompoundTag> say) {
        s.b.addInstruction(scene -> { BlockEntity e = scene.getWorld().getBlockEntity(p); if (e != null) safe(e, () -> { CompoundTag t = new CompoundTag(); say.accept(t); e.handleUpdateTag(t, scene.getWorld().registryAccess()); }); scene.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw); });
    }
    /** Changes what the end of a pipe does. now: what each side is, in the order down up north south west east. 0 waits, 1 pushes, 2 pulls, 3 shut */
    void ends(BlockPos p, int... now) { sync(p, t -> t.putIntArray("connection", now)); }
    /** Calls a method that takes nothing, if there is one */
    void call(BlockPos p, String method) { s.b.addInstruction(scene -> { BlockEntity e = scene.getWorld().getBlockEntity(p); if (e != null) try { e.getClass().getMethod(method).invoke(e); } catch (ReflectiveOperationException | RuntimeException | LinkageError x) { tell(method, x); } }); }
    void spin(ElementLink<WorldSectionElement> e, float degrees) { s.b.addInstruction(scene -> { if (scene.resolve(e) instanceof ModSection m) m.spin(degrees); }); }
    /** Puts something in a run of pipes, or takes it out. what: "energy", a fluid ("minecraft:water") for pipes, or a chemical for tubes. scale 0 is empty, 1 is full */
    void fill(Selection pipes, String what, float scale) {
        s.b.addInstruction(scene -> {
            UUID id = UUID.randomUUID();
            for (BlockPos p : pipes) { BlockEntity e = scene.getWorld().getBlockEntity(p); if (e != null) safe(e, () -> {
                CompoundTag t = new CompoundTag(); if (scale > 0) t.putUUID("network", id); t.putFloat("scale", scale);
                if (what.equals("energy")) t.putLong("energy", 1); else if (isPipe(e)) t.put("fluid", fluid(what)); else t.putString("chemical", full(what));
                e.handleUpdateTag(t, scene.getWorld().registryAccess());
            }); }
            forget(id);
        });
    }
    private static boolean isPipe(BlockEntity e) { return e.getBlockState().getBlock().getDescriptionId().contains("mechanical_pipe"); }
    /** One mB is enough: how full it looks is said separately, and a tank refuses more than it has room for */
    static CompoundTag fluid(String id) { CompoundTag f = new CompoundTag(); f.putString("id", id); f.putInt("amount", 1); return f; }
    static CompoundTag chemical(String id) { CompoundTag f = new CompoundTag(); f.putString("id", full(id)); f.putLong("amount", 1); return f; }
    private static String full(String id) { return id.contains(":") ? id : "mekanism:" + id; }   // chemicals are neither blocks nor items, so tools/ids.py cannot know them. A name without a mod is one of Mekanism's
    /** Mekanism keeps a list of pipe networks for the real world. Ours must not stay in it */
    private static void forget(UUID id) {
        try { Class<?> c = Class.forName("mekanism.common.lib.transmitter.TransmitterNetworkRegistry"); Object n = c.getMethod("getClientNetwork", UUID.class).invoke(null, id); if (n != null) for (var m : c.getMethods()) if (m.getName().equals("removeClientNetwork")) m.invoke(null, n); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError x) { tell("forgetting a network", x); }
    }
    /** Tells the block that is in charge of a finished structure what is inside it, so that the mod draws it. more: what this kind of structure wants to hear on top */
    void formed(BlockPos master, BlockPos min, BlockPos max, int volume, Consumer<CompoundTag> more) {
        sync(master, t -> { t.putBoolean("rendering", true); t.putBoolean("has_structure", true); t.putInt("volume", volume); t.put("render_location", NbtUtils.writeBlockPos(min.above())); t.put("min", NbtUtils.writeBlockPos(min)); t.put("max", NbtUtils.writeBlockPos(max)); more.accept(t); });
    }
    private static void safe(BlockEntity e, Runnable r) { try { r.run(); } catch (RuntimeException | LinkageError x) { tell(e.getClass().getName(), x); } }
    private static void tell(String what, Throwable x) { if (TOLD.add(what)) LoggerFactory.getLogger("Halden Works Ponders").warn("Mekanism scene: {} did not listen", what, x); }

    // ---- pointing things out
    /** A coloured patch on one side of a block */
    void face(BlockPos p, Direction d, PonderPalette colour, int ticks) {
        AABB b = new AABB(p).deflate(.06); Vec3 n = Vec3.atLowerCornerOf(d.getNormal()).scale(.09);
        AABB f = switch (d.getAxis()) { case X -> b.setMinX(d.getStepX() < 0 ? b.minX : b.maxX).setMaxX(d.getStepX() < 0 ? b.minX : b.maxX); case Y -> b.setMinY(d.getStepY() < 0 ? b.minY : b.maxY).setMaxY(d.getStepY() < 0 ? b.minY : b.maxY); case Z -> b.setMinZ(d.getStepZ() < 0 ? b.minZ : b.maxZ).setMaxZ(d.getStepZ() < 0 ? b.minZ : b.maxZ); };
        s.b.overlay().chaseBoundingBoxOutline(colour, p.toShortString() + d, f.move(n), ticks);
    }

    // ---- things that move
    /** An item that hops from place to place and is something else at every stop: over a row of machines it shows what each of them made of it. One item per stop */
    Stage.Loop hop(int every, int ticks, float size, String[] items, Vec3... stops) {
        return s.every(every, () -> { for (int i = 0; i < items.length; i++) { Vec3 a = stops[i], b = stops[Math.min(i + 1, stops.length - 1)]; String it = items[i]; s.after(i * ticks, () -> { var e = s.prop(a, it, size); s.after(ticks / 3, () -> s.fly(e, a, b, ticks - ticks / 3 - 1, 1)); s.after(ticks - 1, () -> s.remove(e)); }); } });
    }
    /** Items that travel along a run of pipe, again and again */
    Stage.Loop run(int every, int perBlock, float size, String[] items, Vec3... way) {
        int[] n = {0};
        return s.every(every, () -> { String it = items[n[0]++ % items.length]; int at = 0; for (int i = 0; i + 1 < way.length; i++) { Vec3 a = way[i], b = way[i + 1]; int d = Math.max(2, (int) Math.round(a.distanceTo(b) * perBlock)); s.after(at, () -> { var e = s.prop(a, it, size); s.fly(e, a, b, d, 1); s.after(d, () -> s.remove(e)); }); at += d; } });
    }
    /** Mekanism's own laser beam, with sparks along it in case that is ever renamed */
    void laser(Vec3 from, Direction way, double length, float strength, int ticks) {
        s.b.effects().emitParticles(from, (level, x, y, z) -> { ParticleOptions p = beam(way, length, strength); if (p != null) level.addParticle(p, x, y, z, 0, 0, 0); }, 1, ticks);
        s.beam(ParticleTypes.ELECTRIC_SPARK, from, from.add(Vec3.atLowerCornerOf(way.getNormal()).scale(length)), .3f, ticks);
    }
    private static ParticleOptions beam(Direction way, double length, float strength) {
        try { CompoundTag t = new CompoundTag(); t.putString("type", "mekanism:laser"); t.putString("direction", way.getSerializedName()); t.putDouble("distance", length); t.putFloat("energy", strength); return ParticleTypes.CODEC.parse(NbtOps.INSTANCE, t).result().orElse(null); }
        catch (RuntimeException | LinkageError x) { tell("the laser beam", x); return null; }
    }
    /** Steam, gas or smoke puffing out of the top of something */
    Stage.Loop puff(ParticleOptions p, Vec3 at, int every) { return s.every(every, () -> s.dust(p, at, .25, new Vec3(0, .04, 0), .6f, 8)); }
}
