package works.halden.collider.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import works.halden.collider.CollidingRecipe;
import works.halden.collider.ControllerBlockEntity;
import works.halden.collider.ControllerMenu;

final class ControllerScreen extends AbstractContainerScreen<ControllerMenu> {
    private final DeskPanel panel = new DeskPanel();
    private final List<ItemStack> icons = new ArrayList<>();
    private CollidingRecipe recipe;

    ControllerScreen(ControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = DeskPanel.WIDTH;
        imageHeight = DeskPanel.HEIGHT;
    }

    private void read(ControllerBlockEntity desk, float partial) {
        DeskClient c = DeskClient.of(desk);
        panel.beam = desk.beam;
        panel.top = desk.top;
        panel.need = desk.need;
        panel.kelvin = (float) desk.kelvin;
        panel.heat = desk.heat;
        panel.cooling = desk.cooling;
        panel.progress = desk.progress;
        panel.stored = desk.stored;
        panel.buffer = ControllerBlockEntity.BUFFER;
        panel.draw = desk.draw;
        panel.dial = desk.dial;
        panel.magnets = desk.magnets;
        panel.slots = desk.slots;
        panel.filled = desk.filled;
        panel.start = desk.shape().start;
        panel.across = works.halden.collider.RingShape.across(desk.slots);
        c.showUntil = desk.getLevel().getGameTime() + 600;
        panel.cavities = desk.cavities;
        panel.on = desk.on;
        panel.closed = desk.closed;
        panel.status = desk.statusColour;
        panel.statusText = desk.status.getString();
        panel.track = desk.track;
        panel.clock = c.clockBefore + (c.clock - c.clockBefore) * partial;
        panel.glow = c.glow;
        panel.beamColour = RingRenderer.colour(desk.beam);
        List<DeskPanel.Line> lines = new ArrayList<>();
        for (ControllerBlockEntity.Notice n : desk.notices) lines.add(new DeskPanel.Line(n.text().getString(), n.pos() == null ? "" : n.pos().toShortString().replace(",", "")));
        panel.notices = lines;

        icons.clear();
        recipe = desk.shownRecipe == null || desk.getLevel() == null ? null
                : desk.getLevel().getRecipeManager().byKey(desk.shownRecipe).map(h -> h.value() instanceof CollidingRecipe r ? r : null).orElse(null);
        panel.inputs = panel.results = 0;
        if (recipe == null) return;
        for (SizedIngredient in : recipe.inputs()) {
            ItemStack[] all = in.getItems();
            icons.add(all.length == 0 ? ItemStack.EMPTY : all[(int) (System.currentTimeMillis() / 1000 % all.length)]);
        }
        for (CollidingRecipe.Result r : recipe.results()) if (icons.size() < recipe.inputs().size() + 4) icons.add(r.stack());
        panel.inputs = recipe.inputs().size();
        panel.results = icons.size() - panel.inputs;
    }

    private int hover(double mouseX, double mouseY) {
        double x = mouseX - leftPos, y = mouseY - topPos;
        int b = panel.button(x, y);
        if (b >= 0) return b;
        int n = DeskPanel.notice(x, y);
        return n >= 0 && n < panel.notices.size() ? 10 + n : -1;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        if (menu.desk == null) return;
        read(menu.desk, partial);
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        panel.draw(new DeskPanel.Canvas() {
            @Override
            public void fill(int x0, int y0, int x1, int y1, int argb) {
                g.fill(x0, y0, x1, y1, argb);
            }

            @Override
            public void text(String s, int x, int y, int rgb) {
                g.drawString(font, s, x, y, 0xFF000000 | rgb, false);
            }

            @Override
            public int width(String s) {
                return font.width(s);
            }

            @Override
            public String tr(String key, Object... args) {
                return I18n.get(key, args);
            }

            @Override
            public List<String> wrap(String s, int width) {
                return font.getSplitter().splitLines(s, width, net.minecraft.network.chat.Style.EMPTY).stream().map(net.minecraft.network.chat.FormattedText::getString).toList();
            }

            @Override
            public void item(int icon, int x, int y) {
                g.renderItem(icons.get(icon), x, y);
                g.renderItemDecorations(font, icons.get(icon), x, y);
            }
        }, hover(mouseX, mouseY));
        g.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        ControllerBlockEntity desk = menu.desk;
        if (desk == null) return;
        double x = mouseX - leftPos, y = mouseY - topPos;
        for (int i = 0; i < icons.size(); i++) if (x >= panel.iconX(i) && x < panel.iconX(i) + 16 && y >= DeskPanel.ICON_Y && y < DeskPanel.ICON_Y + 16 && !icons.get(i).isEmpty()) {
            List<Component> lines = new ArrayList<>(getTooltipFromItem(minecraft, icons.get(i)));
            if (i >= panel.inputs && recipe != null) lines.addAll(chances(recipe.results().get(i - panel.inputs)));
            g.renderComponentTooltip(font, lines, mouseX, mouseY);
            return;
        }
        int h = hover(mouseX, mouseY);
        if (h == 1 || h == 2 || x >= DeskPanel.COL && x < DeskPanel.COL + 60 && y >= DeskPanel.DIAL_Y && y < DeskPanel.DIAL_Y + 12) tip(g, "voltage", mouseX, mouseY);
        else if (h >= 10 && h - 10 < desk.notices.size() && desk.notices.get(h - 10).pos() != null) tip(g, "find", mouseX, mouseY);
        else if (x >= DeskPanel.COL && y >= 43 && y < 58) tip(g, "energy", mouseX, mouseY);
        else if (x >= DeskPanel.COL && y >= 61 && y < 76) tip(g, "temperature", mouseX, mouseY);
        else if (x >= 8 && x < 114 && y >= 156 && y < 166) tip(g, "heat", mouseX, mouseY);
    }

    private void tip(GuiGraphics g, String key, int x, int y) {
        g.renderTooltip(font, font.split(Component.translatable("gui.haldencollider." + key + ".tip"), 190), x, y);
    }

    static List<Component> chances(CollidingRecipe.Result r) {
        List<Component> lines = new ArrayList<>();
        if (r.chance() < 1 || r.rare()) lines.add(Component.translatable("gui.haldencollider.chance", DeskPanel.number(r.chance() * 100)).withStyle(ChatFormatting.GOLD));
        if (r.rare()) lines.add(Component.translatable("gui.haldencollider.rare").withStyle(ChatFormatting.LIGHT_PURPLE));
        return lines;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int h = hover(mouseX, mouseY);
        if (menu.desk != null && button == 0 && h >= 0 && minecraft != null && minecraft.gameMode != null) {
            if (h < 10) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, h);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
                return true;
            }
            BlockPos pos = h - 10 < menu.desk.notices.size() ? menu.desk.notices.get(h - 10).pos() : null;
            if (pos != null) {
                DeskClient.of(menu.desk).mark(menu.desk, pos);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), 1.4F));
                onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
