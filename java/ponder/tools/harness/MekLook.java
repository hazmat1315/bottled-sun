import com.google.gson.*; import java.util.*; import java.util.function.*;
import com.mojang.blaze3d.vertex.*;
import net.createmod.ponder.api.level.PonderLevel; import net.minecraft.client.*; import net.minecraft.client.model.geom.*; import net.minecraft.client.renderer.blockentity.*; import net.minecraft.client.renderer.texture.*; import net.minecraft.client.resources.model.*;
import net.minecraft.core.*; import net.minecraft.core.registries.*; import net.minecraft.resources.*; import net.minecraft.world.level.block.state.*; import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.*;
import works.halden.ponder.ModSection;
/** Test only. Draws a ModSection the way the game would: Mekanism's own renderers run for real and what they draw is written down. Pipes are written down with what they are joined to, and preview_mek.py makes the shapes. */
public class MekLook {
  static BlockEntityRenderDispatcher all; static final List<String> SPRITES = new ArrayList<>(); static final Map<String, TextureAtlasSprite> MADE = new HashMap<>();
  static class Models extends ModelManager { Models() { super(null, null, 0); } @Override public TextureAtlas getAtlas(ResourceLocation r) { return ATLAS; } }
  static class Atlas extends TextureAtlas { Atlas() { super(null); } @Override public TextureAtlasSprite getSprite(ResourceLocation r) { return sprite(r.toString()); } }
  static TextureAtlas ATLAS;
  static TextureAtlasSprite sprite(String n) { return MADE.computeIfAbsent(n, k -> { try { TextureAtlasSprite s = (TextureAtlasSprite) Harness.U.allocateInstance(TextureAtlasSprite.class); int i = SPRITES.size(); SPRITES.add(k); put(s, "u0", 2 * i); put(s, "u1", 2 * i + 1); put(s, "v0", 0); put(s, "v1", 1); return s; } catch (Exception e) { throw new RuntimeException(e); } }); }
  static void put(Object o, String f, float v) { Harness.U.putFloat(o, Harness.U.objectFieldOffset(Harness.fld(o.getClass(), f)), v); }
  static class Shapes extends EntityModelSet { @Override public ModelPart bakeLayer(ModelLayerLocation l) { return LAYERS.get(l).get().bakeRoot(); } }
  static Map<ModelLayerLocation, Supplier<net.minecraft.client.model.geom.builders.LayerDefinition>> LAYERS;
  @SuppressWarnings("unchecked") static void boot() throws Exception {
    Minecraft mc = Minecraft.getInstance(); ATLAS = (TextureAtlas) Harness.U.allocateInstance(Atlas.class); Harness.set(mc, "modelManager", Harness.U.allocateInstance(Models.class)); if (mc.gameRenderer == null) Harness.set(mc, "gameRenderer", Harness.U.allocateInstance(net.minecraft.client.renderer.GameRenderer.class)); Harness.set(mc, "levelRenderer", Harness.U.allocateInstance(net.minecraft.client.renderer.LevelRenderer.class));
    for (var t : new Object[][]{{net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE.value(), "minecraft:block/water_still", 0xFF3F76E4}, {net.neoforged.neoforge.common.NeoForgeMod.LAVA_TYPE.value(), "minecraft:block/lava_still", -1}}) { var f = Harness.fld(Class.forName("net.neoforged.neoforge.client.extensions.common.ClientExtensionsManager"), "FLUID_TYPE_EXTENSIONS"); f.setAccessible(true); ((Map<Object, Object>) f.get(null)).put(t[0], new IClientFluidTypeExtensions() { public ResourceLocation getStillTexture() { return ResourceLocation.parse((String) t[1]); } public ResourceLocation getFlowingTexture() { return getStillTexture(); } public int getTintColor() { return (int) t[2]; } }); }
    var ev = Harness.U.allocateInstance(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions.class); var rv = Harness.U.allocateInstance(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers.class);
    for (String c : new String[]{"mekanism.client.ClientRegistration", "mekanism.generators.client.GeneratorsClientRegistration"}) for (Object e : new Object[]{ev, rv}) for (var m : Class.forName(c).getDeclaredMethods()) if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == e.getClass()) { m.setAccessible(true); m.invoke(null, e); }
    var lf = Harness.fld(net.neoforged.neoforge.client.ClientHooks.class, "layerDefinitions"); lf.setAccessible(true); LAYERS = (Map<ModelLayerLocation, Supplier<net.minecraft.client.model.geom.builders.LayerDefinition>>) lf.get(null);
    all = (BlockEntityRenderDispatcher) Harness.U.allocateInstance(BlockEntityRenderDispatcher.class); all.camera = new Camera(); var ctx = new BlockEntityRendererProvider.Context(all, null, null, null, new Shapes(), null);
    var pf = Harness.fld(BlockEntityRenderers.class, "PROVIDERS"); pf.setAccessible(true); Map<Object, Object> made = new HashMap<>();
    ((Map<net.minecraft.world.level.block.entity.BlockEntityType<?>, BlockEntityRendererProvider<?>>) pf.get(null)).forEach((k, v) -> { if (BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(k).getNamespace().startsWith("mekanism")) try { made.put(k, v.create(ctx)); } catch (Throwable x) { System.err.println("no renderer for " + BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(k) + ": " + x); } });
    for (String[] q : new String[][]{{"whiteIcon", "block/overlay/overlay_white"}, {"energyIcon", "liquid/energy"}, {"heatIcon", "liquid/heat"}, {"teleporterPortal", "block/teleporter_portal"}}) Harness.setS(mekanism.client.render.MekanismRenderer.class, q[0], sprite("mekanism:" + q[1]));   // the game fills these in when it has loaded its textures
    Harness.set(all, "renderers", made); System.out.println("mekanism renderers: " + made.size());
  }
  /** Three things that a world has and this one lacks: Mekanism's tanks only take water that is tagged as water, its tower only takes what has a recipe, and its reactor asks how good the graphics are. */
  static void world() throws Exception {
    for (var f : new net.minecraft.world.level.material.Fluid[]{net.minecraft.world.level.material.Fluids.WATER, net.minecraft.world.level.material.Fluids.FLOWING_WATER}) Harness.set(f.builtInRegistryHolder(), "tags", Set.of(net.minecraft.tags.FluidTags.WATER));
    var brine = BuiltInRegistries.FLUID.get(net.minecraft.resources.ResourceLocation.parse("mekanism:brine"));
    var boil = new mekanism.api.recipes.basic.BasicFluidToFluidRecipe(mekanism.common.recipe.ingredients.creator.FluidStackIngredientCreator.INSTANCE.from(net.minecraft.world.level.material.Fluids.WATER, 10), new net.neoforged.neoforge.fluids.FluidStack(brine, 1));
    Harness.set(mekanism.common.recipe.MekanismRecipeType.EVAPORATING.get(), "cachedRecipes", List.of(new net.minecraft.world.item.crafting.RecipeHolder<>(net.minecraft.resources.ResourceLocation.parse("mekanism:evaporating/brine"), boil)));
    Minecraft mc = Minecraft.getInstance(); if (mc.options == null) { var o = Harness.U.allocateInstance(net.minecraft.client.Options.class); var g = Harness.U.allocateInstance(net.minecraft.client.OptionInstance.class); Harness.set(g, "value", net.minecraft.client.GraphicsStatus.FANCY); Harness.set(o, "graphicsMode", g); Harness.set(mc, "options", o); }
  }
  /** adds the section's blocks to bl and whatever its renderers draw to out */
  static void draw(ModSection x, PonderLevel w, JsonArray bl, JsonArray out, float yaw) throws Exception {
    if (all == null) boot(); Vec3 off = x.getAnimatedOffset();
    for (BlockPos p : x.blocks()) { BlockState st = w.getBlockState(p); if (st.isAir()) continue; String nm = net.minecraft.commands.arguments.blocks.BlockStateParser.serialize(st);
      var pipe = ModSection.data(w, p).get(mekanism.common.tile.transmitter.TileEntityTransmitter.TRANSMITTER_PROPERTY);
      if (pipe != null) { StringBuilder s = new StringBuilder("mekpipe:" + BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath() + "["); for (Direction d : Direction.values()) s.append(d.getName()).append('=').append(pipe.getConnectionType(d).name()).append(','); s.append("c=").append(inside(w.getBlockEntity(p))).append(']'); nm = s.toString(); }
      JsonArray q = new JsonArray(); q.add(p.getX() + off.x); q.add(p.getY() + off.y); q.add(p.getZ() + off.z); q.add(nm); bl.add(q); }
    // the same turn as Ponder's camera, so that fluids show the sides that can be seen
    PoseStack pose = new PoseStack(); pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-35)); pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw)); pose.scale(1, -1, 1); var back = new org.joml.Matrix4f(pose.last().pose()).invert();
    if (System.getProperty("mekdebug") != null) for (BlockPos p : x.blocks()) { var e = w.getBlockEntity(p); var r = e == null ? null : all.getRenderer(e); if (r != null) System.out.println("DBG " + e.getClass().getSimpleName() + " " + r.shouldRender(e, Vec3.atCenterOf(p)) + " " + e.saveWithoutMetadata(w.registryAccess()).toString().length()); }
    x.parts(all, w, type -> new Pen(type.toString(), out, back), pose, 1, 0);
  }
  static String inside(Object t) { try {
      if (t instanceof mekanism.common.tile.transmitter.TileEntityPressurizedTube p && p.getTransmitter().hasTransmitterNetwork() && p.getTransmitter().getTransmitterNetwork().currentScale > 0) return String.format("%06x", p.getTransmitter().getTransmitterNetwork().lastChemical.value().getTint() & 0xFFFFFF);
      if (t instanceof mekanism.common.tile.transmitter.TileEntityMechanicalPipe p && p.getTransmitter().hasTransmitterNetwork() && p.getTransmitter().getTransmitterNetwork().currentScale > 0) return "3f76e4";
      if (t instanceof mekanism.common.tile.transmitter.TileEntityUniversalCable p && p.getTransmitter().hasTransmitterNetwork() && p.getTransmitter().getTransmitterNetwork().currentScale > 0) return "3cfe9a"; } catch (Throwable x) { x.printStackTrace(); } return "none"; }
  /** One entry per four corners: texture, then x y z u v r g b a for each */
  static final class Pen implements VertexConsumer {
    final String tex; final JsonArray out; final org.joml.Matrix4f back; JsonArray q; int n; float r = 1, g = 1, b = 1, a = 1; float[] at;
    Pen(String type, JsonArray o, org.joml.Matrix4f m) { var f = java.util.regex.Pattern.compile("([a-z0-9_]+):(?:textures/)?([a-z0-9_/]+)\\.png").matcher(type); tex = f.find() ? f.group(1) + ":" + f.group(2) : ""; out = o; back = m; }
    public VertexConsumer addVertex(float x, float y, float z) { var v = back.transformPosition(new org.joml.Vector3f(x, y, z)); if (n++ % 4 == 0) { q = new JsonArray(); q.add(tex); } at = new float[]{v.x, v.y, v.z, 0, 0}; return this; }
    public VertexConsumer setColor(int r, int g, int b, int a) { this.r = r / 255f; this.g = g / 255f; this.b = b / 255f; this.a = a / 255f; return this; }
    public VertexConsumer setUv(float u, float v) { if (tex.contains("atlas")) { int i = (int) Math.floor(u / 2 + 1e-4); at[3] = u - 2 * i; at[4] = v; if (n % 4 == 1) q.set(0, new JsonPrimitive(i >= 0 && i < SPRITES.size() ? SPRITES.get(i) : "missing")); } else { at[3] = u; at[4] = v; }
      for (float f : at) q.add(Math.round(f * 1000) / 1000.0); q.add(r); q.add(g); q.add(b); q.add(a); if (n % 4 == 0) out.add(q); return this; }
    public VertexConsumer setUv1(int u, int v) { return this; } public VertexConsumer setUv2(int u, int v) { return this; } public VertexConsumer setNormal(float x, float y, float z) { return this; }
  }
}
