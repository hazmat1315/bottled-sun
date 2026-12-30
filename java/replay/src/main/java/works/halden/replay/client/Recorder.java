package works.halden.replay.client;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slf4j.Logger;
import works.halden.replay.Marks;
import works.halden.replay.core.Buf;
import works.halden.replay.core.Caption;
import works.halden.replay.core.Column;
import works.halden.replay.core.Frame;
import works.halden.replay.core.Pal;
import works.halden.replay.core.Rect;
import works.halden.replay.core.ReplayFile;
import works.halden.replay.core.Site;
import works.halden.replay.core.Tape;
import works.halden.replay.core.Tile;

/**
 * Watches the site from the client: a few columns a tick out of chunks that are loaded anyway, a frame every few minutes when there is news.
 * All files are touched on one background thread, in order.
 */
final class Recorder {
    static final Logger LOG = LogUtils.getLogger();
    /** One thread, started when needed, gone when idle. Not a daemon, so the last frame reaches the disk when the game closes. */
    static final ExecutorService DISK = pool();

    private static final long MAX_BYTES = 6 << 20;
    private static final int MAX_FRAMES = 1500;
    private static final long FIRST_LOOK_NS = 150_000, LATER_LOOK_NS = 50_000;
    private static final int FIRST_LOOK_COLUMNS = 40, LATER_LOOK_COLUMNS = 8;
    private static final Set<String> VANILLA_MACHINES = Set.of("furnace", "blast_furnace", "smoker", "hopper", "dropper", "dispenser", "crafter");

    private final Path folder;
    private final boolean local;
    private final ReplayFile file;
    // set together once the old recording is read
    private Site site;
    private Blocks blocks;
    private Set<String> said;
    private volatile boolean broken;

    private Marks marks, waiting;
    private long ticks, played, lastFrame, day;
    private int frames;
    private final Long2LongOpenHashMap touched = new Long2LongOpenHashMap();

    // the chunk being read
    private LongArrayList order = new LongArrayList();
    private Rect ordered;
    private int turn, column;
    private long tile = Long.MIN_VALUE;
    private int[][] first;
    private final Eye eye = new Eye();
    private final int[] work = Column.workspace();
    // the census of machines, for worlds that were built before the recorder came
    private BlockPos stood = BlockPos.ZERO;
    private int stoodFor, census;
    private double cost;

    private record Memory(Site site, Set<String> said, Marks marks, long ticks, long lastFrame, int frames) {
    }

    private CompletableFuture<Memory> loading;

    Recorder(Path folder, boolean local) {
        this.folder = folder;
        this.local = local;
        file = new ReplayFile(folder.resolve("replay.hwr"));
        loading = CompletableFuture.supplyAsync(this::remember, DISK);
    }

