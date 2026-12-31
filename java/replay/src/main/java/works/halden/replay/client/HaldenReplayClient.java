package works.halden.replay.client;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import works.halden.replay.HaldenReplay;
import works.halden.replay.Inbox;
import works.halden.replay.Marks;

/** The client half: starts a recorder with every world, puts one button in the pause menu. Nothing to set up. */
@Mod(value = HaldenReplay.ID, dist = Dist.CLIENT)
public final class HaldenReplayClient {
    private Recorder recorder;
    private Marks early;

    public HaldenReplayClient() {
        Inbox.marks = m -> {
            early = m;
            if (recorder != null) recorder.marks(m);
        };
        Inbox.line = l -> {
            if (recorder != null) recorder.line(l.text());
        };
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::logout);
        NeoForge.EVENT_BUS.addListener(this::placed);
        NeoForge.EVENT_BUS.addListener((RenderFrameEvent.Post e) -> Exporter.frame());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::pauseMenu);
        // the game leaves with System.exit, which does not wait for anybody
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                Recorder.DISK.submit(() -> { }).get(3, TimeUnit.SECONDS);
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        }, "Halden Works Replay last frame"));
    }

    private void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) return;
        if (recorder == null) {
            boolean local = mc.hasSingleplayerServer();
            Path folder = local ? mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).normalize().resolve(HaldenReplay.ID) : serverFolder(mc);
            recorder = new Recorder(folder, local);
            if (early != null) recorder.marks(early);
        }
        recorder.tick(mc.level, mc.player);
    }

    private static Path serverFolder(Minecraft mc) {
        String name = mc.getCurrentServer() == null ? "realm" : mc.getCurrentServer().ip.toLowerCase(java.util.Locale.ROOT);
        return mc.gameDirectory.toPath().resolve(HaldenReplay.ID).resolve(name.replaceAll("[^a-z0-9._-]", "_").replaceAll("^\\.+", "_"));
    }

    private void logout(ClientPlayerNetworkEvent.LoggingOut e) {
        if (recorder != null) recorder.close();
        recorder = null;
        early = null;
    }

    private void placed(PlayerInteractEvent.RightClickBlock e) {
        if (recorder == null || !e.getLevel().isClientSide() || e.getLevel().dimension() != Level.OVERWORLD || e.getEntity() != Minecraft.getInstance().player || e.getFace() == null) return;
        if (e.getItemStack().getItem() instanceof BlockItem) recorder.placed(e.getPos().relative(e.getFace()));
    }

    // ------------------------------------------------------------------ the button

    private void pauseMenu(ScreenEvent.Init.Post e) {
        if (!(e.getScreen() instanceof PauseScreen screen) || !screen.showsPauseMenu()) return;
        int[] at = place(e.getListenersList(), screen.width, screen.height);
        boolean small = at[2] < 40;
        Component name = Component.translatable("haldenreplay.button");
        e.addListener(Button.builder(small ? Component.literal("\u25B6") : name, b -> Minecraft.getInstance().setScreen(new ReplayScreen(screen, recorder)))
                .bounds(at[0], at[1], at[2], 20).tooltip(Tooltip.create(Component.translatable("haldenreplay.button.tip"))).createNarration(s -> name.copy()).build());
    }

    /** The first free spot: beside the menu, row by row, wide if possible, then a corner. Everything already on the screen is left where it is. */
    static int[] place(List<? extends GuiEventListener> there, int width, int height) {
        int left = width / 2 - 102, right = width / 2 + 102, top = height / 4 + 8;
        for (GuiEventListener l : there) if (l instanceof AbstractWidget w && w.visible && w.getHeight() == 20 && w.getWidth() > 190 && w.getWidth() < 230) {
            left = w.getX();
            right = w.getX() + w.getWidth();
            top = w.getY();
            break;
        }
        for (int wide : new int[] {70, 50, 20}) for (int row = 0; row < 6; row++) for (int side = 0; side < 2; side++) {
            int x = side == 0 ? right + 4 : left - 4 - wide, y = top + row * 24;
            if (free(there, x, y, wide, width, height)) return new int[] {x, y, wide};
        }
        int[][] corners = {{width - 54, 4}, {4, 4}, {width - 54, height - 24}, {4, height - 24}};
        for (int[] c : corners) if (free(there, c[0], c[1], 50, width, height)) return new int[] {c[0], c[1], 50};
        return new int[] {width - 24, 4, 20};
    }

    private static boolean free(List<? extends GuiEventListener> there, int x, int y, int w, int width, int height) {
        if (x < 2 || y < 2 || x + w > width - 2 || y + 20 > height - 2) return false;
        for (GuiEventListener l : there) if (l instanceof AbstractWidget o && o.visible && x < o.getX() + o.getWidth() + 2 && o.getX() < x + w + 2 && y < o.getY() + o.getHeight() + 2 && o.getY() < y + 20 + 2) return false;
        return true;
    }
}
