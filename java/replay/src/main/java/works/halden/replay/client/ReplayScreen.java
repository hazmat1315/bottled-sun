package works.halden.replay.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import works.halden.replay.core.Camera;
import works.halden.replay.core.Show;
import works.halden.replay.core.Tape;

/** The replay: a slowly turning model of the site that builds itself. */
final class ReplayScreen extends Screen {
    private static final float[] SPEEDS = {1, 2, 4};

    private final Screen parent;
    private final Recorder recorder;
    private CompletableFuture<Show> loading;
    private Tape tape;
    private Diorama diorama;
    private Captions captions;
    private boolean failed;
    private final Camera camera = new Camera();
    private boolean playing = true, cut = true;
    private int speed;
    private float userZoom = 1, held;
    private long last;
    private int dragging;   // 1 scrub, 2 turn, 3 slide
    private Button play, rate, roofs, export;

    ReplayScreen(Screen parent, Recorder recorder) {
        super(Component.translatable("haldenreplay.title"));
        this.parent = parent;
        this.recorder = recorder;
    }

    @Override
    protected void init() {
        if (loading == null && diorama == null && !failed) {
            loading = (recorder == null ? CompletableFuture.completedFuture(new Tape()) : recorder.tape())
                    .thenApplyAsync(t -> t.ground.isEmpty() ? null : new Show(t, new Flags(t)), Recorder.DISK);
        }
        int y = height - 24, x = 10;
        play = addRenderableWidget(Button.builder(playText(), b -> toggle()).bounds(x, y, 54, 18).build());
        rate = addRenderableWidget(Button.builder(rateText(), b -> {
            speed = (speed + 1) % SPEEDS.length;
            b.setMessage(rateText());
        }).bounds(x + 56, y, 28, 18).build());
        roofs = addRenderableWidget(Button.builder(roofText(), b -> roofs()).bounds(x + 86, y, 62, 18)
                .tooltip(Tooltip.create(Component.translatable("haldenreplay.roofs.tip"))).build());
        addRenderableWidget(Button.builder(Component.translatable("haldenreplay.done"), b -> onClose()).bounds(width - 10 - 50, y, 50, 18).build());
        export = addRenderableWidget(Button.builder(Component.translatable("haldenreplay.export"), b -> export()).bounds(width - 10 - 50 - 2 - 58, y, 58, 18)
                .tooltip(Tooltip.create(Component.translatable("haldenreplay.export.tip"))).build());
        last = Util.getMillis();
        states();
    }

    /** Only the flags, for working out the show away from the render thread. */
    private record Flags(Tape tape) implements works.halden.replay.core.Shape.Book {
        @Override
        public works.halden.replay.core.Shape of(int pal) {
            throw new IllegalStateException();
        }

        @Override
        public int flags(int pal) {
            return pal < 1 || pal > tape.palette.size() ? works.halden.replay.core.Pal.NATURAL : tape.palette.get(pal - 1).flags();
        }
    }

    private Component playText() {
        return Component.translatable(diorama != null && diorama.show.over() ? "haldenreplay.again" : playing ? "haldenreplay.pause" : "haldenreplay.play");
    }

    private Component rateText() {
        return Component.literal((int) SPEEDS[speed] + "x");
    }

    private Component roofText() {
        return Component.translatable(diorama != null && diorama.show.roofless() ? "haldenreplay.roofs.off" : "haldenreplay.roofs.on");
    }

    private void states() {
        boolean on = diorama != null && !tape.frames.isEmpty();
        play.active = rate.active = roofs.active = on;
        export.active = on && !Exporter.busy() && !failed;
        play.setMessage(playText());
        export.setMessage(Exporter.busy() ? Component.literal(Exporter.percent() + "%") : Component.translatable("haldenreplay.export"));
    }

    private void toggle() {
        if (diorama == null) return;
        if (diorama.show.over()) {
            jump(0);
            playing = true;
        } else playing = !playing;
    }

    private void roofs() {
        if (diorama == null) return;
        diorama.show.setRoofless(!diorama.show.roofless());
        roofs.setMessage(roofText());
    }

    private void export() {
        if (diorama != null) Exporter.start(tape, diorama.show.roofless(), camera.yaw, camera.pitch);
    }

