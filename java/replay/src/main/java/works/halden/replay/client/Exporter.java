package works.halden.replay.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import works.halden.replay.core.Camera;
import works.halden.replay.core.Gif;
import works.halden.replay.core.Show;
import works.halden.replay.core.Tape;

/** Films a replay into an animated GIF: at most one picture for each frame of the game, packed on another thread. Goes on after the screen is closed. */
final class Exporter {
    private static final int W = 480, H = 300, PICTURES = 150, DELAY = 10;
    private static Exporter now;

    private final Diorama diorama;
    private final Captions captions;
    private final Camera camera = new Camera();
    private final RenderTarget target;
    private final Path file, part;
    private final Gif gif;
    private final ExecutorService packer = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Halden Works Replay export");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });
    private final AtomicInteger waiting = new AtomicInteger();
    private volatile IOException trouble;
    private int done;
    private boolean moved;

    private Exporter(Tape tape, boolean roofless, float yaw, float pitch) throws IOException {
        Path dir = Minecraft.getInstance().gameDirectory.toPath().resolve(Screenshot.SCREENSHOT_DIR);
        Files.createDirectories(dir);
        file = dir.resolve("replay_" + Util.getFilenameFormattedDateTime() + ".gif");
        part = file.resolveSibling(file.getFileName() + ".part");
        gif = new Gif(new BufferedOutputStream(Files.newOutputStream(part), 1 << 16), W, H, DELAY);
        Shapes shapes = new Shapes(tape.palette);
        Show show = new Show(tape, shapes);
        show.setRoofless(roofless);
        diorama = new Diorama(show, shapes);
        captions = new Captions(show);
        camera.yaw = yaw;
        camera.pitch = pitch;
        target = new TextureTarget(W * 2, H * 2, true, Minecraft.ON_OSX);
    }

    static boolean busy() {
        return now != null;
    }

    static int percent() {
        return now == null ? 0 : now.done * 100 / PICTURES;
    }

    static void start(Tape tape, boolean roofless, float yaw, float pitch) {
        if (now != null) return;
        try {
            now = new Exporter(tape, roofless, yaw, pitch);
        } catch (IOException | RuntimeException e) {
            Recorder.LOG.error("Halden Works Replay: export did not start", e);
            tell(Component.translatable("haldenreplay.export.failed").withStyle(ChatFormatting.RED));
        }
    }

    /** Once for each frame of the game. */
    static void frame() {
        Exporter e = now;
        if (e == null) return;
        try {
            if (e.trouble != null) throw e.trouble;
            if (e.done < PICTURES) e.step();
            else e.finish();
        } catch (IOException | RuntimeException x) {
            Recorder.LOG.error("Halden Works Replay: export failed", x);
            e.stop();
            e.packer.execute(() -> {
                try {
                    e.gif.close();
                    Files.deleteIfExists(e.part);
                } catch (IOException y) {
                    Recorder.LOG.debug("Halden Works Replay: could not clear up {}", e.part, y);
                }
            });
            e.packer.shutdown();
            tell(Component.translatable("haldenreplay.export.failed").withStyle(ChatFormatting.RED));
        }
    }

    private void step() {
        if (waiting.get() > 2) return;
        Show show = diorama.show;
        if (!moved) {
            // small steps, so everything that pops has time to land
            float each = show.length() / (PICTURES - 1) / 4;
            if (done > 0) for (int i = 0; i < 4; i++) {
                show.advance(each, 1);
                captions.advance(each);
            }
            camera.yaw += 0.012F;
            camera.follow(show, each * 4, show.takeMoved() | done == 0);
            moved = true;
        }
        if (!diorama.build(4)) return;
        moved = false;
        shoot();
        boolean end = ++done == PICTURES;
        NativeImage shot = Screenshot.takeScreenshot(target);
        waiting.incrementAndGet();
        packer.execute(() -> {
            try (shot) {
                if (trouble == null) gif.add(half(shot), end ? 350 : 0);
            } catch (IOException e) {
                trouble = e;
            } finally {
                waiting.decrementAndGet();
            }
        });
    }

    private void shoot() {
        Minecraft mc = Minecraft.getInstance();
        target.setClearColor(0, 0, 0, 1);
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        RenderSystem.backupProjectionMatrix();
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        try {
            // the picture is twice the size of the GIF, so the text is too
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, W, H, 0, -1000, 1000), VertexSorting.ORTHOGRAPHIC_Z);
            stack.identity();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.enableDepthTest();
            GuiGraphics g = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
            int[] sky = captions.sky();
            g.fillGradient(0, 0, W, H, sky[0], sky[1]);
            g.flush();
            diorama.draw(camera, W, H, H - 14);
            captions.draw(g, mc.font, W, H, H - 12);
            g.flush();
        } finally {
            stack.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            mc.getMainRenderTarget().bindWrite(true);
        }
    }

    private static int[] half(NativeImage im) {
        int[] out = new int[W * H];
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            int a = im.getPixelRGBA(x * 2, y * 2), b = im.getPixelRGBA(x * 2 + 1, y * 2), c = im.getPixelRGBA(x * 2, y * 2 + 1), d = im.getPixelRGBA(x * 2 + 1, y * 2 + 1);
            int r = (a & 255) + (b & 255) + (c & 255) + (d & 255) >> 2, g = (a >> 8 & 255) + (b >> 8 & 255) + (c >> 8 & 255) + (d >> 8 & 255) >> 2, l = (a >> 16 & 255) + (b >> 16 & 255) + (c >> 16 & 255) + (d >> 16 & 255) >> 2;
            out[y * W + x] = r << 16 | g << 8 | l;
        }
        return out;
    }

    private void stop() {
        now = null;
        diorama.close();
        target.destroyBuffers();
    }

    private void finish() throws IOException {
        if (waiting.get() > 0) return;
        gif.close();
        Files.move(part, file);
        stop();
        packer.shutdown();
        tell(Component.translatable("haldenreplay.export.done", Component.literal(file.getFileName().toString()).withStyle(s -> s.withUnderlined(true).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file.toAbsolutePath().toString())))));
    }

    private static void tell(Component text) {
        Minecraft mc = Minecraft.getInstance();
        SystemToast.add(mc.getToasts(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.translatable("haldenreplay.title"), text);
        if (mc.level != null) mc.gui.getChat().addMessage(text);
    }
}
