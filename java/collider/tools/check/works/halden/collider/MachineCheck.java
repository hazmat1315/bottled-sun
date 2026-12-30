package works.halden.collider;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.ticks.LevelTickAccess;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.GameData;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** Runs the real blocks and the real desk in a pretend world made of a hash map. No game, no server. */
public final class MachineCheck {
    static int bad;

    static void check(boolean ok, String what) {
        System.out.println((ok ? "ok    " : "WRONG ") + what);
        if (!ok) bad++;
    }

    static class Pretend extends Level {
        Map<BlockPos, BlockState> blocks;
        Map<BlockPos, BlockEntity> entities;
        Map<BlockPos, Integer> due;
        Map<String, Integer> sounds;
        long time;
        int asleepFrom, events;
        RecipeManager recipes;
        RegistryAccess access;

        private Pretend() {
            super(null, null, null, null, null, false, false, 0, 0);
        }

        @Override public BlockState getBlockState(BlockPos p) { return blocks.getOrDefault(p, Blocks.AIR.defaultBlockState()); }
        @Override public BlockEntity getBlockEntity(BlockPos p) { return entities.get(p); }
        @Override public boolean setBlock(BlockPos q, BlockState s, int flags, int depth) {
            BlockPos p = q.immutable();
            BlockState old = getBlockState(p);
            if (old == s) return false;
            blocks.put(p, s);
            old.onRemove(this, p, s, false);
            if (getBlockState(p) != s) return false;
            BlockEntity be = entities.get(p);
            if (s.getBlock() instanceof EntityBlock e) {
                if (be == null || !old.is(s.getBlock())) {
                    be = e.newBlockEntity(p, s);
                    be.setLevel(this);
                    entities.put(p, be);
                    be.onLoad();
                } else be.setBlockState(s);
            }
            s.onPlace(this, p, old, false);
            if ((flags & 16) == 0) for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                BlockState there = getBlockState(n), now = there.updateShape(d.getOpposite(), s, this, n, p);
                if (now != there) setBlock(n, now, flags & ~33, 10);
            }
            return true;
        }
        @Override public boolean setBlock(BlockPos p, BlockState s, int flags) { return setBlock(p, s, flags, 10); }
        @Override public void removeBlockEntity(BlockPos p) { BlockEntity be = entities.remove(p); if (be != null) be.setRemoved(); }
        @Override public boolean isLoaded(BlockPos p) { return p.getX() < asleepFrom; }
        @Override public long getGameTime() { return time; }
        @Override public RecipeManager getRecipeManager() { return recipes; }
        @Override public RegistryAccess registryAccess() { return access; }
        @Override public void playSound(Player x, BlockPos p, SoundEvent s, SoundSource c, float v, float f) { sounds.merge(s.getLocation().getPath(), 1, Integer::sum); }
        @Override public void playSeededSound(Player a, double b, double c, double d, Holder<SoundEvent> e, SoundSource f, float g, float h, long i) {}
        @Override public void playSeededSound(Player a, Entity b, Holder<SoundEvent> c, SoundSource d, float e, float f, long g) {}
        @Override public void blockEvent(BlockPos p, Block b, int i, int j) { events++; }
        @Override public void scheduleTick(BlockPos p, Block b, int n) { due.putIfAbsent(p.immutable(), n); }
        @Override public void invalidateCapabilities(BlockPos p) {}
        @Override public void blockEntityChanged(BlockPos p) {}
        @Override public void updateNeighbourForOutputSignal(BlockPos p, Block b) {}
        @Override public boolean hasNeighborSignal(BlockPos p) { return false; }
        @Override public ChunkSource getChunkSource() {
            return new ChunkSource() {
                @Override public ChunkAccess getChunk(int a, int b, ChunkStatus c, boolean d) { return null; }
                @Override public void tick(BooleanSupplier a, boolean b) {}
                @Override public String gatherStats() { return ""; }
                @Override public int getLoadedChunksCount() { return 0; }
                @Override public LevelLightEngine getLightEngine() { return null; }
                @Override public BlockGetter getLevel() { return null; }
                @Override public boolean hasChunk(int x, int z) { return x * 16 < asleepFrom; }
            };
        }
        @Override public void sendBlockUpdated(BlockPos a, BlockState b, BlockState c, int d) {}
        @Override public String gatherChunkSourceStats() { return ""; }
        @Override public Entity getEntity(int i) { return null; }
        @Override public TickRateManager tickRateManager() { return null; }
        @Override public MapItemSavedData getMapData(MapId i) { return null; }
        @Override public void setMapData(MapId i, MapItemSavedData d) {}
        @Override public MapId getFreeMapId() { return null; }
        @Override public void destroyBlockProgress(int a, BlockPos b, int c) {}
        @Override public Scoreboard getScoreboard() { return null; }
        @Override protected LevelEntityGetter<Entity> getEntities() { return null; }
        @Override public PotionBrewing potionBrewing() { return null; }
        @Override public void setDayTimeFraction(float f) {}
        @Override public float getDayTimeFraction() { return 0; }
        @Override public float getDayTimePerTick() { return 1; }
        @Override public void setDayTimePerTick(float f) {}
        @Override public LevelTickAccess<Block> getBlockTicks() { return null; }
        @Override public LevelTickAccess<Fluid> getFluidTicks() { return null; }
        @Override public void gameEvent(Holder<GameEvent> a, Vec3 b, GameEvent.Context c) {}
        @Override public void levelEvent(Player a, int b, BlockPos c, int d) {}
        @Override public List<? extends Player> players() { return List.of(); }
        @Override public Holder<Biome> getUncachedNoiseBiome(int a, int b, int c) { return null; }
        @Override public FeatureFlagSet enabledFeatures() { return FeatureFlagSet.of(); }
        @Override public float getShade(Direction d, boolean b) { return 1; }

