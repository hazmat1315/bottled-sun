import java.io.*; import java.nio.file.*; import java.util.*;
import com.google.gson.*;
import net.createmod.ponder.api.level.PonderLevel; import net.createmod.ponder.api.registration.StoryBoardEntry; import net.createmod.ponder.foundation.*; import net.createmod.ponder.foundation.element.*; import net.createmod.ponder.foundation.registration.*;
import net.minecraft.core.*; import net.minecraft.core.particles.ParticleOptions; import net.minecraft.core.registries.*; import net.minecraft.world.entity.*; import net.minecraft.world.level.*; import net.minecraft.world.level.block.*; import net.minecraft.world.level.block.state.*; import net.minecraft.world.level.levelgen.structure.templatesystem.*; import net.minecraft.world.phys.*;
/** Test only. SceneTest ids.txt mod-resources lang-out dump-dir [only]: runs every scene of the mod from the first tick to the last, presses rewind, writes the lang file and a picture list. */
public class SceneTest {
  static int particles;
  static PonderLevel world(Level base) { return new PonderLevel(BlockPos.ZERO, base) {
    @Override public void addParticle(ParticleOptions o, double x, double y, double z, double a, double b, double c) { SceneTest.particles++; }
    @Override public void addAlwaysVisibleParticle(ParticleOptions o, double x, double y, double z, double a, double b, double c) { SceneTest.particles++; }
    @Override public void addBlockDestroyEffects(BlockPos p, BlockState s) { }
  }; }
  static Object get(Object o, String n) throws Exception { var f = Harness.fld(o.getClass(), n); f.setAccessible(true); return f.get(o); }
  public static void main(String[] a) throws Exception {
    Set<String> missing = System.getProperty("missing") == null ? Set.of() : Set.of(System.getProperty("missing").split(","));
    Harness.boot(Path.of(a[0]), missing);
    new works.halden.ponder.HaldenPonder(Harness.MODS.get("bottledsun").bus);
    PonderIndex.addPlugin(new com.simibubi.create.foundation.ponder.CreatePonderPlugin()); PonderIndex.addPlugin(new works.halden.ponder.Plugin()); PonderIndex.addPlugin(new works.halden.ponder.OtherMods()); PonderIndex.addPlugin(new works.halden.ponder.MekPlugin()); if (!missing.contains("mekanism")) MekLook.world();
    TreeMap<String, String> lang = new TreeMap<>(); PonderIndex.getLangAccess().provideLang("haldenponder", lang::put);
    if (missing.isEmpty()) { Files.createDirectories(Path.of(a[2]).getParent()); Files.writeString(Path.of(a[2]), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(lang) + "\n"); }
    System.out.println("lang keys: " + lang.size());
    Map<String, String> tr = new HashMap<>(); try (InputStream in = Files.newInputStream(Path.of(a[2]))) { net.minecraft.locale.Language.loadFromJson(in, tr::put); }
    var ck = net.minecraft.client.resources.language.ClientLanguage.class.getDeclaredConstructors()[0]; ck.setAccessible(true); Object[] ca = new Object[ck.getParameterCount()]; for (int i = 0; i < ca.length; i++) ca[i] = ck.getParameterTypes()[i] == Map.class ? (i == 0 ? tr : Map.of()) : false;
    net.minecraft.client.resources.language.I18n.exists("x"); Harness.setS(net.minecraft.client.resources.language.I18n.class, "language", ck.newInstance(ca));
    FakeLevel base = FakeLevel.make(); int bad = 0; Set<String> done = new HashSet<>(); long total = 0;
    PonderLocalization loc = new PonderLocalization(); Path dump = Path.of(a[3]); Files.createDirectories(dump);
    for (var en : PonderIndex.getSceneAccess().getRegisteredEntries()) {
      StoryBoardEntry e = en.getValue(); if (!e.getNamespace().equals("haldenponder")) continue;
      PonderLevel w = world(base); StructureTemplate t; Path f = Path.of(a[1], "assets/haldenponder/ponder/" + e.getSchematicLocation().getPath() + ".nbt");
      try (InputStream in = Files.newInputStream(f)) { t = PonderSceneRegistry.loadSchematic(in); }
      t.placeInWorld(w, BlockPos.ZERO, BlockPos.ZERO, new StructurePlaceSettings(), w.random, 2); w.createBackup();
      PonderScene s = PonderSceneRegistry.compileScene(loc, e, w); String id = s.getId().getPath(); if (!done.add(id)) continue; if (a.length > 4 && !id.contains(a[4])) continue;
      particles = 0; int tick = 0; JsonArray frames = new JsonArray();
      try { s.begin(); int texts = 0; Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        while (!s.isFinished() && tick < 20000 || tick < s.getTotalTime() && tick < 20000) { s.tick(); tick++; ((net.minecraft.client.multiplayer.ClientLevel.ClientLevelData) base.getLevelData()).setGameTime(clock++); mesh = barrels(s, w); if (id.equals("launch_pad")) loaded |= w.getBlockEntity(new BlockPos(3, 2, 3)) instanceof ballistix.common.tile.silo.TileLauncherPlatformT1 t1 && t1.hasMissile() && t1.hasExplosive();
          for (Object el : (Collection<?>) get(s, "elements")) if (el instanceof TextWindowElement && seen.add(el)) { texts++; }
          boolean text = false; for (Object el : (Collection<?>) get(s, "elements")) if (el instanceof TextWindowElement x && x.isVisible()) text = true;
          int step = Integer.getInteger("every", 0); if (step > 0 ? tick % step == 0 : text && !lastText) wait = step > 0 ? 0 : 14; lastText = text;
          if (wait >= 0 && wait-- == 0) { AeDraw.add(s, w, mesh); frames.add(frame(s, w, tick)); } }
        for (int k = 0; k < 40; k++) s.tick();
        s.begin(); for (int k = 0; k < 60; k++) s.tick(); s.seekToTime(Math.max(1, s.getTotalTime() / 2));   // the rewind button
        if (id.equals("launch_pad") && !loaded) throw new IllegalStateException("the platform never held a missile");
        total += tick; System.out.printf("ok   %-20s %4.0f s  %2d texts  %2d stops  %5d particles  %3d frames%n", id, tick / 20.0, texts, s.getKeyframeCount(), particles, frames.size());
      } catch (Throwable x) { bad++; System.out.println("BAD  " + id + " at tick " + tick + ": " + x); x.printStackTrace(System.out); }
      JsonObject o = new JsonObject(); o.addProperty("id", id); o.addProperty("scale", (float) get(s, "scaleFactor")); o.addProperty("yoff", (float) get(s, "yOffset")); o.addProperty("size", s.getBasePlateSize()); o.addProperty("ox", s.getBasePlateOffsetX()); o.addProperty("oz", s.getBasePlateOffsetZ()); o.add("frames", frames);
      Files.writeString(dump.resolve(id + ".json"), new Gson().toJson(o));
    }
    System.out.printf("%d scenes, %d failed, %.0f minutes in all%n", done.size(), bad, total / 1200.0); System.exit(bad > 0 ? 1 : 0);
  }
  static long clock = 1000; static JsonArray mesh = new JsonArray(); static net.minecraft.client.renderer.blockentity.BlockEntityRenderer<works.halden.collider.DetectorBlockEntity> hall;
  /** Runs the collider's own renderer for every finished detector hall that can be seen, as Ponder would, and keeps what it draws. Anything it throws fails the scene */
  @SuppressWarnings("unchecked") static JsonArray barrels(PonderScene s, PonderLevel w) throws Exception {
    JsonArray out = new JsonArray();
    for (Object el : (Collection<?>) get(s, "elements")) if (el instanceof WorldSectionElementImpl x && x.isVisible() && get(x, "section") != null) { Vec3 off = x.getAnimatedOffset();
      if ((boolean) get(x, "redraw")) { Harness.set(x, "renderedBlockEntities", null); Harness.set(x, "tickableBlockEntities", null); var f = Harness.fld(x.getClass(), "redraw"); f.setAccessible(true); f.set(x, false); var load = WorldSectionElementImpl.class.getDeclaredMethod("loadBEsIfMissing", PonderLevel.class); load.setAccessible(true); load.invoke(x, w); }   // what drawing a frame does in the game: block entities hear about their new block state here
      for (BlockPos p : (Iterable<BlockPos>) get(x, "section")) if (w.getBlockEntity(p) instanceof works.halden.collider.DetectorBlockEntity d && d.isFormed()) {
        if (hall == null) { var g = (net.minecraft.client.renderer.GameRenderer) Harness.U.allocateInstance(net.minecraft.client.renderer.GameRenderer.class); Harness.set(g, "mainCamera", new net.minecraft.client.Camera()); Harness.set(net.minecraft.client.Minecraft.getInstance(), "gameRenderer", g);
          var k = Class.forName("works.halden.collider.client.HallRenderer").getDeclaredConstructors()[0]; k.setAccessible(true); hall = (net.minecraft.client.renderer.blockentity.BlockEntityRenderer<works.halden.collider.DetectorBlockEntity>) k.newInstance((Object) null); }
        var pose = new com.mojang.blaze3d.vertex.PoseStack(); pose.translate(p.getX() + off.x, p.getY() + off.y, p.getZ() + off.z); hall.render(d, 0, pose, type -> new Pen(type.toString(), out), 0xF000F0, 0); } }
    return out;
  }
  /** Writes quads down instead of drawing them */
  static final class Pen implements com.mojang.blaze3d.vertex.VertexConsumer {
    final String tex; final JsonArray out; JsonArray q; int n;
    Pen(String type, JsonArray o) { var m = java.util.regex.Pattern.compile("([a-z0-9_]+):textures/([a-z0-9_/]+)\\.png").matcher(type); tex = m.find() ? m.group(1) + ":" + m.group(2) : ""; out = o; }
    void add(double... v) { for (double d : v) q.add(Math.round(d * 1000) / 1000.0); }
    public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) { if (n++ % 4 == 0) { q = new JsonArray(); q.add(tex); out.add(q); } add(x, y, z); return this; }
    public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r, int g, int b, int a) { if (tex.isEmpty()) add(r / 255.0, g / 255.0, b / 255.0, a / 255.0); return this; }
    public com.mojang.blaze3d.vertex.VertexConsumer setUv(float u, float v) { add(u, v); return this; }
    public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int u, int v) { return this; } public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int u, int v) { return this; } public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float x, float y, float z) { return this; }
  }
  static boolean loaded; static boolean lastText; static int wait = -1;
  static JsonObject frame(PonderScene s, PonderLevel w, int tick) throws Exception {
    JsonObject o = new JsonObject(); o.addProperty("tick", tick); var tr = s.getTransform(); o.addProperty("yaw", tr.yRotation.getValue()); JsonArray bl = new JsonArray(), tx = new JsonArray(), it = new JsonArray(), mk = new JsonArray();
    for (Object el : (Collection<?>) get(s, "elements")) {
      if (el instanceof works.halden.ponder.ModSection x && x.isVisible()) MekLook.draw(x, w, bl, mk, tr.yRotation.getValue());
      if (el instanceof WorldSectionElementImpl x && x.isVisible()) { Object sel = get(x, "section"); if (sel == null) continue; Vec3 off = x.getAnimatedOffset();
        for (BlockPos p : (Iterable<BlockPos>) sel) { BlockState st = w.getBlockState(p); if (st.isAir()) continue; JsonArray q = new JsonArray(); q.add(p.getX() + off.x); q.add(p.getY() + off.y); q.add(p.getZ() + off.z); String nm = BlockStateParserText(st); if (nm.contains("em_railejector")) nm = "dysoncubeproject:em_railejector_controller[pitch=" + w.getBlockEntity(p).saveWithoutMetadata(w.registryAccess()).getFloat("currentPitch") + "]"; q.add(nm); bl.add(q); }
      }
      if (el instanceof TextWindowElement x && x.isVisible()) { JsonArray q = new JsonArray(); Object v = get(x, "vec"); Vec3 p = (Vec3) v; if (p != null) { q.add(p.x); q.add(p.y); q.add(p.z); } else { q.add(JsonNull.INSTANCE); q.add(0); q.add(0); }
        String said = String.valueOf(((java.util.function.Supplier<?>) get(x, "textGetter")).get()); if (said.contains(".ponder.") || said.startsWith("Format error") || said.contains("%")) throw new IllegalStateException("bad text: " + said); q.add(said); tx.add(q); }
    }
    for (Entity e : w.getEntityList()) { JsonArray q = new JsonArray(); q.add(e.getX()); q.add(e.getY()); q.add(e.getZ()); q.add(e instanceof net.minecraft.world.entity.item.ItemEntity i ? BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).toString() : e instanceof Display.ItemDisplay d ? String.valueOf(BuiltInRegistries.ITEM.getKey(d.getSlot(0).get().getItem())) : e instanceof Display.TextDisplay d ? "text:" + d.saveWithoutId(new net.minecraft.nbt.CompoundTag()).getString("text") : e.getType().toShortString()); q.add(e instanceof Display ? 1 : 0); it.add(q); }
    for (BlockPos p : w.getAllPositions()) if (w.getBlockEntity(p) instanceof com.simibubi.create.content.kinetics.belt.BeltBlockEntity b && b.isController() && b.getInventory() != null) for (var ts : b.getInventory().getTransportedItems()) { Vec3 v = com.simibubi.create.content.kinetics.belt.BeltHelper.getVectorForOffset(b, ts.beltPosition); JsonArray q = new JsonArray(); q.add(v.x); q.add(v.y + .35); q.add(v.z); q.add(BuiltInRegistries.ITEM.getKey(ts.stack.getItem()).toString()); q.add(0); it.add(q); }
    o.add("blocks", bl); o.add("text", tx); o.add("items", it); o.add("mesh", mesh); o.add("mek", mk); return o;
  }

  static String BlockStateParserText(BlockState s) { return net.minecraft.commands.arguments.blocks.BlockStateParser.serialize(s); }
}
