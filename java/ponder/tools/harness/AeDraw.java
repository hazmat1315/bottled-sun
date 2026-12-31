import java.io.*; import java.util.*; import java.util.function.Function;
import com.google.gson.*;
import net.createmod.ponder.api.level.PonderLevel; import net.createmod.ponder.foundation.PonderScene; import net.createmod.ponder.foundation.element.WorldSectionElementImpl;
import net.minecraft.client.renderer.block.model.*; import net.minecraft.client.renderer.texture.*; import net.minecraft.client.resources.model.*; import net.minecraft.core.*; import net.minecraft.core.registries.*; import net.minecraft.resources.ResourceLocation; import net.minecraft.util.RandomSource; import net.minecraft.world.level.block.state.*; import net.minecraft.world.phys.Vec3;
/** Test only. Bakes AE2's own run-time models (cables and buses, drives, crafting blocks, quantum rings, glass) and writes down what they draw for the blocks of a scene. Anything they throw fails the scene */
final class AeDraw implements ModelBaker {
  static final Map<String, String> BUILT_IN = Map.of("cable_bus", "block/cable_bus", "drive", "block/drive", "quartz_glass", "block/quartz_glass", "quantum_ring", "block/qnb/qnb_formed", "quantum_link", "block/qnb/qnb_formed", "crafting_unit", "block/crafting/unit_formed", "crafting_accelerator", "block/crafting/accelerator_formed", "crafting_monitor", "block/crafting/monitor_formed", "1k_crafting_storage", "block/crafting/1k_storage_formed", "4k_crafting_storage", "block/crafting/4k_storage_formed");
  static final AeDraw ME = new AeDraw(); final Map<ResourceLocation, UnbakedModel> models = new HashMap<>(); final Map<ResourceLocation, TextureAtlasSprite> sprites = new HashMap<>(); final Map<String, BakedModel> baked = new HashMap<>();
  static String ns(String s) { return s; }
  static InputStream res(String p) { return AeDraw.class.getClassLoader().getResourceAsStream(p); }
  public UnbakedModel getModel(ResourceLocation r) {
    UnbakedModel b = appeng.hooks.BuiltInModelHooks.getBuiltInModel(r); if (b != null) return b;
    if (models.containsKey(r)) return models.get(r);
    BlockModel m; if (r.getPath().equals("builtin/generated")) m = ModelBakery.GENERATION_MARKER; else if (r.getPath().startsWith("builtin/")) m = ModelBakery.BLOCK_ENTITY_MARKER;
    else try (InputStream in = res("assets/" + r.getNamespace() + "/models/" + r.getPath() + ".json")) { if (in == null) { System.out.println("no model " + r); m = BlockModel.fromString("{\"elements\":[]}"); } else m = BlockModel.fromStream(new InputStreamReader(in)); } catch (IOException e) { throw new UncheckedIOException(e); }
    m.name = r.toString(); models.put(r, m); m.resolveParents(this::getModel); return m;
  }
  TextureAtlasSprite sprite(Material m) { return sprites.computeIfAbsent(m.texture(), t -> { try {
    var c = (SpriteContents) Harness.U.allocateInstance(SpriteContents.class); Harness.set(c, "name", t); int w = 16; Harness.U.putInt(c, Harness.U.objectFieldOffset(Harness.fld(SpriteContents.class, "width")), w); Harness.U.putInt(c, Harness.U.objectFieldOffset(Harness.fld(SpriteContents.class, "height")), w);
    var s = (TextureAtlasSprite) Harness.U.allocateInstance(TextureAtlasSprite.class); Harness.set(s, "contents", c); Harness.set(s, "atlasLocation", m.atlasLocation()); int i = count++; put(s, "u0", i % 64 / 64f); put(s, "u1", (i % 64 + 1) / 64f); put(s, "v0", i / 64 / 64f); put(s, "v1", (i / 64 + 1) / 64f); return s; } catch (Exception e) { throw new RuntimeException(e); } }); }
  public BakedModel bake(ResourceLocation r, ModelState st) { return bake(r, st, this::sprite); }
  public BakedModel bake(ResourceLocation r, ModelState st, Function<Material, TextureAtlasSprite> f) { return getModel(r).bake(this, f, st); }
  public Function<Material, TextureAtlasSprite> getModelTextureGetter() { return this::sprite; }
  public UnbakedModel getTopLevelModel(ModelResourceLocation r) { return null; }
  public BakedModel bakeUncached(UnbakedModel m, ModelState st, Function<Material, TextureAtlasSprite> f) { return m.bake(this, f, st); }
  /** the rotation AE2's own blockstate files ask for: x, y, and z which only AE2 has */
  static ModelState turn(BlockState st, String block) throws IOException {
    int x = 0, y = 0, z = 0; try (InputStream in = res("assets/ae2/blockstates/" + block + ".json")) { JsonObject v = JsonParser.parseReader(new InputStreamReader(in)).getAsJsonObject().getAsJsonObject("variants");
      if (v != null) for (var e : v.entrySet()) { boolean ok = true; for (String kv : e.getKey().split(",")) if (kv.contains("=")) { String[] w = kv.split("="); var p = st.getBlock().getStateDefinition().getProperty(w[0]); if (p == null || !name(st, p).equals(w[1])) ok = false; }
        if (ok) { JsonObject o = e.getValue().isJsonArray() ? e.getValue().getAsJsonArray().get(0).getAsJsonObject() : e.getValue().getAsJsonObject(); if (o.has("x")) x = o.get("x").getAsInt(); if (o.has("y")) y = o.get("y").getAsInt(); if (o.has("ae2:z")) z = o.get("ae2:z").getAsInt(); break; } } }
    if (z == 0) return BlockModelRotation.by(x, y); var q = appeng.api.orientation.BlockOrientation.get(st).getQuaternion(); var t = new com.mojang.math.Transformation(null, q, null, null); return new ModelState() { public com.mojang.math.Transformation getRotation() { return t; } };
  }
  static <T extends Comparable<T>> String name(BlockState s, net.minecraft.world.level.block.state.properties.Property<T> p) { return p.getName(s.getValue(p)); }
  static int seen, count; static void put(Object o, String n, float f) { Harness.U.putFloat(o, Harness.U.objectFieldOffset(Harness.fld(o.getClass(), n)), f); }
  /** AE2 looks its pictures up again by where they are on the big texture, so there has to be one: 64 by 64 pictures, no pixels */
  static class Atlas extends TextureAtlas implements appeng.thirdparty.fabric.SpriteFinderImpl.SpriteFinderAccess { appeng.thirdparty.fabric.SpriteFinderImpl f; Atlas() { super(TextureAtlas.LOCATION_BLOCKS); }
    public appeng.thirdparty.fabric.SpriteFinderImpl fabric_spriteFinder() { return f != null ? f : (f = new appeng.thirdparty.fabric.SpriteFinderImpl(ME.sprites.entrySet().stream().collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)), this)); } }
  static class Models extends ModelManager { Atlas a; Models() { super(null, null, 0); } @Override public TextureAtlas getAtlas(ResourceLocation r) { return a; } }
  static void start() throws Exception { if (ready) return; ready = true; colours = new net.minecraft.client.color.block.BlockColors(); appeng.init.client.InitBlockColors.init(colours); Harness.setS(net.neoforged.neoforge.client.NamedRenderTypeManager.class, "RENDER_TYPES", com.google.common.collect.ImmutableMap.of()); for (String b : new TreeSet<>(BUILT_IN.values())) ME.bake(ResourceLocation.fromNamespaceAndPath("ae2", b), BlockModelRotation.X0_Y0); var m = (Models) Harness.U.allocateInstance(Models.class); m.a = (Atlas) Harness.U.allocateInstance(Atlas.class); Harness.set(net.minecraft.client.Minecraft.getInstance(), "modelManager", m); }
  static boolean ready; static net.minecraft.client.color.block.BlockColors colours;
  static void add(PonderScene s, PonderLevel w, JsonArray out) throws Exception {
    for (Object el : (Collection<?>) SceneTest.get(s, "elements")) if (el instanceof WorldSectionElementImpl x && x.isVisible() && SceneTest.get(x, "section") != null) { Vec3 off = x.getAnimatedOffset();
      for (BlockPos p : (Iterable<BlockPos>) SceneTest.get(x, "section")) { BlockState st = w.getBlockState(p); var id = BuiltInRegistries.BLOCK.getKey(st.getBlock()); String b = BUILT_IN.get(id.getPath()); if (!id.getNamespace().equals("ae2") || b == null) continue;
        var formed = st.getBlock().getStateDefinition().getProperty("formed"); if (formed != null && name(st, formed).equals("false")) continue; start();
        ModelState turn = turn(st, id.getPath()); BakedModel m = ME.baked.get(b + name(st)); if (m == null) ME.baked.put(b + name(st), m = ME.bake(ResourceLocation.fromNamespaceAndPath("ae2", b), turn));
        var data = m.getModelData(w, p, st, w.getModelData(p)); var rnd = RandomSource.create(42);
        for (var type : m.getRenderTypes(st, rnd, data)) for (int d = -1; d < 6; d++) for (BakedQuad q : m.getQuads(st, d < 0 ? null : Direction.values()[d], rnd, data, type)) {
          if (d >= 0 && w.getBlockState(p.relative(Direction.values()[d])).isSolidRender(w, p.relative(Direction.values()[d]))) continue;
          JsonArray j = new JsonArray(); j.add(q.getSprite().contents().name().toString()); int[] v = q.getVertices(); int n = v.length / 4; seen++;
          for (int i = 0; i < 4; i++) { float[] f = {Float.intBitsToFloat(v[i * n]) + p.getX() + (float) off.x, Float.intBitsToFloat(v[i * n + 1]) + p.getY() + (float) off.y, Float.intBitsToFloat(v[i * n + 2]) + p.getZ() + (float) off.z, (Float.intBitsToFloat(v[i * n + 4]) - q.getSprite().getU0()) * 64, (Float.intBitsToFloat(v[i * n + 5]) - q.getSprite().getV0()) * 64}; for (float g : f) j.add(Math.round(g * 1000) / 1000.0); }
          int c = q.isTinted() ? colours.getColor(st, w, p, q.getTintIndex()) : -1; for (int k = 16; k >= 0; k -= 8) j.add((c >> k & 255) / 255.0);
          out.add(j); } } }
  }
  static String name(BlockState st) { return st.toString(); }
}
