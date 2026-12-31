package works.halden.ponder;

import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

/** What is on a screen inside a scene. Plain display entities, because a monitor's own picture only exists where a server sends one */
public final class Screens {
    private Screens() { }
    public static final int WHITE = 0xF0F0F0, AMBER = 0xFFC04A;

    /** Words on a wall. Not translated, so keep it to things a machine would write. @param bottom middle of the lower edge. @param to the way it faces. @param size 1 is letters a quarter of a block high */
    public static ElementLink<EntityElement> write(Stage s, Vec3 bottom, Direction to, float size, int colour, String text) {
        return s.b.world().createEntity(level -> {
            CompoundTag t = shape(to, size, size, size);
            t.putString("alignment", "left"); t.putInt("line_width", 400); t.putInt("background", 0);
            t.putString("text", Component.Serializer.toJson(Component.literal(text).withColor(colour), level.registryAccess()));
            return put(new Display.TextDisplay(EntityType.TEXT_DISPLAY, level), t, bottom);
        });
    }
    /** The dark glass behind the words. @param middle of the pane */
    public static ElementLink<EntityElement> glass(Stage s, Vec3 middle, Direction to, float width, float height) {
        return s.b.world().createEntity(level -> { CompoundTag t = shape(to, width, height, .01f); t.put("item", Things.item("minecraft:black_concrete").save(level.registryAccess())); return put(new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level), t, middle); });
    }
    private static CompoundTag shape(Direction to, float x, float y, float z) {
        CompoundTag t = new CompoundTag(), f = new CompoundTag(), light = new CompoundTag();
        f.put("left_rotation", floats(0, 0, 0, 1)); f.put("right_rotation", floats(0, 0, 0, 1)); f.put("translation", floats(0, 0, 0)); f.put("scale", floats(x, y, z)); light.putInt("sky", 15); light.putInt("block", 15);
        t.put("transformation", f); t.put("brightness", light); t.put("Rotation", floats(to.toYRot(), 0)); t.putString("billboard", "fixed"); return t;
    }
    private static Display put(Display d, CompoundTag t, Vec3 at) { d.load(t); d.setPos(at); d.xo = d.xOld = at.x; d.yo = d.yOld = at.y; d.zo = d.zOld = at.z; d.yRotO = d.getYRot(); return d; }
    private static ListTag floats(float... v) { ListTag l = new ListTag(); for (float x : v) l.add(FloatTag.valueOf(x)); return l; }
}
