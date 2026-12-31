package works.halden.sub.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;
import works.halden.sub.HaldenCraft;
import works.halden.sub.ShipEntity;
import works.halden.sub.SubmarineEntity;

/** Hull, depth or fuel, speed and height, above the food bar. */
final class GaugeLayer {
    private static final int W = 91;
    private static final int LABEL = 0xFF9FB4BC;
    private static final int GOOD = 0xFFE8F4F2;
    private static final int WARN = 0xFFFFC24A;
    private static final int BAD = 0xFFFF5A48;
    private static final int FUEL = 0xFF7FD8FF;

    private GaugeLayer() {}

    static double speed(HaldenCraft craft) {
        double x = craft.getX() - craft.xo, y = craft.getY() - craft.yo, z = craft.getZ() - craft.zo;
        return Math.sqrt(x * x + y * y + z * z);
    }

    static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        HaldenCraft craft = HaldenSubClient.riding();
        if (craft == null || mc.options.hideGui) return;
        Font font = mc.font;
        int rows = craft instanceof ShipEntity ? 4 : 3;
        int h = 3 + rows * 10;
        int x = g.guiWidth() / 2;
        int y = g.guiHeight() - Math.max(mc.gui.rightHeight, 39) - h - 1;
        boolean blink = (craft.tickCount / 5 & 1) == 0;

        g.fill(x, y, x + W, y + h, 0xA0101C22);
        g.fill(x, y, x + W, y + 1, 0xC0C89B4A);
        g.fill(x, y + h - 1, x + W, y + h, 0xC0C89B4A);

        int hull = craft.getIntegrity();
        int hullColour = hull < HaldenCraft.LEAKING ? (blink ? BAD : WARN) : hull < 70 ? WARN : GOOD;
        bar(g, font, x, y + 3, "hull", hull / 100F, hull + "%", hullColour);

        String speed = Math.round(speed(craft) * 200.0) / 10.0 + " m/s";
        if (craft instanceof SubmarineEntity sub) {
            int depth = Mth.floor(sub.getDepth());
            int rated = sub.getRatedDepth();
            int colour = depth > rated ? (blink ? BAD : WARN) : depth > rated * 0.85 ? WARN : GOOD;
            line(g, font, x, y + 13, "depth", depth + "/" + rated + " m", colour);
            line(g, font, x, y + 23, "speed", speed, GOOD);
        } else if (craft instanceof ShipEntity ship) {
            float left = ship.getFuel() / (float) ship.getMaxFuel();
            int colour = left <= 0F ? (blink ? BAD : WARN) : left < 0.15F ? WARN : FUEL;
            bar(g, font, x, y + 13, "fuel", left, Mth.ceil(left * 100F) + "%", colour);
            line(g, font, x, y + 23, "speed", speed, GOOD);
            line(g, font, x, y + 33, "altitude", Mth.floor(ship.getY()) + " m", GOOD);
        }

        if (HaldenSubClient.ticksAboard < 200 && craft.getControllingPassenger() == mc.player) {
            Component up = mc.options.keyJump.getTranslatedKeyMessage(), down = keyName(HaldenSubClient.DIVE);
            hint(g, font, Component.translatable("hud.haldensub.hint", up, down), x, y - 11);
            if (craft instanceof ShipEntity) {
                hint(g, font, Component.translatable("hud.haldensub.hint_ship", HaldenSubClient.BOOST.getTranslatedKeyMessage(), mc.options.keyAttack.getTranslatedKeyMessage()), x, y - 21);
            }
        }
    }

    /** Macs print "option" on the key that everybody else calls Alt. */
    private static Component keyName(KeyMapping key) {
        boolean option = Minecraft.ON_OSX && key.getKey().getType() == InputConstants.Type.KEYSYM && key.getKey().getValue() == GLFW.GLFW_KEY_LEFT_ALT;
        return option ? Component.translatable("hud.haldensub.option") : key.getTranslatedKeyMessage();
    }

    private static void hint(GuiGraphics g, Font font, Component text, int x, int y) {
        g.drawString(font, text, x + W - font.width(text), y, 0xFFE9D7A8, true);
    }

    private static void bar(GuiGraphics g, Font font, int x, int y, String label, float share, String text, int colour) {
        line(g, font, x, y, label, text, colour);
        g.fill(x + 34, y + 1, x + 62, y + 6, 0xFF26343A);
        g.fill(x + 34, y + 1, x + 34 + Mth.ceil(28 * share), y + 6, colour);
    }

    private static void line(GuiGraphics g, Font font, int x, int y, String label, String text, int colour) {
        g.drawString(font, Component.translatable("hud.haldensub." + label), x + 3, y, LABEL, false);
        g.drawString(font, text, x + W - 3 - font.width(text), y, colour, false);
    }
}
