package works.halden.ponder;

import java.util.function.Consumer;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Changes the look of AE2 blocks in the middle of a scene. No AE2 class is touched: it is all done by rewriting the block entity's own data,
 * and AE2 keeps everything a player can see in a tag called "visual". Whatever goes wrong in there costs one picture and nothing else.
 */
public final class Wires {
    private Wires() { }
    private static final String[] PARTS = {"cable", "down", "up", "north", "south", "west", "east"};

    /** Rewrites the data of every AE2 block in a selection */
    public static void edit(Stage s, Selection where, Consumer<CompoundTag> what) {
        s.b.world().modifyBlockEntityNBT(where, BlockEntity.class, t -> {
            if (!t.getString("id").startsWith("ae2")) return;
            try { what.accept(t); } catch (RuntimeException x) { HaldenPonder.LOG.warn("An AE2 block did not want to be repainted", x); }
        }, true);
    }
    private static CompoundTag in(CompoundTag t, String key) { CompoundTag c = t.getCompound(key); t.put(key, c); return c; }

    /** Lights on or off: cables, everything stuck to them, and drives. Full blocks with a switch of their own take Stage.tweak */
    public static void power(Stage s, Selection where, boolean on) {
        edit(s, where, t -> {
            for (String p : PARTS) if (t.contains(p)) in(in(t, p), "visual").putBoolean("powered", on);
            in(t, "visual").putBoolean("online", on);
        });
    }
    /** How many channels a smart cable shows, on every side it is joined on */
    public static void lines(Stage s, Selection where, int n) {
        edit(s, where, t -> { if (t.contains("cable")) { CompoundTag v = in(in(t, "cable"), "visual"); for (Direction d : Direction.values()) if (joined(v, d)) v.putInt(key(d), n); } });
    }
    private static String key(Direction d) { String q = d.getSerializedName(); return "channels" + Character.toUpperCase(q.charAt(0)) + q.substring(1); }
    private static boolean joined(CompoundTag v, Direction d) { return v.getList("connections", 8).contains(StringTag.valueOf(d.getSerializedName())); }
    /** Turns a cable bus that has just been put down with Stage.set into a cable, joined on these sides */
    public static void fresh(Stage s, BlockPos p, String cable, Direction... to) {
        edit(s, s.u.select().position(p), t -> { CompoundTag c = in(t, "cable"), v = in(c, "visual"); c.putString("id", cable); v.putBoolean("powered", true); ListTag l = new ListTag(); for (Direction d : to) l.add(StringTag.valueOf(d.getSerializedName())); v.put("connections", l); });
    }
    /** Joins a cable to what is next to it, or lets go again */
    public static void join(Stage s, BlockPos p, Direction d, boolean on, int channels) {
        edit(s, s.u.select().position(p), t -> {
            CompoundTag v = in(in(t, "cable"), "visual"); ListTag l = v.getList("connections", 8); StringTag me = StringTag.valueOf(d.getSerializedName());
            l.removeIf(me::equals); if (on) l.add(me); v.put("connections", l); v.putInt(key(d), on ? channels : 0);
        });
    }
    /** Sticks a bus or a terminal on a cable. null takes it off */
    public static void stick(Stage s, BlockPos p, Direction d, String part) {
        edit(s, s.u.select().position(p), t -> {
            if (part == null) { t.remove(d.getSerializedName()); return; }
            CompoundTag q = new CompoundTag(), v = new CompoundTag(); q.putString("id", part); v.putBoolean("powered", true); q.put("visual", v); t.put(d.getSerializedName(), q);
        });
    }
    /** Lamp of a level emitter */
    public static void lamp(Stage s, BlockPos p, Direction d, boolean on) { edit(s, s.u.select().position(p), t -> { if (t.contains(d.getSerializedName())) in(in(t, d.getSerializedName()), "visual").putBoolean("on", on); }); }
    /** Puts a cell in a drive. state: empty, not_empty, types_full, full */
    public static void cell(Stage s, BlockPos p, int slot, String item, String state) {
        edit(s, s.u.select().position(p), t -> { CompoundTag c = new CompoundTag(); c.putString("id", item); c.putString("state", state); in(t, "visual").put("cell" + slot, c); });
    }
    /** What lies in a charger or an inscriber. Inscriber: 0 top, 1 bottom, 2 middle, 3 finished. null empties the slot */
    public static void item(Stage s, BlockPos p, int slot, String item) {
        edit(s, s.u.select().position(p), t -> { CompoundTag c = new CompoundTag(); if (item != null) { c.putString("id", item); c.putInt("count", 1); } in(t, "inv").put("item" + slot, c); });
    }
    /** The inscriber comes down once */
    public static void stamp(Stage s, BlockPos p) { edit(s, s.u.select().position(p), t -> in(t, "visual").putBoolean("smash", true)); s.after(16, () -> edit(s, s.u.select().position(p), t -> in(t, "visual").putBoolean("smash", false))); }
    /** Tells a quantum bridge what it is. 16 corner, 32 has its singularity, 64 has power. -1 is nothing at all */
    public static void bridge(Stage s, BlockPos p, int state) { tell(s, p, (byte) state); }
    /** One turn of the crank */
    public static void crank(Stage s, BlockPos p) { tell(s, p, (byte) 0, (byte) 0, (byte) 0, (byte) 18); }
    /** Hands a block entity an update packet, the way a server would */
    private static void tell(Stage s, BlockPos p, byte... packet) {
        s.b.world().modifyBlockEntity(p, BlockEntity.class, be -> {
            if (!be.getClass().getName().startsWith("appeng.") || be.getLevel() == null) return;
            try { CompoundTag t = new CompoundTag(); t.putByteArray("#upd", packet); be.loadWithComponents(t, be.getLevel().registryAccess()); }
            catch (RuntimeException x) { HaldenPonder.LOG.warn("An AE2 block did not understand its update", x); }
        });
    }

    /** An item that slides from place to place and is gone at the end. Does not wait. Returns how long it takes */
    public static int send(Stage s, String item, Vec3... way) {
        ElementLink<EntityElement> e = s.prop(way[0], item, .42f); int t = 0;
        for (int i = 1; i < way.length; i++) {
            Vec3 a = way[i - 1], b = way[i]; int n = Math.max(3, (int) Math.round(a.distanceTo(b) * 5));
            if (t == 0) s.fly(e, a, b, n, 1); else s.after(t, () -> s.fly(e, a, b, n, 1));
            t += n;
        }
        s.after(t + 1, () -> s.remove(e)); return t;
    }
}
