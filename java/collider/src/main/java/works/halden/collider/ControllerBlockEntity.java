package works.halden.collider;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** The desk, and the only thing in the ring that ticks. It says where the circle goes, puts pieces up and takes them down. */
public final class ControllerBlockEntity extends BlockEntity {
    public enum Phase { IDLE, COOL, RAMP, COLLIDE }

    public static final int BUFFER = 400_000_000;
    private static final int THINK = 10;
    /** Ticks of plain running that are always kept back. */
    private static final int RESERVE = 40;
    private static final Phase[] PHASES = Phase.values();

    /** Set by the client: hum, bead clock. */
    public static Consumer<ControllerBlockEntity> clientTicker = d -> {};
    public static Consumer<ControllerBlockEntity> clientGone = d -> {};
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
    private boolean greeted;

    // ---------------------------------------------------------------- worked out
    private Ring ring;
    private boolean dirty = true;
    private boolean paused;
    private boolean held;
    private int retry;
    private int rest;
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
    public int magnets;
    /** How many slots are filled. */
    public int filled;
    /** How many slots the circle has. Can only be changed while it is empty. */
    public int slots = 24;
    private RingShape shape;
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
        if (level != null) Index.add(level, this);
        if (level != null && !level.isClientSide) {
            held = level.hasNeighborSignal(worldPosition);
            dirty = true;
        }
    }

    @Override
    public void setRemoved() {
        if (level != null) Index.remove(level, this);
        if (level != null && level.isClientSide) clientGone.accept(this);
        super.setRemoved();
        if (level != null && !level.isClientSide) askAgain();
    }

    void touched() {
        dirty = true;
    }

    /** Pipes and cables remember what a block told them, also when it was nothing. Whenever the desk comes, goes or looks again, they have to ask again. */
    private void askAgain() {
        if (ring != null) for (int i = 0; i < ring.slots; i++) {
            Kind k = ring.cells[i] == null ? null : ring.cells[i].kind();
            if (k != null && k != Kind.PIPE && k != Kind.MAGNET) for (BlockPos p : blocks(i, k == Kind.DETECTOR)) level.invalidateCapabilities(p);
        }
    }

    /** The comparators round a piece. The one block that knows its contents is in the middle, where no comparator can touch it. */
    void tellComparators(int slot, Kind kind) {
        for (BlockPos p : blocks(slot, kind == Kind.DETECTOR)) level.updateNeighbourForOutputSignal(p, level.getBlockState(p).getBlock());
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
            case 3, 4 -> {
                if (!resize(button == 3 ? -1 : 1)) return false;
            }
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
        if (paused) {
            sync(false);
            return;
        }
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
        if (ring != null && ring.waiting) return;
        if (!level.isClientSide) for (long c : chunks) if (!isLoaded(c)) { // before anything is judged by a part that is only asleep
            if (!paused) say("paused", 0xAAAAAA);
            paused = true;
            return;
        }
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
            if (ring.gaps == slots) say("empty", 0xC8D4DC);
            else if (ring.closed) say("fault", 0xFF6A5A);
            else say("open", 0xFFC850, slots - ring.gaps, slots);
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
            for (int tries = 0; tries < 60 && hit == null; tries++) {
                int i = level.random.nextInt(slots);
                BlockPos p = core(i);
                if (ring.cells[i] == null || ring.cells[i].kind() == null || !ring.cells[i].kind().burns() || !level.isLoaded(p)) continue;
                BlockState s = level.getBlockState(p);
                if (!s.hasProperty(RingBlock.SCORCHED)) continue;
                level.setBlock(p, s.setValue(RingBlock.SCORCHED, true), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                hit = p;
            }
            BlockPos at = hit == null ? worldPosition : hit;
            level.playSound(null, at, HaldenCollider.S_DUMP.get(), SoundSource.BLOCKS, 3F, 1F);
            if (!at.closerThan(worldPosition, 32)) level.playSound(null, worldPosition, HaldenCollider.S_DUMP.get(), SoundSource.BLOCKS, 1.5F, 1F);
            if (level instanceof ServerLevel server) {
                server.sendParticles(ParticleTypes.LARGE_SMOKE, at.getX() + 0.5, at.getY() + 1.8, at.getZ() + 0.5, 50, 0.9, 0.4, 0.9, 0.03);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.getX() + 0.5, at.getY() + 1.7, at.getZ() + 0.5, 70, 1, 0.5, 1, 0.5);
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

    // ================================================================ where the circle goes
    static final byte COVERED = 32, BURNT = 16;

    public RingShape shape() {
        Direction back = getBlockState().getValue(ControllerBlock.FACING).getOpposite();
        double start = Math.atan2(-back.getStepZ(), -back.getStepX()); // slot 0 looks back at the desk
        if (shape == null || shape.slots != slots || shape.start != start) shape = new RingShape(slots, start);
        return shape;
    }

    /** The middle of the ring: behind the desk, two blocks up, so that the detector just stands on the ground. */
    public BlockPos centre() {
        return worldPosition.relative(getBlockState().getValue(ControllerBlock.FACING).getOpposite(), RingShape.deskToMiddle(slots)).above(2);
    }

    /** The block that says what is in a slot. */
    public BlockPos core(int slot) {
        int[] c = shape().core(shape().wrap(slot));
        return centre().offset(c[0], 0, c[1]);
    }

    /** What stands in a slot, straight from the world. Nothing for the two slots a detector covers. */
    public Kind kindAt(int slot) {
        BlockPos p = core(slot);
        return level != null && level.isLoaded(p) && level.getBlockState(p).getBlock() instanceof RingBlock b ? b.kind : null;
    }

    /** The slot of the piece that fills this one: itself, or the detector next door. -1 when it is free. */
    public int owner(int slot) {
        int s = shape().wrap(slot);
        if (kindAt(s) != null) return s;
        for (int d = -1; d <= 1; d += 2) if (kindAt(shape().wrap(s + d)) == Kind.DETECTOR) return shape().wrap(s + d);
        return -1;
    }

    private Ring.Cell look(int slot) {
        BlockPos p = core(slot);
        if (!level.isLoaded(p)) return Ring.UNLOADED;
        BlockState s = level.getBlockState(p);
        if (s.getBlock() instanceof RingBlock b && b.kind != null)
            return new Ring.Cell(b.kind, s.hasProperty(RingBlock.SCORCHED) && s.getValue(RingBlock.SCORCHED), !s.hasProperty(RingBlock.FORMED) || s.getValue(RingBlock.FORMED));
        return owner(slot) >= 0 ? Ring.COVERED : null;
    }

    /** Could this block belong to the ring? */
    boolean reaches(BlockPos pos) {
        BlockPos c = centre();
        int y = pos.getY() - c.getY();
        return Math.abs(y) <= 2 && shape().depth(pos.getX() - c.getX(), y, pos.getZ() - c.getZ()) <= RingShape.BARREL;
    }

    /** Is this exactly where the middle of a slot goes? */
    boolean middle(BlockPos pos) {
        BlockPos c = centre();
        return core(shape().slotAt(pos.getX() - c.getX(), pos.getZ() - c.getZ())).equals(pos);
    }

    /** The slot of the piece that this block is a part of, or -1. */
    public int pieceAt(BlockPos pos) {
        if (!reaches(pos)) return -1;
        BlockPos c = centre();
        int x = pos.getX() - c.getX(), y = pos.getY() - c.getY(), z = pos.getZ() - c.getZ(), owner = owner(shape().slotAt(x, z));
        if (owner < 0) return -1;
        return kindAt(owner) == Kind.DETECTOR ? shape().barrel(owner, x, y, z) ? owner : -1 : shape().tube(x, y, z) ? owner : -1;
    }

    private List<BlockPos> blocks(int slot, boolean detector) {
        BlockPos c = centre();
        List<BlockPos> list = new ArrayList<>();
        for (int[] p : shape().cells(slot, detector)) list.add(c.offset(p[0], p[1], p[2]));
        return list;
    }

    /** Another size, one step up or down. Only without any pieces. */
    private boolean resize(int step) {
        if (filled > 0) return false;
        int i = 0;
        while (i < RingShape.SIZES.length - 1 && RingShape.SIZES[i] < slots) i++;
        slots = RingShape.SIZES[Mth.clamp(i + step, 0, RingShape.SIZES.length - 1)];
        greeted = false;
        retrace();
        return true;
    }

    // ================================================================ putting pieces up and taking them down
    /** Why a piece can not go somewhere, or what happened. */
    public enum Put { DONE, FULL, NEEDS_THREE, IN_THE_WAY, STANDING_IN_IT, NOT_YOURS, TOO_FAR }

    /** The blocks that keep a piece out of a slot. Earth, stone and plants do not count: the piece digs itself in. */
    public List<BlockPos> obstacles(int slot, Kind kind) {
        List<BlockPos> list = new ArrayList<>();
        for (BlockPos p : blocks(slot, kind == Kind.DETECTOR)) {
            BlockState s = level.getBlockState(p);
            if (s.canBeReplaced() || s.is(HaldenCollider.DIGS) && !s.hasBlockEntity()) continue;
            if (s.getBlock() instanceof RingBlock && pieceAt(p) >= 0) continue; // one of ours, and it will be taken out first
            list.add(p);
        }
        return list;
    }

    /** Can this kind go here? It may take the place of plain pipe. */
    public boolean free(int slot, Kind kind) {
        int reach = kind == Kind.DETECTOR ? 1 : 0;
        for (int d = -reach; d <= reach; d++) {
            int o = owner(slot + d);
            if (o >= 0 && (kind == Kind.PIPE || kindAt(o) != Kind.PIPE)) return false;
        }
        return true;
    }

    /** Puts a piece up. The player pays outside of this. */
    public Put put(Player player, int slot, Kind kind) {
        slot = shape().wrap(slot);
        if (!free(slot, kind)) return kind == Kind.DETECTOR ? Put.NEEDS_THREE : Put.FULL;
        List<BlockPos> all = blocks(slot, kind == Kind.DETECTOR);
        for (BlockPos p : all) {
            if (!level.isLoaded(p)) return Put.TOO_FAR;
            if (level.isOutsideBuildHeight(p) || player != null && (!player.mayBuild() || !level.mayInteract(player, p))) return Put.NOT_YOURS;
        }
        if (!obstacles(slot, kind).isEmpty()) return Put.IN_THE_WAY;
        for (Player other : level.players()) if (!other.isSpectator()) for (BlockPos p : all) if (other.getBoundingBox().deflate(0.05).intersects(new AABB(p))) return Put.STANDING_IN_IT;
        int reach = kind == Kind.DETECTOR ? 1 : 0;
        for (int d = -reach; d <= reach; d++) { // the pipe that was here goes back in the bag
            int s = shape().wrap(slot + d);
            if (kindAt(s) != Kind.PIPE) continue;
            clear(s, Kind.PIPE);
            if (player != null && !player.hasInfiniteMaterials()) player.getInventory().placeItemBackInInventory(new ItemStack(HaldenCollider.part(Kind.PIPE)));
        }
        BlockPos middle = core(slot);
        Index.busy = true;
        try {
            BlockState skin = HaldenCollider.CASING.get().defaultBlockState();
            for (BlockPos p : all) if (!p.equals(middle)) level.setBlock(p, skin, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            level.setBlock(middle, HaldenCollider.part(kind).defaultBlockState(), Block.UPDATE_ALL);
        } finally {
            Index.busy = false;
        }
        if (kind != Kind.PIPE && kind != Kind.MAGNET) for (BlockPos p : all) level.invalidateCapabilities(p);
        dirty = true;
        retry = 0;
        return Put.DONE;
    }

    /** Takes the blocks of a piece away. What is inside it falls out by itself. */
    private void clear(int slot, Kind kind) {
        Index.busy = true;
        try {
            for (BlockPos p : blocks(slot, kind == Kind.DETECTOR)) {
                if (!(level.getBlockState(p).getBlock() instanceof RingBlock)) continue;
                level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                level.invalidateCapabilities(p);
            }
        } finally {
            Index.busy = false;
        }
        dirty = true;
        retry = 0;
    }

    /** One block of the ring was broken, so the whole piece comes down. kind: what that block was, nothing for casing. */
    void lost(BlockPos pos, Kind kind) {
        boolean nothing = Index.keepNothing;
        BlockPos c = centre();
        int slot = shape().slotAt(pos.getX() - c.getX(), pos.getZ() - c.getZ());
        if (kind == null) {
            slot = owner(slot);
            kind = slot < 0 ? null : kindAt(slot);
        } else if (!core(slot).equals(pos)) return;
        if (kind == null) return;
        clear(slot, kind);
        Index.keepNothing = false;
        if (!nothing) Block.popResource(level, pos, new ItemStack(HaldenCollider.part(kind)));
        level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_BREAK, SoundSource.BLOCKS, 1F, 0.8F);
    }

    /** The desk is gone, and the ring with it. Everything lands where the desk was. */
    void scrap() {
        boolean nothing = Index.keepNothing;
        for (int i = 0; i < slots; i++) {
            BlockPos p = core(i);
            level.getChunk(p); // the far side may be asleep
            Kind kind = kindAt(i);
            if (kind == null) continue;
            clear(i, kind);
            if (!nothing) net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), new ItemStack(HaldenCollider.part(kind)));
        }
        Index.keepNothing = false;
    }

    /** Builds a whole ring at once, for tests: one letter per slot. P pipe, M magnet, A cavity, I injector, D detector (and two dots), C cryo pump. */
    public String build(int size, String letters) {
        slots = size;
        shape = null;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < size; i++) {
            int k = "PMAxIDC".indexOf(letters.charAt(i % letters.length()));
            if (k < 0) continue;
            Put r = put(null, i, Kind.ALL[k]);
            if (r != Put.DONE) out.append(i).append(' ').append(r).append(' ');
            if (level.getBlockEntity(core(i)) instanceof DetectorBlockEntity hall) hall.finish();
        }
        retrace();
        return out.append(filled).append('/').append(slots).toString();
    }

    // ================================================================ the ring
    private void retrace() {
        Ring old = ring;
        dirty = false;
        ring = new Ring(slots, this::look);
        if (ring.waiting) { // come back when the chunk is there
            dirty = true;
            retry = 40;
        }
        pumps.clear();
        halls.clear();
        LongOpenHashSet near = new LongOpenHashSet();
        track = new byte[slots];
        for (int i = 0; i < slots; i++) {
            Ring.Cell c = ring.cells[i];
            if (c == null) continue;
            BlockPos p = core(i);
            near.add(ChunkPos.asLong(p));
            if (c.kind() == Kind.PUMP) pumps.add(p);
            if (c.kind() == Kind.DETECTOR && c.ready()) halls.add(p);
            track[i] = c == Ring.COVERED ? COVERED : (byte) (c.kind().ordinal() + 1 | (c.scorched() ? BURNT : 0));
        }
        int in = ring.first(Kind.INJECTOR);
        injector = in < 0 ? null : core(in);
        chunks = ring.closed ? near.toLongArray() : new long[0];
        paused = false;
        List<Notice> list = new ArrayList<>();
        for (Ring.Fault f : ring.faults) {
            int n = f.number();
            if (f.key().equals("hall") && level.getBlockEntity(core(f.slot())) instanceof DetectorBlockEntity hall) n = hall.missingCount();
            list.add(new Notice(Component.translatable("fault.haldencollider." + f.key(), n), f.slot() < 0 ? null : core(f.slot())));
        }
        faults = list;
        notices = withReason(list);
        closed = ring.closed;
        cavities = ring.count(Kind.CAVITY);
        magnets = ring.count(Kind.MAGNET);
        filled = slots - ring.gaps;
        seenInjector = -1;
        recipe = null;
        if (recipeId != null) recipe = level.getRecipeManager().byKey(recipeId).filter(r -> r.value() instanceof CollidingRecipe).map(ControllerBlockEntity::cast).orElse(null);
        if (ring.closed && !greeted) {
            greeted = true;
            award("ring");
        }
        trackVersion++;
        if (ring.waiting) say("waiting", 0xAAAAAA);
        else think();
        if (!level.isClientSide) askAgain();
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
        tag.putInt("slots", slots);
        tag.putBoolean("greeted", greeted);
        if (owner != null) tag.putUUID("owner", owner);
        if (recipeId != null) tag.putString("recipe", recipeId.toString());
        live(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        energy = Mth.clamp(tag.getInt("energy"), 0, BUFFER);
        runs = tag.getInt("runs");
        greeted = tag.getBoolean("greeted");
        if (tag.contains("slots")) slots = size(tag.getInt("slots"));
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
        tag.putInt("slots", slots);
        tag.putInt("magnets", magnets);
        tag.putInt("filled", filled);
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
        slots = size(tag.getInt("slots"));
        magnets = tag.getInt("magnets");
        filled = tag.getInt("filled");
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

    private static int size(int wanted) {
        for (int s : RingShape.SIZES) if (s == wanted) return s;
        return 24;
    }

    /** What the client thinks is in a slot: a kind, or nothing for a gap and for the slots next to a detector. */
    public Kind shownKind(int slot) {
        int t = slot < track.length ? track[slot] : 0;
        return t == 0 || t == COVERED ? null : Kind.ALL[Math.max(0, (t & 7) - 1)];
    }

    public boolean shownGap(int slot) {
        return slot >= track.length || track[slot] == 0;
    }

    public boolean shownBurnt(int slot) {
        return slot < track.length && track[slot] > 0 && (track[slot] & BURNT) != 0;
    }

    /** For Ponder scenes, which can only talk to a block in this way. 11: this many slots. 10: look at the ring again and light it up with this much beam, 0 puts it out. */
    @Override
    public boolean triggerEvent(int id, int param) {
        if (level == null || !level.isClientSide || id != 10 && id != 11) return super.triggerEvent(id, param);
        if (id == 11) slots = size(param);
        retrace();
        if (id == 11) return true;
        beam = top = param;
        stored = BUFFER / 2;
        kelvin = Beam.COLD;
        return true;
    }
}
