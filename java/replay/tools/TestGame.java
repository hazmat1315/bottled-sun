import java.lang.reflect.*;
import java.util.*;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import works.halden.replay.core.*;

/** Checks the parts that need the game's classes, without starting the game: every block state's name reads back to the same name, and the button finds a free spot. */
public final class TestGame {
    static void ok(boolean b, String what) { if (!b) throw new AssertionError(what); System.out.println("ok   " + what); }

    public static void main(String[] a) throws Exception {
        for (String c : a) { Class<?> k = Class.forName(c, false, TestGame.class.getClassLoader()); k.getDeclaredMethods(); k.getDeclaredFields(); k.getDeclaredConstructors(); }
        ok(true, a.length + " classes load and link");
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Class<?> bc = Class.forName("works.halden.replay.client.Blocks");
        Constructor<?> mk = bc.getDeclaredConstructor(Site.class); mk.setAccessible(true);
        Method of = bc.getDeclaredMethod("of", BlockState.class), parse = bc.getDeclaredMethod("parse", String.class);
        of.setAccessible(true); parse.setAccessible(true);
        Site site = new Site(); Object blocks = mk.newInstance(site);
        int states = 0, bad = 0;
        for (BlockState s : Block.BLOCK_STATE_REGISTRY) {
            states++;
            int p = (int) of.invoke(blocks, s);
            if (p == 0) continue;
            BlockState back = (BlockState) parse.invoke(null, site.pal(p).key());
            if (back == null || (int) of.invoke(blocks, back) != p) { if (bad++ < 5) System.out.println("     " + site.pal(p).key() + " -> " + back); }
        }
        ok(bad == 0, states + " block states become " + site.palette().size() + " names, and every name reads back");
        ok(parse.invoke(null, "gone:machine[facing=up]") == null && parse.invoke(null, "minecraft:furnace[facing=sideways,nonsense=1]") != null, "missing blocks and odd properties are survived");
        // the pause menu, in sizes from tiny to wide
        Method place = Class.forName("works.halden.replay.client.HaldenReplayClient").getDeclaredMethod("place", List.class, int.class, int.class); place.setAccessible(true);
        for (int[] s : new int[][] {{320, 240}, {427, 240}, {480, 270}, {640, 360}, {960, 540}}) for (int extra = 0; extra < 3; extra++) {
            List<AbstractWidget> l = new ArrayList<>();
            int x = s[0] / 2 - 102, y = s[1] / 4 + 8;
            l.add(b(x, y, 204)); for (int r = 1; r < 4; r++) { l.add(b(x, y + r * 24, 98)); l.add(b(x + 106, y + r * 24, 98)); } l.add(b(x, y + 96, 204));
            if (extra > 0) for (int r = 0; r < 5; r++) l.add(b(x + 208, y + r * 24, 20));   // another mod got there first
            if (extra > 1) for (int r = 0; r < 5; r++) l.add(b(x - 24, y + r * 24, 20));
            int[] p = (int[]) place.invoke(null, l, s[0], s[1]);
            boolean hit = p[0] < 0 || p[1] < 0 || p[0] + p[2] > s[0] || p[1] + 20 > s[1];
            for (AbstractWidget w : l) hit |= p[0] < w.getX() + w.getWidth() && w.getX() < p[0] + p[2] && p[1] < w.getY() + w.getHeight() && w.getY() < p[1] + 20;
            if (hit) throw new AssertionError("button overlaps at " + s[0] + "x" + s[1] + " " + Arrays.toString(p));
            System.out.println("     " + s[0] + "x" + s[1] + " with " + extra + " extra columns: " + Arrays.toString(p));
        }
        ok(true, "the button never overlaps");
    }

    static Button b(int x, int y, int w) { return Button.builder(Component.literal("x"), q -> { }).bounds(x, y, w, 20).build(); }
}
