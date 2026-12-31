package works.halden.collider.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import works.halden.collider.Kind;
import works.halden.collider.PartMenu;

/** Injector, Detector and Cryo Pump, in the same painted steel as the desk. */
final class PartScreen extends AbstractContainerScreen<PartMenu> {
    PartScreen(PartMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = PartMenu.WIDTH;
        imageHeight = PartMenu.HEIGHT;
        inventoryLabelY = 73;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        int x = leftPos, y = topPos, w = imageWidth, h = imageHeight;
        g.fill(x, y, x + w, y + h, 0xFF0A0C10);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF59636F);
        g.fill(x + 2, y + 2, x + w - 1, y + h - 1, 0xFF2A3038);
        g.fill(x + 2, y + 2, x + w - 2, y + 15, 0xFF363E48);
        for (Slot s : menu.slots) {
            int a = x + s.x, b = y + s.y;
            g.fill(a - 1, b - 1, a + 17, b + 17, 0xFF0E1216);
            g.fill(a, b, a + 17, b + 17, 0xFF59636F);
            g.fill(a, b, a + 16, b + 16, 0xFF3A424C);
        }
        if (menu.kind == Kind.INJECTOR) { // two arrows, about to meet
            for (int i = 0; i < 5; i++) {
                g.fill(x + 74 + i, y + 38 + i, x + 75 + i, y + 48 - i, 0xFF4CE0C8);
                g.fill(x + 101 - i, y + 38 + i, x + 102 - i, y + 48 - i, 0xFF4CE0C8);
            }
            g.fill(x + 86, y + 40, x + 90, y + 46, 0xFFFFFFFF);
            g.fill(x + 84, y + 42, x + 92, y + 44, 0xFFFFFFFF);
        } else if (menu.kind == Kind.PUMP) {
            FluidStack f = menu.fluid();
            g.fill(x + 78, y + 19, x + 96, y + 70, 0xFF0E1216);
            g.fill(x + 79, y + 20, x + 95, y + 69, 0xFF1C2229);
            if (!f.isEmpty()) {
                int tall = Math.max(1, Math.min(49, f.getAmount() * 49 / 8000)), tint = IClientFluidTypeExtensions.of(f.getFluid()).getTintColor(f);
                var sprite = minecraft.getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(IClientFluidTypeExtensions.of(f.getFluid()).getStillTexture(f));
                g.enableScissor(x + 79, y + 69 - tall, x + 95, y + 69);
                for (int i = 0; i < 4; i++) g.blit(x + 79, y + 53 - i * 16, 0, 16, 16, sprite, (tint >> 16 & 255) / 255F, (tint >> 8 & 255) / 255F, (tint & 255) / 255F, 1F);
                g.disableScissor();
            }
            g.fill(x + 108, y + 32, x + 164, y + 40, 0xFF0E1216);
            g.fill(x + 109, y + 33, x + 163, y + 39, 0xFF1C2229);
            g.fill(x + 109, y + 33, x + 109 + Math.round(54 * Math.min(1, menu.cold())), y + 39, 0xFF66C8FF);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 5, 0xD8E2E8, false);
        g.drawString(font, playerInventoryTitle, 8, inventoryLabelY, 0x8C9AA6, false);
        if (menu.kind == Kind.PUMP) {
            g.drawString(font, Component.translatable("gui.haldencollider.cold"), 108, 22, 0x8C9AA6, false);
            g.drawString(font, Component.translatable("gui.haldencollider.takes", menu.power()), 108, 44, menu.power() > 0 ? 0x9CD8FF : 0xFFC24A, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
        if (menu.kind != Kind.PUMP) return;
        int x = mouseX - leftPos, y = mouseY - topPos;
        FluidStack f = menu.fluid();
        if (x >= 78 && x < 96 && y >= 19 && y < 70) {
            g.renderTooltip(font, f.isEmpty() ? Component.translatable("gui.haldencollider.tank_empty") : Component.translatable("gui.haldencollider.tank", f.getHoverName(), f.getAmount()), mouseX, mouseY);
        } else if (x >= 108 && x < 164 && y >= 20 && y < 54) {
            g.renderTooltip(font, font.split(Component.translatable("gui.haldencollider.cold.tip"), 180), mouseX, mouseY);
        }
    }
}