    private static ExecutorService pool() {
        ThreadPoolExecutor p = new ThreadPoolExecutor(1, 1, 5, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), r -> {
            Thread t = new Thread(r, "Halden Works Replay");
            t.setPriority(Thread.MIN_PRIORITY);
            return t;
        });
        p.allowCoreThreadTimeOut(true);
        return p;
    }

    private Memory remember() {
        try {
            Tape tape = file.load();
            Site s = new Site(tape);
            Set<String> ids = new HashSet<>();
            for (Caption c : tape.captions) ids.add(c.id());
            Marks m = null;
            long t = 0;
            Path notes = folder.resolve("base.dat");
            if (Files.exists(notes)) try {
                Buf b = new Buf(Files.readAllBytes(notes));
                if (b.u8() == 1) {
                    t = b.num();
                    if (b.u8() == 1) m = new Marks((int) b.num(), (int) b.num(), (int) b.num(), (int) b.num(), false, 0, 0);
                    s.base.read(b);
                }
            } catch (RuntimeException | LinkageError e) {
                LOG.warn("Halden Works Replay: notes damaged, working it out again", e);
            }
            if (s.base.rect == null && !tape.frames.isEmpty()) s.base.rect = tape.frames.get(tape.frames.size() - 1).rect;
            return new Memory(s, ids, m, t, tape.frames.isEmpty() ? 0 : tape.frames.get(tape.frames.size() - 1).play, tape.frames.size());
        } catch (IOException | RuntimeException e) {
            broken(e);
            return null;
        }
    }

    private void broken(Throwable e) {
        if (!broken) LOG.error("Halden Works Replay: cannot use {}. Recording stops until the world is opened again.", file.path, e);
        broken = true;
    }

    boolean ready() {
        return site != null && !broken;
    }

    boolean broken() {
        return broken;
    }

    /** Average time a tick, in milliseconds. */
    double cost() {
        return cost / 1e6;
    }

    long size() {
        return file.size();
    }

    /** A camera must never stop the factory: whatever goes wrong in here ends the recording, not the game. */
    void tick(ClientLevel level, LocalPlayer player) {
        if (broken) return;
        try {
            watch(level, player);
        } catch (RuntimeException | LinkageError e) {
            broken(e);
        }
    }

    private void watch(ClientLevel level, LocalPlayer player) {
        if (site == null) {
            if (!loading.isDone()) return;
            Memory m = loading.join();
            loading = null;
            if (m == null) return;
            site = m.site;
            said = m.said;
            marks = m.marks;
            ticks = m.ticks;
            lastFrame = m.lastFrame;
            frames = m.frames;
            blocks = new Blocks(site);
        }
        long t0 = System.nanoTime();
        ticks++;
        // alone, the world's clock is the time played; on a server it runs without you, so count
        played = local ? level.getGameTime() : ticks;
        if (lastFrame > played) lastFrame = played;   // the world was restored from an older copy
        if (waiting != null) {
            story(waiting);
            waiting = null;
        }
        if (level.dimension() == Level.OVERWORLD) {
            day = level.getDayTime();
            if (ticks % 20 == 0) census(level, player);
            if (site.base.rect == null || ticks % (site.base.cold() ? 40 : 400) == 0) site.base.look(player.chunkPosition().x, player.chunkPosition().z);
            look(level, t0);
            if (ticks % 20 == 10) maybeFrame(level);
        }
        cost += (System.nanoTime() - t0 - cost) * 0.005;
    }

    /** Somebody put a block here, or tried to. */
    void placed(BlockPos p) {
        if (site == null) return;
        site.base.add(p.getX() >> 4, p.getZ() >> 4, 1);
        touched.putIfAbsent(Tile.key(p.getX() >> 4, p.getZ() >> 4), ticks + 200);
    }

    // ------------------------------------------------------------------ looking

    private void look(ClientLevel level, long t0) {
        for (int n = 0; ; n++) {
            if (tile == Long.MIN_VALUE && !next(level)) return;
            boolean fresh = first != null;
            if (n >= (fresh ? FIRST_LOOK_COLUMNS : LATER_LOOK_COLUMNS) || n > 0 && (n & 3) == 0 && System.nanoTime() - t0 > (fresh ? FIRST_LOOK_NS : LATER_LOOK_NS)) return;
            int cx = Tile.x(tile), cz = Tile.z(tile);
            LevelChunk c = chunk(level, cx, cz);
            if (c == null) {
                tile = Long.MIN_VALUE;
                continue;
            }
            int x = column & 15, z = column >> 4;
            eye.open(c, x, z);
            int[] col = Column.scan(eye, c.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), level.getMinBuildHeight(), work);
            if (fresh) first[column] = col;
            else news(site.look(cx, cz, column, col));
            if (++column == 256) {
                if (fresh) site.ground(cx, cz, first);
                tile = Long.MIN_VALUE;
            }
        }
    }

    /** Chooses the next chunk: never seen, then recently touched, then in turn. */
    private boolean next(ClientLevel level) {
        Rect r = site.base.rect;
        if (r == null) return false;
        if (!r.equals(ordered)) {
            ordered = r;
            order.clear();
            for (int z = r.z(); z < r.z() + r.h(); z++) for (int x = r.x(); x < r.x() + r.w(); x++) order.add(Tile.key(x, z));
            order.sort((a, b) -> Double.compare(far(r, a), far(r, b)));
            turn = 0;
        }
        column = 0;
        first = null;
        for (int i = 0; i < order.size(); i++) {
            long k = order.getLong(i);
            if (!site.knows(Tile.x(k), Tile.z(k)) && chunk(level, Tile.x(k), Tile.z(k)) != null) {
                tile = k;
                first = new int[256][];
                return true;
            }
        }
        for (ObjectIterator<Long2LongMap.Entry> it = touched.long2LongEntrySet().fastIterator(); it.hasNext(); ) {
            Long2LongMap.Entry e = it.next();
            if (e.getLongValue() > ticks) continue;
            long k = e.getLongKey();
            it.remove();
            if (r.has(Tile.x(k), Tile.z(k)) && site.knows(Tile.x(k), Tile.z(k)) && chunk(level, Tile.x(k), Tile.z(k)) != null) {
                tile = k;
                return true;
            }
        }
        for (int i = 0; i < order.size(); i++) {
            long k = order.getLong(turn++ % order.size());
            if (chunk(level, Tile.x(k), Tile.z(k)) != null) {
                tile = k;
                return true;
            }
        }
        return false;
    }

    private static double far(Rect r, long k) {
        return Math.hypot(Tile.x(k) + 0.5 - r.midX(), Tile.z(k) + 0.5 - r.midZ());
    }

    private static LevelChunk chunk(ClientLevel level, int x, int z) {
        return level.getChunkSource().getChunk(x, z, ChunkStatus.FULL, false);
    }

    /** Reads blocks straight from the sections of one chunk. */
    private final class Eye implements Column.Source {
        private LevelChunkSection[] sections;
        private int low, x, z;

        void open(LevelChunk c, int x, int z) {
            sections = c.getSections();
            low = c.getMinSection();
            this.x = x;
            this.z = z;
        }

        @Override
        public int at(int y) {
            int i = (y >> 4) - low;
            if (i < 0 || i >= sections.length || sections[i].hasOnlyAir()) return 0;
            BlockState s = sections[i].getBlockState(x, y & 15, z);
            return blocks.of(s);
        }

        @Override
        public int flags(int pal) {
            return site.flags(pal);
        }
    }

    /** An old base has machines but no history. If the player keeps coming back to them, that is the place. */
    private void census(ClientLevel level, LocalPlayer player) {
        if (player.blockPosition().distSqr(stood) > 48 * 48) {
            stood = player.blockPosition();
            stoodFor = 0;
        }
        if (++stoodFor < 120) return;
        int i = census++ % 81, cx = player.chunkPosition().x + i % 9 - 4, cz = player.chunkPosition().z + i / 9 - 4;
        LevelChunk c = chunk(level, cx, cz);
        if (c == null) return;
        int n = 0;
        for (var e : c.getBlockEntities().entrySet()) {
            var id = e.getValue().getBlockState().getBlockHolder().unwrapKey().orElseThrow().location();
            if (id.getNamespace().equals("minecraft") ? VANILLA_MACHINES.contains(id.getPath()) : !id.getNamespace().equals("lootr")) n++;
            if (n >= 60) break;
        }
        float want = n * 0.5F, have = site.base.at(cx, cz);
        if (n >= 6 && want > have) site.base.add(cx, cz, want - have);
    }

    // ------------------------------------------------------------------ writing

    private void maybeFrame(ClientLevel level) {
        int fresh = site.freshTiles();
        if (fresh >= 16 || fresh > 0 && first == null) save(null);
        long since = played - lastFrame;
        int news = site.pending();
        // a young factory changes shape every few minutes, an old one only now and then
        boolean young = frames < 12;
        if (young ? since >= 2400 && news >= 12 : since >= 6000 && news >= 40 || since >= 12_000 && news >= 6 || since >= 3600 && news >= 500) take();
    }

    private void take() {
        Frame f = site.frame(played, day, today(), true);
        if (f == null) return;
        lastFrame = played;
        frames++;
        save(f);
    }

    static long today() {
        return System.currentTimeMillis() / 60_000;
    }

    private void save(Frame f) {
        List<Pal> pal = site.takePalette();
        var ground = site.takeGround();
        byte[] notes = notes();
        disk(() -> {
            file.palette(pal);
            if (!ground.isEmpty()) file.ground(ground);
            if (f != null) {
                file.frame(f);
                if (file.thin(MAX_BYTES, MAX_FRAMES)) LOG.info("Halden Works Replay: joined older frames, now {} frames in {} KB", file.frames(), file.size() / 1024);
            }
            Path tmp = folder.resolve("base.tmp");
            Files.createDirectories(folder);
            Files.write(tmp, notes);
            ReplayFile.replace(tmp, folder.resolve("base.dat"));
        });
    }

    private byte[] notes() {
        Buf b = new Buf();
        b.u8(1);
        b.num(ticks);
        b.u8(marks == null ? 0 : 1);
        if (marks != null) {
            b.num(marks.stage());
            b.num(marks.orders());
            b.num(marks.swarm());
            b.num(marks.suns());
        }
        site.base.write(b);
        return b.bytes();
    }

    private interface Job {
        void run() throws IOException;
    }

    private void disk(Job job) {
        DISK.execute(() -> {
            if (broken) return;
            try {
                job.run();
            } catch (IOException | RuntimeException e) {
                broken(e);
            }
        });
    }

    /** The world is closing. */
    void close() {
        if (!ready()) return;
        if (site.pending() >= 6) take();
        else save(null);
    }

    /** The whole recording so far, with whatever has changed since the last frame as one more frame. */
    CompletableFuture<Tape> tape() {
        if (!ready()) return CompletableFuture.completedFuture(new Tape());
        save(null);
        Frame now = site.frame(played, day, today(), false);
        return CompletableFuture.supplyAsync(() -> {
            try {
                Tape t = new ReplayFile(file.path).load();
                if (now != null && !now.tiles.isEmpty()) t.frames.add(now);
                else if (now != null && !t.frames.isEmpty() && t.frames.get(t.frames.size() - 1).play < now.play) t.frames.add(now);
                return t;
            } catch (IOException e) {
                LOG.error("Halden Works Replay: cannot read the recording", e);
                return new Tape();
            }
        }, DISK);
    }

    // ------------------------------------------------------------------ captions

    private void news(int[] built) {
        if (built == null) return;
        for (int p : built) {
            String key = Firsts.of(Blocks.id(site.pal(p).key()));
            if (key != null) say("first." + key, false, "haldenreplay.caption.first." + key);
        }
    }

    void marks(Marks m) {
        waiting = m;
    }

    private void story(Marks m) {
        if (m.landmark()) {
            float have = site.base.at(m.x() >> 4, m.z() >> 4);
            Rect r = site.base.rect;
            if (have < 20 && r != null && Math.hypot((m.x() >> 4) - r.midX(), (m.z() >> 4) - r.midZ()) < 10) site.base.add(m.x() >> 4, m.z() >> 4, 20 - have);
        }
        Marks was = marks != null ? marks : played < 24_000 ? Marks.NONE : m;   // an old world: what is done is done
        for (int i = was.stage() + 1; i <= Math.min(13, m.stage()); i++) say("stage." + i);
        for (int i = was.orders() + 1; i <= Math.min(10, m.orders()); i++) say("order." + i);
        for (int i = was.swarm() + 1; i <= Math.min(5, m.swarm()); i++) say("swarm." + i);
        for (int i = 1; i <= 9; i++) if ((m.suns() >> i & 1) == 1 && (was.suns() >> i & 1) == 0) say("sun." + i);
        marks = m;
    }

    private void say(String id) {
        say(id, false, "haldenreplay.caption." + id);
    }

    /** A line from a script. The same words twice on the same day are one caption. */
    void line(String text) {
        if (ready()) say("line." + day / 24_000 + "." + text, true, text);
    }

    private void say(String id, boolean literal, String text) {
        if (!said.add(id)) return;
        Caption c = new Caption(id, played, day, today(), literal, text);
        disk(() -> file.caption(c));
    }
}