    private void jump(float to) {
        diorama.show.seek(to);
        captions.jumped();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long t = Util.getMillis();
        float dt = Math.min(0.1F, (t - last) / 1000F);
        last = t;
        if (loading != null && loading.isDone()) {
            try {
                Show show = loading.join();
                if (show != null) {
                    tape = show.tape;
                    diorama = new Diorama(show, new Shapes(tape.palette));
                    captions = new Captions(show);
                }
            } catch (RuntimeException e) {
                Recorder.LOG.error("Halden Works Replay: cannot play the recording", e);
                failed = true;
            }
            loading = null;
        }
        int[] sky = captions == null ? new int[] {0xFF18232C, 0xFF6B8794} : captions.sky();
        g.fillGradient(0, 0, width, height, sky[0], sky[1]);
        g.flush();
        if (diorama != null) {
            Show show = diorama.show;
            if (playing && dragging != 1 && !tape.frames.isEmpty()) {
                show.advance(dt, SPEEDS[speed]);
                captions.advance(dt);
            }
            if (dragging != 2 && (held -= dt) <= 0) camera.yaw += dt * 0.09F;
            camera.zoom = userZoom;
            camera.follow(show, dt, show.takeMoved() | cut);
            cut = false;
            try {
                diorama.build(show.time() < 0.3F ? 7 : 4);
                diorama.draw(camera, width, height, height - 30);
            } catch (RuntimeException e) {
                Recorder.LOG.error("Halden Works Replay: cannot draw the recording", e);
                removed();
                failed = true;
            }
        }
        states();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        if (diorama == null) {
            String key = loading != null ? "haldenreplay.loading" : failed || recorder != null && recorder.broken() ? "haldenreplay.broken" : "haldenreplay.nothing";
            message(g, Component.translatable(key), height / 2 - 10);
            return;
        }
        captions.draw(g, font, width, height, height - 46);
        if (tape.frames.isEmpty()) {
            message(g, Component.translatable("haldenreplay.soon"), height - 66);
            return;
        }
        bar(g, mouseX, mouseY);
        if (mouseX < 130 && mouseY < 32 && recorder != null) g.renderTooltip(font, Component.translatable("haldenreplay.cost", String.format("%.3f", recorder.cost()), Math.max(1, recorder.size() / 1024), tape.frames.size()), mouseX, mouseY);
    }

    private void message(GuiGraphics g, Component text, int y) {
        for (var line : font.split(text, Math.min(width - 40, 320))) {
            g.drawCenteredString(font, line, width / 2, y, 0xFFFFFFFF);
            y += 12;
        }
    }

    // ------------------------------------------------------------------ the bar

    private int barX(float time) {
        return 10 + Math.round((width - 20) * time / diorama.show.length());
    }

    private void bar(GuiGraphics g, int mouseX, int mouseY) {
        int y = height - 34, at = barX(diorama.show.time());
        g.fill(10, y, width - 10, y + 3, 0x80000000);
        g.fill(10, y, at, y + 3, 0xFFFFD25A);
        int tip = -1;
        for (int i = 0; i < captions.all.size(); i++) {
            int x = barX(captions.at(i));
            String id = captions.all.get(i).id();
            boolean big = id.startsWith("stage.") || id.startsWith("sun.");
            g.fill(x, y - (big ? 3 : 1), x + 1, y + 4, big ? 0xFFFFFFFF : 0xA0FFFFFF);
            if (dragging == 0 && Math.abs(mouseX - x) <= 2 && mouseY >= y - 6 && mouseY <= y + 7) tip = i;
        }
        g.fill(at - 2, y - 3, at + 2, y + 6, 0xFFFFFFFF);
        if (tip >= 0) g.renderTooltip(font, font.split(Component.translatable("haldenreplay.tick", captions.all.get(tip).day() / 24_000 + 1, captions.text(tip)), 220), mouseX, mouseY - 4);
    }

    private boolean onBar(double x, double y) {
        return diorama != null && !tape.frames.isEmpty() && y >= height - 41 && y <= height - 26 && x >= 6 && x <= width - 6;
    }

    private void scrub(double x) {
        jump((float) Mth.clamp((x - 10) / (width - 20), 0, 1) * diorama.show.length());
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) return true;
        if (diorama == null) return false;
        if (button == 0 && onBar(x, y)) {
            dragging = 1;
            scrub(x);
        } else dragging = button == 0 ? 2 : 3;
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (dragging == 1) scrub(x);
        else if (dragging == 2) {
            camera.turn((float) dx, (float) dy);
            held = 2.5F;
        } else if (dragging == 3) {
            camera.panX = (float) Mth.clamp(camera.panX + dx, -width, width);
            camera.panY = (float) Mth.clamp(camera.panY + dy, -height, height);
        } else return super.mouseDragged(x, y, button, dx, dy);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dragging = 0;
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double up) {
        float was = userZoom;
        userZoom = (float) Mth.clamp(userZoom * Math.pow(1.15, up), 0.6, 9);
        // keep the slide in step, so zooming goes towards the middle of the picture
        camera.panX *= userZoom / was;
        camera.panY *= userZoom / was;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (diorama != null && !tape.frames.isEmpty()) switch (key) {
            case InputConstants.KEY_SPACE -> {
                toggle();
                return true;
            }
            case InputConstants.KEY_LEFT -> {
                jump(diorama.show.time() - 2);
                return true;
            }
            case InputConstants.KEY_RIGHT -> {
                jump(diorama.show.time() + 2);
                return true;
            }
            case InputConstants.KEY_R -> {
                roofs();
                return true;
            }
            default -> { }
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        if (diorama != null) diorama.close();
        diorama = null;
        captions = null;
        tape = null;
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
