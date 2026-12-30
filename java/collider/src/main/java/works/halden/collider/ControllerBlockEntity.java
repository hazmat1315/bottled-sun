package works.halden.collider;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** The desk, and the only thing in the ring that ticks. The ring is walked when something changes and remembered until then. */
public final class ControllerBlockEntity extends BlockEntity {
    public enum Phase { IDLE, COOL, RAMP, COLLIDE }

    public static final int BUFFER = 400_000_000;
    private static final int THINK = 10;
    /** Ticks of plain running that are always kept back. */
    private static final int RESERVE = 40;
    private static final Phase[] PHASES = Phase.values();

    /** Set by the client: hum, bead clock. */
    public static Consumer<ControllerBlockEntity> clientTicker = d -> {};
    public Object clientState;

    // ---------------------------------------------------------------- saved
    private int energy;
    public int dial = 100;
    public boolean on = true;
    public double kelvin = Beam.ROOM;
    public float beam;
    public float progress;
    public Phase phase = Phase.IDLE;
    private ResourceLocation recipeId;
    private UUID owner;
    private int runs;

    // ---------------------------------------------------------------- worked out
    private Ring ring;
    private boolean dirty = true;
    private boolean paused;
    private boolean held;
    private int retry;
    private int rest;
    private final LongOpenHashSet watch = new LongOpenHashSet();
    private final List<BlockPos> pumps = new ArrayList<>();
    private final List<BlockPos> halls = new ArrayList<>();
    private BlockPos injector;
    private long[] chunks = new long[0];
    private RecipeHolder<CollidingRecipe> recipe;
    private double feCarry;
    private float flow = 1;
    private int runTicks;
    private String reason;
    private int seenInjector = -1;
    private int seenHalls = -1;
    private int lastSignal;

    // ---------------------------------------------------------------- what the screen and the beads need, on both sides
    public float top;
    public float need;
    public long draw;
    public float heat;
    public float cooling;
    public int stored;
    public Component status = Component.empty();
    public int statusColour = 0xFFFFFF;
    public record Notice(Component text, BlockPos pos) {}
    public List<Notice> notices = List.of();
    private List<Notice> faults = List.of();
    public byte[] track = new byte[0];
    public boolean closed;
    public int cavities;
    public int corners;
    public ResourceLocation shownRecipe;
    /** Goes up when a new track arrives, so that the renderer can throw away its list. */
    public int trackVersion;