        boolean cable;

        void run(int ticks) {
            for (int i = 0; i < ticks; i++) {
                if (cable) desk.energyIn.receiveEnergy(3_000_000, false);
                time++;
                for (BlockPos p : List.copyOf(due.keySet())) if (due.merge(p, -1, Integer::sum) <= 0) {
                    due.remove(p);
                    if (getBlockEntity(p) instanceof DetectorBlockEntity d) d.check(this);
                }
                for (BlockEntity be : List.copyOf(entities.values())) if (be instanceof ControllerBlockEntity c) c.serverTick();
            }
        }

        BlockState put(BlockPos p, Block b, Direction look, BlockPos against) {
            Direction face = Direction.UP;
            for (Direction d : Direction.values()) if (against != null && against.relative(d).equals(p)) face = d;
            BlockPos on = against == null ? p.below() : against;
            BlockPlaceContext c = new BlockPlaceContext(this, null, InteractionHand.MAIN_HAND, new ItemStack(b), new BlockHitResult(Vec3.atCenterOf(on), face, on, false)) {
                @Override public BlockPos getClickedPos() { return p; }
                @Override public Direction getHorizontalDirection() { return look; }
                @Override public float getRotation() { return look.toYRot() + 5; }
            };
            setBlock(p, b.getStateForPlacement(c), 3);
            return getBlockState(p);
        }
    }

    static sun.misc.Unsafe unsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }

    @SuppressWarnings("deprecation")
    static Pretend world(RegistryAccess access) throws Exception {
        Pretend w = (Pretend) unsafe().allocateInstance(Pretend.class);
        w.blocks = new HashMap<>();
        w.entities = new HashMap<>();
        w.due = new HashMap<>();
        w.sounds = new TreeMap<>();
        w.asleepFrom = 100000;
        w.time = 1000;
        w.access = access;
        unsafe().putObject(w, unsafe().objectFieldOffset(Level.class.getField("random")), RandomSource.create(5));
        w.recipes = new RecipeManager(access);
        return w;
    }

    /** A ring laid by hand, block by block, the way a player walks. */
    static List<BlockPos> lay(Pretend w, BlockPos from, int width, int depth) {
        List<BlockPos> path = new ArrayList<>();
        BlockPos p = from, last = null;
        int[] legs = {width - 1, depth - 1, width - 1, depth - 1};
        Direction[] dirs = {Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH};
        for (int leg = 0; leg < 4; leg++) for (int i = 0; i < legs[leg]; i++) {
            w.put(p, HaldenCollider.BEAM_PIPE.get(), dirs[leg], last);
            path.add(p);
            last = p;
            p = p.relative(dirs[leg]);
        }
        return path;
    }

    static ControllerBlockEntity desk;

    public static void main(String[] args) throws Exception {
        for (var m : net.neoforged.fml.loading.LoadingModList.class.getMethods()) if (m.getName().equals("of")) {
            Object[] a = new Object[m.getParameterCount()];
            for (int i = 0; i < a.length; i++) a[i] = m.getParameterTypes()[i] == Map.class ? new HashMap<>() : new ArrayList<>();
            m.invoke(null, a);
        }
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        IEventBus bus = BusBuilder.builder().markerType(net.neoforged.fml.event.IModBusEvent.class).build();
        GameData.unfreezeData();
        new HaldenCollider(bus);
        Constructor<RegisterEvent> maker = RegisterEvent.class.getDeclaredConstructor(ResourceKey.class, Registry.class);
        maker.setAccessible(true);
        for (Registry<?> r : List.of(BuiltInRegistries.SOUND_EVENT, BuiltInRegistries.BLOCK, BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK_ENTITY_TYPE, BuiltInRegistries.MENU, BuiltInRegistries.RECIPE_TYPE, BuiltInRegistries.RECIPE_SERIALIZER, BuiltInRegistries.CREATIVE_MODE_TAB))
            bus.post(maker.newInstance(r.key(), r));
        check(BuiltInRegistries.BLOCK.getKey(HaldenCollider.BEAM_PIPE.get()).toString().equals("haldencollider:beam_pipe"), "everything registers");
        for (Block b : BuiltInRegistries.BLOCK) if (BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(HaldenCollider.ID)) b.getStateDefinition().getPossibleStates().forEach(BlockState::initCache);
        int states = 0;
        for (Block b : BuiltInRegistries.BLOCK) if (BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(HaldenCollider.ID)) {
            String name = BuiltInRegistries.BLOCK.getKey(b).getPath();
            try (var in = MachineCheck.class.getResourceAsStream("/assets/haldencollider/blockstates/" + name + ".json")) {
                if (in == null) continue; // run without the jar
                var variants = JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonObject().getAsJsonObject("variants");
                for (BlockState s : b.getStateDefinition().getPossibleStates()) {
                    String key = String.join(",", s.getValues().entrySet().stream().map(e -> e.getKey().getName() + "=" + word(e.getKey(), e.getValue())).sorted().toList());
                    if (variants.keySet().stream().noneMatch(v -> String.join(",", Stream.of(v.split(",")).sorted().toList()).equals(key))) check(false, "no model for " + name + " " + key);
                    states++;
                }
                if (variants.size() != b.getStateDefinition().getPossibleStates().size()) check(false, "wrong number of variants: " + name);
            }
        }
        check(states > 0, "every block state has its model: " + states);
        BuiltInRegistries.ITEM.bindTags(Map.of());
        // coolant, as the data map would give it
        dataMap(BuiltInRegistries.ITEM, Coolant.ITEMS, Map.of(BuiltInRegistries.ITEM.getResourceKey(Items.BLUE_ICE).orElseThrow(), new Coolant(48000, 40), BuiltInRegistries.ITEM.getResourceKey(Items.ICE).orElseThrow(), new Coolant(6000, 20)));

        RegistryAccess access = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        // the recipe format, from JSON and over the network
        var ops = RegistryOps.create(JsonOps.INSTANCE, (HolderLookup.Provider) access);
        String json = "{\"inputs\":[{\"item\":\"minecraft:iron_ingot\",\"count\":4.0},{\"item\":\"minecraft:gold_ingot\"}],\"energy\":30,\"fe\":4.0E9,\"time\":400.0,\"results\":[{\"id\":\"minecraft:diamond\",\"count\":2},{\"id\":\"minecraft:emerald\",\"chance\":0.5,\"rare\":true}]}";
        CollidingRecipe two = new CollidingRecipe.Serializer().codec().codec().parse(ops, JsonParser.parseString(json)).getOrThrow();
        check(two.fe() == 4_000_000_000L && two.inputs().get(0).count() == 4 && two.results().get(1).rare() && two.time() == 400, "recipe from JSON: " + two.energy() + " TeV, " + two.fe() + " FE");
        for (Registry<?> r : List.of(BuiltInRegistries.ITEM, BuiltInRegistries.DATA_COMPONENT_TYPE)) { // as NeoForge does when the game starts
            Field f = net.neoforged.neoforge.registries.BaseMappedRegistry.class.getDeclaredField("sync");
            f.setAccessible(true);
            f.setBoolean(r, true);
        }
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), access);
        new CollidingRecipe.Serializer().streamCodec().encode(buf, two);
        CollidingRecipe back = new CollidingRecipe.Serializer().streamCodec().decode(buf);
        check(back.fe() == two.fe() && back.results().size() == 2 && back.inputs().get(1).getItems()[0].is(Items.GOLD_INGOT) && buf.readableBytes() == 0, "recipe over the network");
        String small = "{\"inputs\":[{\"item\":\"minecraft:iron_ingot\",\"count\":4}],\"energy\":20,\"fe\":8.0E7,\"time\":300,\"results\":[{\"id\":\"minecraft:diamond\",\"count\":2},{\"id\":\"minecraft:emerald\",\"chance\":0.5,\"rare\":true}]}";
        CollidingRecipe one = new CollidingRecipe.Serializer().codec().codec().parse(ops, JsonParser.parseString(small)).getOrThrow();

        Pretend w = world(access);
        Collection<RecipeHolder<?>> all = List.of(new RecipeHolder<>(HaldenCollider.id("two"), two), new RecipeHolder<>(HaldenCollider.id("one"), one));
        w.recipes.replaceRecipes(all);

        // ---------------------------------------------------------------- laying pipes
        BlockPos o = new BlockPos(0, 70, 0);
        List<BlockPos> path = lay(w, o, 14, 12);
        int corners = 0, linked = 0;
        for (BlockPos p : path) {
            BeamShape s = w.getBlockState(p).getValue(TrackBlock.SHAPE);
            if (s.corner()) corners++;
            if (BeamBlock.meets(w, p, s.a) && BeamBlock.meets(w, p, s.b)) linked++;
        }
        check(corners == 4 && linked == path.size(), "48 pipes laid by hand join into a ring by themselves: " + corners + " corners, " + linked + " joined");

        // break a pipe and put a machine in, as a player would
        BlockPos at = path.get(3);
        w.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
        BlockState s = w.put(at, HaldenCollider.COLLIDER_CONTROLLER.get(), Direction.SOUTH, null);
        check(((ControllerBlock) s.getBlock()).shape(s) == BeamShape.EW, "the desk joins the tube when you look across it: " + s.getValue(ControllerBlock.FACING));
        w.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
        s = w.put(at, HaldenCollider.COLLIDER_CONTROLLER.get(), Direction.EAST, path.get(2));
        check(((ControllerBlock) s.getBlock()).shape(s) == BeamShape.EW, "and when you look along it: " + s.getValue(ControllerBlock.FACING));
        desk = (ControllerBlockEntity) w.getBlockEntity(at);
        w.run(20);
        show("only pipes and a desk");
        check(desk.closed && notice("corner_pipe"), "corners made of pipe are reported");
        for (BlockPos p : path) if (w.getBlockState(p).getBlock() == HaldenCollider.BEAM_PIPE.get() && w.getBlockState(p).getValue(TrackBlock.SHAPE).corner()) {
            w.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            check(w.put(p, HaldenCollider.BENDING_MAGNET.get(), Direction.NORTH, null).getValue(TrackBlock.SHAPE).corner(), "a magnet in the gap bends the right way");
        }
        swap(w, path.get(5), HaldenCollider.INJECTOR.get());
        for (int i : new int[] {7, 8, 9, 10, 15, 16}) swap(w, path.get(i), HaldenCollider.ACCELERATOR_CAVITY.get());
        for (int i : new int[] {17, 18}) swap(w, path.get(i), HaldenCollider.CRYO_PUMP.get());
        BlockPos hall = path.get(30);
        swap(w, hall, HaldenCollider.DETECTOR.get());
        w.run(20);
        show("all parts, no hall");
        check(notice("hall"), "the unfinished hall is reported");
        DetectorBlockEntity det = (DetectorBlockEntity) w.getBlockEntity(hall);
        check(det.missingCount() == 120, "it misses 120 blocks: " + det.missingCount());
        int trackers = 0, yokes = 0;
        for (int x = -2; x <= 2; x++) for (int y = -2; y <= 2; y++) for (int z = -2; z <= 2; z++) {
            int r = Math.max(Math.abs(y), Math.abs(z)); // tube along x here
            if (r == 0) continue;
            w.setBlock(hall.offset(x, y, z), (r == 1 ? HaldenCollider.DETECTOR_TRACKER : HaldenCollider.DETECTOR_YOKE).get().defaultBlockState(), 3);
            if (r == 1) trackers++; else yokes++;
        }
        w.run(20);
        check(det.isFormed() && trackers == 40 && yokes == 80 && w.getBlockState(hall.above(2)).getValue(BeamBlock.FORMED), "40 trackers and 80 yokes make the hall");
        show("hall done");
        w.setBlock(hall.offset(1, 2, 0), Blocks.AIR.defaultBlockState(), 3);
        w.run(5);
        check(!det.isFormed() && !w.getBlockState(hall.above(2)).getValue(BeamBlock.FORMED), "taking one yoke away opens it");
        w.setBlock(hall.offset(1, 2, 0), HaldenCollider.DETECTOR_YOKE.get().defaultBlockState(), 3);
        w.run(20);
        check(det.isFormed() && desk.notices.isEmpty(), "and putting it back closes it. Nothing left to complain about");

        // ---------------------------------------------------------------- running
        InjectorBlockEntity in = (InjectorBlockEntity) w.getBlockEntity(path.get(5));
        PumpBlockEntity pumpA = (PumpBlockEntity) w.getBlockEntity(path.get(17)), pumpB = (PumpBlockEntity) w.getBlockEntity(path.get(18));
        w.run(20);
        check(status("no_input"), "waits for something to collide");
        check(in.automation().insertItem(0, new ItemStack(Items.STICK), false).getCount() == 1, "the injector refuses a stick");
        check(in.automation().insertItem(0, new ItemStack(Items.IRON_INGOT, 64), false).isEmpty() && in.automation().insertItem(1, new ItemStack(Items.IRON_INGOT, 5), false).getCount() == 5, "and does not take iron twice");
        w.run(20);
        check(status("no_coolant"), "asks for coolant");
        check(pumpA.automation().insertItem(0, new ItemStack(Items.ICE, 64), false).isEmpty(), "pump takes ice");
        w.run(20);
        show("one pump with ice");
        check(status("short_coolant"), "one pump with ice is not enough");
        pumpA.items.setStackInSlot(0, ItemStack.EMPTY);
        pumpA.automation().insertItem(0, new ItemStack(Items.BLUE_ICE, 64), false);
        pumpB.automation().insertItem(0, new ItemStack(Items.BLUE_ICE, 64), false);
        w.run(20);
        check(status("low_power"), "asks for power");
        desk.energyIn.receiveEnergy(Integer.MAX_VALUE, false);
        int before = desk.energyIn.getEnergyStored();
        w.run(12);
        show("start");
        int t = 0;
        while (desk.phase != ControllerBlockEntity.Phase.COLLIDE && t < 2000) { w.run(1); t++; }
        show("colliding after " + t + " ticks");
        check(t < 700, "cooled down and at full beam in " + t / 20 + " s");
        int c = 0;
        while (det.items.getStackInSlot(0).isEmpty() && c < 2000) { w.run(1); c++; }
        show("result after " + c + " more ticks");
        check(det.items.getStackInSlot(0).is(Items.DIAMOND) && in.items.getStackInSlot(0).getCount() == 60, "diamonds in the detector, 4 iron used");
        double speed = Beam.speed(desk.top, 20);
        check(Math.abs(c - 300 / speed) < 25, "the run took " + c + " ticks, " + Math.round(300 / speed) + " expected");
        check(det.automation().extractItem(0, 64, true).getCount() == 2 && det.automation().insertItem(0, new ItemStack(Items.DIAMOND), true).getCount() == 1, "the hall gives and does not take");
        long used = before - desk.energyIn.getEnergyStored();
        System.out.println("      first run used " + used / 1_000_000 + " million FE, recipe 80");
        w.run(2);
        check(desk.phase == ControllerBlockEntity.Phase.RAMP && desk.beam > 5, "and straight on with the beam that is left: " + desk.beam);

        // ---------------------------------------------------------------- saving
        CompoundTag tag = desk.saveWithFullMetadata(access);
        ControllerBlockEntity copy = new ControllerBlockEntity(desk.getBlockPos(), desk.getBlockState());
        copy.loadWithComponents(tag, access);
        check(copy.phase == desk.phase && copy.beam == desk.beam && copy.energyIn.getEnergyStored() == desk.energyIn.getEnergyStored(), "saves and loads in the middle of a run");
        ControllerBlockEntity client = new ControllerBlockEntity(desk.getBlockPos(), desk.getBlockState());
        client.loadWithComponents(desk.getUpdateTag(access), access);
        check(client.positions().equals(rotated(path, 3)) || new java.util.HashSet<>(client.positions()).equals(new java.util.HashSet<>(path)) && client.positions().size() == path.size(), "the client knows the whole track");
        CompoundTag pump = pumpA.saveWithFullMetadata(access);
        PumpBlockEntity pumpCopy = new PumpBlockEntity(pumpA.getBlockPos(), pumpA.getBlockState());
        pumpCopy.loadWithComponents(pump, access);
        check(pumpCopy.cold == pumpA.cold && pumpCopy.items.getStackInSlot(0).getCount() == pumpA.items.getStackInSlot(0).getCount(), "pump saves: " + (int) pumpA.cold + " cold left, " + pumpA.items.getStackInSlot(0).getCount() + " ice");
        w.entities.put(desk.getBlockPos(), copy);
        desk.setRemoved();
        copy.setLevel(w);
        copy.clearRemoved();
        copy.onLoad();
        desk = copy;
        w.run(1);
        check(desk.phase == ControllerBlockEntity.Phase.RAMP && desk.beam > 5, "goes on after loading");

        // ---------------------------------------------------------------- a chunk goes to sleep
        w.run(60);
        float beam = desk.beam, progress = desk.progress;
        int fe = desk.energyIn.getEnergyStored();
        w.asleepFrom = path.stream().mapToInt(BlockPos::getX).max().orElse(0) - 2 >> 4 << 4;
        if (w.asleepFrom <= desk.getBlockPos().getX()) w.asleepFrom = 16;
        System.out.println("      asleep from x = " + w.asleepFrom);
        w.asleepFrom = 0; // the desk still ticks: pretend everything else is gone
        w.run(100);
        int after = desk.energyIn.getEnergyStored();
        w.run(100);
        check(desk.energyIn.getEnergyStored() == after && status("paused"), "pauses while part of the ring is asleep, and uses nothing");
        w.asleepFrom = 100000;
        w.run(60);
        check(desk.energyIn.getEnergyStored() < after && desk.beam >= beam - 1, "and wakes up with its beam: " + beam + " -> " + desk.beam);

        w.cable = true;
        // ---------------------------------------------------------------- losing the coolant
        while (desk.phase != ControllerBlockEntity.Phase.COLLIDE) w.run(1);
        pumpA.items.setStackInSlot(0, ItemStack.EMPTY);
        pumpB.items.setStackInSlot(0, ItemStack.EMPTY);
        pumpA.cold = pumpB.cold = 0;
        desk.progress = -5; // a long run, so that it can not finish in time
        int warm = 0;
        boolean warned = false;
        while (desk.beam > 0 && warm < 1000) { w.run(1); warm++; warned |= status("warming"); }
        show("no coolant");
        long burnt = path.stream().filter(p -> w.getBlockState(p).hasProperty(BeamBlock.SCORCHED) && w.getBlockState(p).getValue(BeamBlock.SCORCHED)).count();
        check(burnt == 1 && warned && notice("no_coolant") && notice("scorched"), "after " + warm + " ticks of warning the beam is lost and one part is scorched");
        BlockPos hurt = path.stream().filter(p -> w.getBlockState(p).hasProperty(BeamBlock.SCORCHED) && w.getBlockState(p).getValue(BeamBlock.SCORCHED)).findFirst().orElseThrow();
        check(desk.notices.stream().anyMatch(n -> hurt.equals(n.pos())), "the desk names the place");
        w.run(200);
        w.setBlock(hurt, w.getBlockState(hurt).setValue(BeamBlock.SCORCHED, false), 3);
        pumpA.items.setStackInSlot(0, new ItemStack(Items.BLUE_ICE, 64));
        pumpB.items.setStackInSlot(0, new ItemStack(Items.BLUE_ICE, 64));
        w.run(700);
        show("repaired");
        check(desk.phase == ControllerBlockEntity.Phase.COLLIDE || desk.phase == ControllerBlockEntity.Phase.RAMP, "repaired and running again");

        // ---------------------------------------------------------------- a full detector, the buttons, and a broken ring
        for (int i = 0; i < 9; i++) det.items.setStackInSlot(i, new ItemStack(Items.DIRT, 64));
        w.run(700);
        check(status("full") && det.items.getStackInSlot(0).is(Items.DIRT), "stops when the detector is full");
        for (int i = 0; i < 9; i++) det.items.setStackInSlot(i, ItemStack.EMPTY);
        w.run(300);
        check(desk.press(1) && desk.dial == 90 && desk.press(0) && !desk.on, "buttons");
        w.run(30);
        check(desk.phase == ControllerBlockEntity.Phase.IDLE && status("off"), "switches off without harm");
        desk.press(0);
        w.run(500);
        w.setBlock(path.get(40), Blocks.AIR.defaultBlockState(), 3);
        w.run(20);
        show("a pipe is gone");
        check(!desk.closed && desk.notices.get(0).pos().equals(path.get(40)) && status("open") && desk.beam < 60, "a missing pipe is found at its place");
        burnt = path.stream().filter(p -> w.getBlockState(p).hasProperty(BeamBlock.SCORCHED) && w.getBlockState(p).getValue(BeamBlock.SCORCHED)).count();
        check(burnt == 0, "opening the ring by hand burns nothing");
        w.put(path.get(40), HaldenCollider.BEAM_PIPE.get(), Direction.NORTH, null);
        w.run(20);
        check(desk.closed && desk.notices.isEmpty(), "and the ring is whole again");

        // power runs out
        in.items.setStackInSlot(1, new ItemStack(Items.GOLD_INGOT, 10));
        w.run(40);
        show("two inputs, 10 million FE per tick");
        w.run(700);
        check(status("slow"), "a cable that is too thin only makes it slow");
        show("cable cut");
        w.cable = false;
        check(desk.phase == ControllerBlockEntity.Phase.COLLIDE, "the bigger recipe runs on a cable of 3 million FE per tick for a while");
        w.run(900);
        show("power gone");
        check(notice("no_power") && desk.beam == 0, "without power the beam is lost");
        System.out.println("sounds " + w.sounds + ", collision events " + w.events);
        long n = System.nanoTime();
        w.run(20000);
        System.out.printf("one tick of the desk: %.2f microseconds%n", (System.nanoTime() - n) / 20000 / 1000.0);
        System.out.println(bad == 0 ? "ALL FINE" : bad + " WRONG");
        System.exit(bad);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static String word(net.minecraft.world.level.block.state.properties.Property p, Comparable v) {
        return p.getName(v);
    }

    static List<BlockPos> rotated(List<BlockPos> l, int by) {
        List<BlockPos> r = new ArrayList<>(l.subList(by, l.size()));
        r.addAll(l.subList(0, by));
        return r;
    }

    static void swap(Pretend w, BlockPos p, Block b) {
        w.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        w.put(p, b, Direction.UP.getClockWise(Direction.Axis.Z), null);
    }

    static boolean status(String key) {
        return desk.status.toString().contains("status.haldencollider." + key + "'");
    }

    static boolean notice(String key) {
        return desk.notices.stream().anyMatch(n -> n.text().toString().contains(".haldencollider." + key + "'"));
    }

    static void show(String title) {
        System.out.printf("   -- %s: %s, beam %.1f of %.1f, %.0f K, heat %.0f / %.0f, %d MFE, %s %s%n", title, desk.phase, desk.beam, desk.top, desk.kelvin, desk.heat, desk.cooling, desk.energyIn.getEnergyStored() / 1_000_000,
                desk.status.toString().replaceAll(".*status.haldencollider.([a-z_]+).*", "$1"), desk.notices.stream().map(n -> n.text().toString().replaceAll(".*haldencollider.([a-z_]+).*", "$1") + " " + (n.pos() == null ? "" : n.pos().toShortString())).toList());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static <R, T> void dataMap(Registry<R> registry, DataMapType<R, T> type, Map<ResourceKey<R>, T> values) throws Exception {
        Class<?> c = registry.getClass();
        while (c != null) {
            for (Field f : c.getDeclaredFields()) if (f.getName().equals("dataMaps")) {
                f.setAccessible(true);
                ((Map) f.get(registry)).put(type, values);
                return;
            }
            c = c.getSuperclass();
        }
        throw new IllegalStateException("no data maps");
    }
}