    final IEnergyStorage energyIn = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            int n = Math.max(0, Math.min(amount, BUFFER - energy));
            if (!simulate && n > 0) {
                energy += n;
                setChanged();
            }
            return n;
        }

        @Override
        public int extractEnergy(int amount, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return energy;
        }

        @Override
        public int getMaxEnergyStored() {
            return BUFFER;
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return true;
        }
    };

    public ControllerBlockEntity(BlockPos pos, BlockState state) {
        super(HaldenCollider.CONTROLLER_BE.get(), pos, state);
    }

    // ================================================================ hooks
    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            Index.add(level, this);
            held = level.hasNeighborSignal(worldPosition);
            dirty = true;
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide) Index.remove(level, this);
        super.setRemoved();
    }

    void touched(BlockPos pos) {
        if (watch.contains(pos.asLong())) dirty = true;
    }

    boolean owns(BlockPos pos) {
        return ring != null && ring.closed && watch.contains(pos.asLong());
    }

    void setHeld(boolean signal) {
        held = signal;
    }

    void setOwner(UUID id) {
        owner = id;
        setChanged();
    }

    int signal() {
        return phase == Phase.COLLIDE ? 1 + Mth.floor(progress * 14) : 0;
    }

    void open(Player player) {
        if (owner == null) setOwner(player.getUUID());
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ControllerMenu(id, inventory, this), Component.translatable("block.haldencollider.collider_controller")), worldPosition);
        sync(true);
    }

    /** From the buttons on the screen. */
    boolean press(int button) {
        switch (button) {
            case 0 -> on = !on;
            case 1 -> dial = Math.max(Beam.MIN_DIAL, dial - 10);
            case 2 -> dial = Math.min(Beam.MAX_DIAL, dial + 10);
            default -> {
                return false;
            }
        }
        setChanged();
        think();
        sync(false);
        return true;
    }

    // ================================================================ the machine
    void serverTick() {
        if (dirty && --retry <= 0) retrace();
        if (ring == null || ring.waiting) return; // everything keeps, the beam too
        long now = level.getGameTime() + worldPosition.asLong() % THINK;
        if (chunks.length > 0) { // one chunk per tick, or none at all while paused
            if (paused) {
                if (Math.floorMod(now, 20) != 0) return;
                for (long c : chunks) if (!isLoaded(c)) return;
                paused = false;
            } else if (!isLoaded(chunks[Math.floorMod(level.getGameTime(), chunks.length)])) {
                paused = true;
                say("paused", 0xAAAAAA);
                sync(false);
                return;
            }
        }
        boolean thinking = Math.floorMod(now, THINK) == 0;
        if (thinking) think();
        if (rest > 0) rest--;
        switch (phase) {
            case COOL -> pay(Beam.idlePower(magnets(), pumps.size()));
            case RAMP -> {
                if (!pay(draw)) return;
                if (beam < top) beam = Math.min(top, beam + top / Beam.rampTicks(ring.length()));
                if (beam > top) beam = Math.max(top, beam - 1);
                if (beam >= top && recipe != null && top >= recipe.value().energy()) {
                    phase = Phase.COLLIDE;
                    progress = 0;
                    runTicks = 0;
                    sync(false);
                }
            }
            case COLLIDE -> collide(now);
            default -> {
                if (beam > 0) beam = Math.max(0, beam - Math.max(0.5F, beam * 0.03F));
            }
        }
        int s = signal();
        if (s != lastSignal) {
            lastSignal = s;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (thinking && (phase != Phase.IDLE || beam > 0 || kelvin < Beam.ROOM - 1)) {
            setChanged();
            sync(false);
        } else if (thinking && viewers > 0) sync(false);
    }

    private boolean isLoaded(long chunk) {
        return level.getChunkSource().hasChunk(ChunkPos.getX(chunk), ChunkPos.getZ(chunk));
    }

    private int magnets() {
        return ring == null ? 0 : ring.count(Kind.MAGNET);
    }

    private void collide(long now) {
        if (recipe == null) {
            stop(null);
            return;
        }
        CollidingRecipe r = recipe.value();
        beam = beam < top ? Math.min(top, beam + top / Beam.rampTicks(ring.length())) : top;
        if (progress >= 1) { // finished, but somebody filled the detector: hold the beam until there is room
            if (pay(draw) && Math.floorMod(now, THINK) == 0 && hasRoom(r)) finish(r);
            return;
        }
        double speed = Beam.speed(beam, r.energy());
        if (!pay(draw)) return;
        if (beam < r.energy()) return; // too warm or turned down: waits for the beam to come back
        // the ring itself comes first. What is left goes into the collision, and too little only makes it slower
        double want = (double) r.fe() / r.time() * speed, give = Math.max(0, Math.min(want, energy - (double) draw * RESERVE));
        flow = want <= 0 ? 1 : (float) (give / want);
        feCarry += give;
        long extra = (long) feCarry;
        feCarry -= extra;
        energy -= (int) Math.min(energy, extra);
        progress += (float) (speed * flow / r.time());
        int beat = runTicks++ % 160; // three collisions in a row, then the barrel gets time to close
        if (beat == 4 || beat == 34 || beat == 64) flash(false);
        if (progress >= 1 && hasRoom(r)) finish(r);
    }

    private void flash(boolean last) {
        for (BlockPos p : halls) if (level.isLoaded(p) && level.getBlockEntity(p) instanceof DetectorBlockEntity hall) {
            hall.flash(last);
            level.playSound(null, p, HaldenCollider.S_COLLIDE.get(), SoundSource.BLOCKS, last ? 1.6F : 0.7F, last ? 0.9F : 1.15F + level.random.nextFloat() * 0.35F);
        }
    }

    private void finish(CollidingRecipe r) {
        InjectorBlockEntity in = injectorPart();
        List<DetectorBlockEntity> out = hallParts();
        if (in == null || out.isEmpty() || r.plan(in.input()) == null) {
            stop("inputs_gone");
            return;
        }
        in.consume(r);
        double luck = Beam.luck(beam, r.energy());
        boolean strange = false;
        for (CollidingRecipe.Result result : r.results()) {
            // every hall looks at the same collision, so each gets its own chance to see something rare
            int tries = result.rare() ? out.size() : 1;
            for (int i = 0; i < tries; i++) {
                if (level.random.nextFloat() >= result.chance() * (result.rare() ? luck : 1)) continue;
                strange |= result.stack().is(HaldenCollider.STRANGE_MATTER.get());
                roomiest(out, i, result.stack()).receive(result.stack());
            }
        }
        flash(true);
        runs++;
        award("collision");
        if (beam >= 100) award("energy_100");
        if (beam >= 200) award("energy_200");
        if (strange) award("strange_matter");
        progress = 0;
        recipe = null;
        recipeId = null;
        phase = Phase.IDLE;
        if (on && !held) findWork();
        if (recipe != null && canRun()) { // straight on with the beam that is left
            beam *= 0.6F;
            phase = Phase.RAMP;
        }
        setChanged();
        sync(false);
    }

    /** The hall that saw it, or the first one with space. */
    private static DetectorBlockEntity roomiest(List<DetectorBlockEntity> halls, int first, ItemStack stack) {
        for (int i = 0; i < halls.size(); i++) {
            DetectorBlockEntity h = halls.get((first + i) % halls.size());
            if (h.hasRoom(List.of(stack))) return h;
        }
        return halls.get(first);
    }

    private boolean pay(long cost) {
        if (energy < cost) {
            if (phase == Phase.COOL) stop("no_power");
            else dump("no_power");
            return false;
        }
        energy -= (int) cost;
        return true;
    }

    /** Every half second: temperature, what the beam can reach, and whether to start or stop. */
    private void think() {
        boolean ready = ring != null && ring.works() && on && !held;
        int cav = ring == null ? 0 : ring.count(Kind.CAVITY);
        double h = ring == null ? 0 : Beam.heat(cav, magnets(), ring.length(), dial), can = 0;
        List<PumpBlockEntity> live = new ArrayList<>(pumps.size());
        for (BlockPos p : pumps) if (level.isLoaded(p) && level.getBlockEntity(p) instanceof PumpBlockEntity pump && pump.available() > 0) {
            live.add(pump);
            can += pump.available();
        }
        heat = (float) h;
        cooling = (float) can;
        draw = ring == null ? 0 : Beam.power(cav, magnets(), pumps.size(), dial);
        stored = energy;
        boolean running = phase == Phase.COOL || phase == Phase.RAMP || phase == Phase.COLLIDE;
        if (running) {
            double part = can <= 0 ? 0 : Math.min(1, h / can);
            for (PumpBlockEntity pump : live) pump.take(pump.available() * part * THINK);
            double target = Beam.settles(h, can);
            kelvin += (target - kelvin) * (target < kelvin ? 0.09 : 0.02);
            if (kelvin - target < 0.3 && kelvin > target) kelvin = target;
        } else {
            kelvin = Math.min(Beam.ROOM, kelvin + 1.5);
        }
        double willBe = Beam.settles(h, can);
        double at = running && phase != Phase.COOL ? kelvin : can > 0 ? willBe : Beam.COLD;
        top = ring == null || !ring.closed ? 0 : (float) Beam.energy(cav, ring.sharpness, dial, at);
        if (running && !ready) stop(null);
        switch (phase) {
            case COOL -> {
                if (recipe == null) stop(null);
                else if (can <= 0) stop("no_coolant");
                else if (kelvin <= Math.max(Beam.COOL_ENOUGH, willBe + 0.5)) {
                    phase = Phase.RAMP;
                    clearReason();
                    level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1F, 0.7F);
                    say("ramp", 0x78F0FF);
                } else say("cool", 0x9CD8FF);
            }
            case RAMP, COLLIDE -> {
                if (kelvin >= Beam.QUENCH) {
                    dump("no_coolant");
                } else if (!inputsStillThere()) {
                    stop("inputs_gone");
                } else if (willBe < Beam.QUENCH && Beam.energy(cav, ring.sharpness, dial, willBe) < recipe.value().energy() * 0.999) {
                    stop("weaker");
                } else if (kelvin > 30 && heat > cooling) {
                    say("warming", 0xFF9A3C);
                    if (Math.floorMod(level.getGameTime() / THINK, 3) == 0) level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.8F, 0.6F);
                } else if (top < recipe.value().energy()) {
                    say("too_weak", 0xFFC850, (int) Math.ceil(recipe.value().energy()), (int) top);
                } else if (progress >= 1) {
                    say("full", 0xFFC850);
                } else if (phase == Phase.COLLIDE && flow < 0.95F) {
                    say("slow", 0xFFC850, Math.max(1, Math.round(flow * 100)));
                } else say(phase == Phase.RAMP ? "ramp" : "collide", 0x78F0FF);
            }
            default -> idle();
        }
        setLamp(phase == Phase.COOL || phase == Phase.RAMP || phase == Phase.COLLIDE);
    }

    private boolean inputsStillThere() {
        InjectorBlockEntity in = injectorPart();
        if (in == null || recipe == null) return false;
        if (in.changes != seenInjector) {
            seenInjector = in.changes;
            return recipe.value().plan(in.input()) != null;
        }
        return true;
    }

    private void idle() {
        if (ring == null) return;
        if (!ring.works()) {
            say(ring.closed ? "fault" : "open", 0xFF6A5A);
        } else if (!on) {
            say("off", 0xAAAAAA);
        } else if (held) {
            say("held", 0xAAAAAA);
        } else if (rest > 0) {
            say("resting", 0xFF9A3C);
        } else {
            findWork();
            if (recipe != null && canRun()) {
                phase = kelvin <= Beam.COOL_ENOUGH ? Phase.RAMP : Phase.COOL;
                if (phase == Phase.RAMP) clearReason();
                say("cool", 0x9CD8FF);
                sync(false);
                return;
            }
        }
        if (seenStatus != statusCode) {
            seenStatus = statusCode;
            sync(false);
        }
    }

    /** Screens open on this desk. */
    int viewers;
    private int statusCode;
    private int seenStatus;

    /** Looks for a recipe when the injector has changed, and every five seconds just in case. */
    private void findWork() {
        InjectorBlockEntity in = injectorPart();
        if (in == null) return;
        double reach = Beam.energy(ring.count(Kind.CAVITY), ring.sharpness, dial, cooling > 0 ? Beam.settles(heat, cooling) : Beam.COLD);
        boolean again = Math.floorMod(level.getGameTime(), 100) < THINK; // recipes can be reloaded, and rings can grow
        if (in.changes != seenInjector || again || recipe != null && recipe.value().energy() > reach) {
            seenInjector = in.changes;
            recipe = CollidingRecipe.find(level, in.input(), reach);
            recipeId = recipe == null ? null : recipe.id();
            need = recipe == null ? 0 : recipe.value().energy();
            shownRecipe = recipeId;
        }
        if (recipe == null) say("no_input", 0xC8D4DC);
    }

    /** Everything that could stand in the way of a start, in the order you would fix it. */
    private boolean canRun() {
        CollidingRecipe r = recipe.value();
        if (cooling <= 0) return no("no_coolant");
        double willBe = Beam.settles(heat, cooling);
        if (willBe >= Beam.QUENCH - 5) return no("short_coolant", Mth.ceil(heat), Mth.floor(cooling));
        double reach = Beam.energy(ring.count(Kind.CAVITY), ring.sharpness, dial, willBe);
        if (reach < r.energy()) return no("too_weak", Mth.ceil(r.energy()), Mth.floor(reach));
        if (!hasRoom(r)) return no("full");
        // enough to get the beam up and keep it for a while
        double full = draw + (double) r.fe() / r.time() * Beam.speed(reach, r.energy());
        if (energy < Math.min(BUFFER * 0.95, (double) draw * (Beam.rampTicks(ring.length()) * 2 + 200))) return no("low_power", Beam.si(Math.round(full)));
        return true;
    }

    private boolean hasRoom(CollidingRecipe r) {
        List<ItemStack> all = new ArrayList<>();
        for (CollidingRecipe.Result x : r.results()) all.add(x.stack());
        for (DetectorBlockEntity hall : hallParts()) if (hall.hasRoom(all)) return true;
        return false;
    }

    private boolean no(String why, Object... args) {
        say(why, 0xFFC850, args);
        return false;
    }

    private void say(String key, int colour, Object... args) {
        status = Component.translatable("status.haldencollider." + key, args);
        statusColour = colour;
        statusCode = status.hashCode();
    }

    /** Lets the beam go quietly. */
    private void stop(String why) {
        phase = Phase.IDLE;
        progress = 0;
        recipe = null;
        recipeId = null;
        seenInjector = -1;
        if (why != null) {
            rest = 40;
            reason = why;
            notices = withReason(faults);
        }
        setChanged();
        sync(true);
    }

    /** The beam has to go somewhere. It goes into one piece of the ring. */
    private void dump(String why) {
        boolean had = beam > 1;
        phase = Phase.IDLE;
        progress = 0;
        beam = 0;
        recipe = null;
        recipeId = null;
        seenInjector = -1;
        rest = 100;
        BlockPos hit = null;
        if (had) {
            for (int tries = 0; tries < 40 && hit == null; tries++) {
                int i = level.random.nextInt(ring.length());
                BlockPos p = ring.path.get(i);
                if (!ring.cells.get(i).kind().burns() || nearHall(p) || !level.isLoaded(p)) continue;
                BlockState s = level.getBlockState(p);
                if (!s.hasProperty(BeamBlock.SCORCHED)) continue;
                level.setBlock(p, s.setValue(BeamBlock.SCORCHED, true), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                hit = p;
            }
            BlockPos at = hit == null ? worldPosition : hit;
            level.playSound(null, at, HaldenCollider.S_DUMP.get(), SoundSource.BLOCKS, 3F, 1F);
            if (!at.closerThan(worldPosition, 32)) level.playSound(null, worldPosition, HaldenCollider.S_DUMP.get(), SoundSource.BLOCKS, 1.5F, 1F);
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.LARGE_SMOKE, at.getX() + 0.5, at.getY() + 0.7, at.getZ() + 0.5, 30, 0.4, 0.4, 0.4, 0.02);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.getX() + 0.5, at.getY() + 0.7, at.getZ() + 0.5, 40, 0.5, 0.5, 0.5, 0.4);
            }
            award("dump");
        }
        reason = why;
        retrace();
        setChanged();
        sync(true);
    }

    /** Puts why the last run ended above the faults. It stays until the next beam. */
    private List<Notice> withReason(List<Notice> faults) {
        List<Notice> list = new ArrayList<>();
        if (reason != null) list.add(new Notice(Component.translatable("notice.haldencollider." + reason), null));
        list.addAll(faults);
        return list;
    }

    private void clearReason() {
        if (reason == null) return;
        reason = null;
        notices = faults;
        sync(true);
    }

    private boolean nearHall(BlockPos p) {
        for (BlockPos h : halls) if (h.distManhattan(p) <= DetectorBlockEntity.REACH) return true;
        return false;
    }

    // ================================================================ the ring
    private void retrace() {
        Ring old = ring;
        dirty = false;
        ring = Ring.trace(pos -> {
            if (!level.isLoaded(pos)) return Ring.UNLOADED;
            BlockState s = level.getBlockState(pos);
            return s.getBlock() instanceof BeamBlock b ? b.cell(s) : null;
        }, worldPosition);
        if (ring.waiting) { // come back when the chunk is there
            dirty = true;
            retry = 40;
        }
        if (old != null && old.closed) for (int i = 0; i < old.length(); i++) if (old.cells.get(i).kind() == Kind.CAVITY) level.invalidateCapabilities(old.path.get(i));
        watch.clear();
        pumps.clear();
        halls.clear();
        LongOpenHashSet near = new LongOpenHashSet();
        track = new byte[ring.length()];
        for (int i = 0; i < ring.length(); i++) {
            BlockPos p = ring.path.get(i);
            Kind k = ring.cells.get(i).kind();
            watch.add(p.asLong());
            near.add(ChunkPos.asLong(p));
            if (k == Kind.PUMP) pumps.add(p);
            if (k == Kind.DETECTOR && ring.cells.get(i).ready()) halls.add(p);
            BlockPos q = i + 1 < ring.length() ? ring.path.get(i + 1) : ring.closed ? worldPosition : null;
            Direction d = q == null ? ring.cells.get(i).b() : Direction.fromDelta(q.getX() - p.getX(), 0, q.getZ() - p.getZ());
            track[i] = (byte) ((d == null ? 0 : d.get2DDataValue()) | k.ordinal() << 2 | (ring.cells.get(i).scorched() ? 32 : 0));
        }
        injector = ring.first(Kind.INJECTOR);
        chunks = ring.closed ? near.toLongArray() : new long[0];
        paused = false;
        List<Notice> list = new ArrayList<>();
        for (Ring.Fault f : ring.faults) {
            watch.add(f.pos().asLong());
            int n = f.number();
            if (f.key().equals("hall") && level.getBlockEntity(f.pos()) instanceof DetectorBlockEntity hall) n = hall.missingCount();
            list.add(new Notice(Component.translatable("fault.haldencollider." + f.key(), n), f.key().startsWith("no_") || f.key().equals("too_short") ? null : f.pos()));
        }
        faults = list;
        notices = withReason(list);
        closed = ring.closed;
        cavities = ring.count(Kind.CAVITY);
        corners = ring.corners;
        seenInjector = -1;
        recipe = null;
        if (recipeId != null) recipe = level.getRecipeManager().byKey(recipeId).filter(r -> r.value() instanceof CollidingRecipe).map(ControllerBlockEntity::cast).orElse(null);
        if (ring.closed) {
            for (int i = 0; i < ring.length(); i++) if (ring.cells.get(i).kind() == Kind.CAVITY) level.invalidateCapabilities(ring.path.get(i));
            if (old == null || !old.closed) award("ring");
        }
        trackVersion++;
        if (ring.waiting) say("waiting", 0xAAAAAA);
        else think();
        sync(true);
    }

    @SuppressWarnings("unchecked")
    private static RecipeHolder<CollidingRecipe> cast(RecipeHolder<?> holder) {
        return (RecipeHolder<CollidingRecipe>) holder;
    }

    private InjectorBlockEntity injectorPart() {
        return injector != null && level.isLoaded(injector) && level.getBlockEntity(injector) instanceof InjectorBlockEntity in ? in : null;
    }

    private List<DetectorBlockEntity> hallParts() {
        List<DetectorBlockEntity> list = new ArrayList<>(halls.size());
        for (BlockPos p : halls) if (level.isLoaded(p) && level.getBlockEntity(p) instanceof DetectorBlockEntity hall) list.add(hall);
        return list;
    }

    private void setLamp(boolean lit) {
        BlockState s = getBlockState();
        if (s.getValue(ControllerBlock.ACTIVE) != lit) level.setBlock(worldPosition, s.setValue(ControllerBlock.ACTIVE, lit), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private void award(String name) {
        if (!(level instanceof ServerLevel server)) return;
        for (ServerPlayer p : server.getServer().getPlayerList().getPlayers()) {
            if (p.getUUID().equals(owner) || p.level() == level && p.blockPosition().closerThan(worldPosition, 48)) HaldenCollider.award(p, name);
        }
    }

    // ================================================================ saving and telling the clients
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putInt("energy", energy);
        tag.putInt("runs", runs);
        if (owner != null) tag.putUUID("owner", owner);
        if (recipeId != null) tag.putString("recipe", recipeId.toString());
        live(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        energy = Mth.clamp(tag.getInt("energy"), 0, BUFFER);
        runs = tag.getInt("runs");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        recipeId = tag.contains("recipe") ? ResourceLocation.tryParse(tag.getString("recipe")) : null;
        readLive(tag);
        readShown(tag, lookup);
    }

    private void live(CompoundTag tag) {
        tag.putInt("dial", dial);
        tag.putBoolean("on", on);
        tag.putFloat("kelvin", (float) kelvin);
        tag.putFloat("beam", beam);
        tag.putFloat("progress", progress);
        tag.putByte("phase", (byte) phase.ordinal());
    }

    private void readLive(CompoundTag tag) {
        dial = tag.contains("dial") ? Mth.clamp(tag.getInt("dial"), Beam.MIN_DIAL, Beam.MAX_DIAL) : 100;
        on = !tag.contains("on") || tag.getBoolean("on");
        kelvin = tag.contains("kelvin") ? tag.getFloat("kelvin") : Beam.ROOM;
        beam = tag.getFloat("beam");
        progress = tag.getFloat("progress");
        phase = PHASES[Mth.clamp(tag.getByte("phase"), 0, PHASES.length - 1)];
    }

    /** The numbers for the screen. all: the track and the faults as well, only sent when they change. */
    private void shown(CompoundTag tag, HolderLookup.Provider lookup, boolean all) {
        live(tag);
        tag.putFloat("top", top);
        tag.putFloat("need", recipe == null && shownRecipe == null ? 0 : need);
        tag.putLong("draw", draw);
        tag.putFloat("heat", heat);
        tag.putFloat("cooling", cooling);
        tag.putInt("stored", energy);
        tag.putString("status", Component.Serializer.toJson(status, lookup));
        tag.putInt("colour", statusColour);
        if (shownRecipe != null) tag.putString("shown", shownRecipe.toString());
        if (!all) return;
        tag.putByteArray("track", track);
        tag.putBoolean("closed", closed);
        tag.putInt("corners", corners);
        tag.putInt("cavities", cavities);
        ListTag list = new ListTag();
        for (Notice n : notices) {
            CompoundTag t = new CompoundTag();
            t.putString("text", Component.Serializer.toJson(n.text, lookup));
            if (n.pos != null) t.putLong("pos", n.pos.asLong());
            list.add(t);
        }
        tag.put("notices", list);
    }

    private void readShown(CompoundTag tag, HolderLookup.Provider lookup) {
        if (!tag.contains("status")) return;
        top = tag.getFloat("top");
        need = tag.getFloat("need");
        draw = tag.getLong("draw");
        heat = tag.getFloat("heat");
        cooling = tag.getFloat("cooling");
        stored = tag.getInt("stored");
        Component c = Component.Serializer.fromJson(tag.getString("status"), lookup);
        status = c == null ? Component.empty() : c;
        statusColour = tag.getInt("colour");
        shownRecipe = tag.contains("shown") ? ResourceLocation.tryParse(tag.getString("shown")) : null;
        if (!tag.contains("track")) return;
        track = tag.getByteArray("track");
        closed = tag.getBoolean("closed");
        corners = tag.getInt("corners");
        cavities = tag.getInt("cavities");
        List<Notice> list = new ArrayList<>();
        for (Tag t : tag.getList("notices", Tag.TAG_COMPOUND)) {
            CompoundTag n = (CompoundTag) t;
            Component text = Component.Serializer.fromJson(n.getString("text"), lookup);
            if (text != null) list.add(new Notice(text, n.contains("pos") ? BlockPos.of(n.getLong("pos")) : null));
        }
        notices = list;
        trackVersion++;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        CompoundTag tag = super.getUpdateTag(lookup);
        shown(tag, lookup, true);
        return tag;
    }

    private void sync(boolean all) {
        if (!(level instanceof ServerLevel server)) return;
        ClientboundBlockEntityDataPacket packet = ClientboundBlockEntityDataPacket.create(this, (be, lookup) -> {
            CompoundTag tag = new CompoundTag();
            shown(tag, lookup, all);
            return tag;
        });
        for (ServerPlayer p : server.getChunkSource().chunkMap.getPlayers(new ChunkPos(worldPosition), false)) p.connection.send(packet);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider lookup) {
        CompoundTag tag = packet.getTag();
        readLive(tag);
        readShown(tag, lookup);
    }

    /** The positions of the track, on the client. */
    public List<BlockPos> positions() {
        List<BlockPos> list = new ArrayList<>(track.length);
        BlockPos p = worldPosition;
        for (byte b : track) {
            list.add(p);
            p = p.relative(Direction.from2DDataValue(b & 3));
        }
        return list;
    }

    /** For Ponder scenes: walks the ring in a pretend world on the client and lights it up with this much beam. 0 puts it out. */
    public void demo(float tev) {
        retrace();
        beam = top = tev;
        stored = BUFFER / 2;
        kelvin = Beam.COLD;
    }
}
