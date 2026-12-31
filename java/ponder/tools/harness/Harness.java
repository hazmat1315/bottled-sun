import java.lang.reflect.*; import java.nio.file.*; import java.util.*; import java.util.function.*;
import net.minecraft.*; import net.minecraft.core.registries.*; import net.minecraft.resources.*; import net.minecraft.server.Bootstrap; import net.minecraft.world.item.*; import net.minecraft.world.level.block.*; import net.minecraft.world.level.block.state.*; import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist; import net.neoforged.bus.api.*; import net.neoforged.fml.*; import net.neoforged.fml.config.*; import net.neoforged.fml.event.IModBusEvent; import net.neoforged.fml.loading.*; import net.neoforged.neoforge.registries.*; import net.neoforged.neoforgespi.language.*;
import com.electronwill.nightconfig.core.CommentedConfig;
/** Test only. Boots Minecraft's registries with Create, Ponder, Ballistix, Dyson and Halden Collider in a plain JVM: no game, no window, no server. */
public class Harness {
  static sun.misc.Unsafe U; static { try { Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); f.setAccessible(true); U = (sun.misc.Unsafe) f.get(null); } catch (Exception e) { throw new Error(e); } }
  static Field fld(Class<?> c, String n) { for (Class<?> k = c; k != null; k = k.getSuperclass()) try { return k.getDeclaredField(n); } catch (NoSuchFieldException e) { } throw new Error(c + "." + n); }
  static void setS(Class<?> c, String n, Object v) { Field f = fld(c, n); U.putObjectVolatile(U.staticFieldBase(f), U.staticFieldOffset(f), v); }
  static void set(Object o, String n, Object v) { Field f = fld(o.getClass(), n); U.putObjectVolatile(o, U.objectFieldOffset(f), v); }
  static Object call(Class<?> c, String n) throws Exception { Method m = c.getDeclaredMethod(n); m.setAccessible(true); return m.invoke(null); }
  static class Box extends ModContainer {
    final IEventBus bus = BusBuilder.builder().setExceptionHandler((b, e, l, i, t) -> { System.err.println("bus error in " + e.getClass().getSimpleName()); t.printStackTrace(); }).markerType(IModBusEvent.class).allowPerPhasePost().build();
    Box(IModInfo i) { super(i); }
    public IEventBus getEventBus() { return bus; }
    public void registerConfig(ModConfig.Type t, IConfigSpec s) { registerConfig(t, s, ""); }
    public void registerConfig(ModConfig.Type t, IConfigSpec s, String n) { CommentedConfig c = CommentedConfig.inMemory(); s.correct(c); try { Constructor<?> k = Class.forName("net.neoforged.fml.config.LoadedConfig").getDeclaredConstructors()[0]; k.setAccessible(true); ModConfig mc = (ModConfig) U.allocateInstance(ModConfig.class); set(mc, "lock", new java.util.concurrent.locks.ReentrantLock()); set(mc, "container", this); s.acceptConfig((IConfigSpec.ILoadedConfig) k.newInstance(c, Files.createTempFile("cfg", ".toml"), mc)); } catch (Exception e) { throw new RuntimeException(e); } }
  }
  static IModInfo info(String id) {
    return (IModInfo) Proxy.newProxyInstance(Harness.class.getClassLoader(), new Class<?>[]{IModInfo.class}, (p, m, a) -> switch (m.getName()) {
      case "getModId", "getNamespace", "getDisplayName", "getDescription", "toString" -> id;
      case "getVersion" -> new org.apache.maven.artifact.versioning.DefaultArtifactVersion("1.0.0");
      case "getDependencies", "getForgeFeatures" -> List.of(); case "getModProperties" -> Map.of();
      case "hashCode" -> id.hashCode(); case "equals" -> p == a[0]; case "getLogoBlur" -> false;
      default -> m.getReturnType() == Optional.class ? Optional.empty() : null; });
  }
  static final Map<String, Box> MODS = new LinkedHashMap<>();
  static void mod(String id, String cls) throws Exception {
    Box b = MODS.get(id); ModLoadingContext.get().setActiveContainer(b); if (cls == null) return;
    Constructor<?> k = Class.forName(cls).getConstructors()[0]; Object[] a = new Object[k.getParameterCount()];
    for (int i = 0; i < a.length; i++) { Class<?> t = k.getParameterTypes()[i]; a[i] = t == IEventBus.class ? b.bus : t == ModContainer.class ? b : t == Dist.class ? Dist.CLIENT : null; }
    k.newInstance(a);
  }
  /** ids: lines "block ns:id" or "item ns:id", for everything that belongs to mods not loaded here */
  static void boot(Path ids, Set<String> missing) throws Exception {
    Path tmp = Files.createTempDirectory("ponderh"); setS(FMLLoader.class, "dist", Dist.CLIENT); setS(FMLLoader.class, "gamePath", tmp); setS(FMLLoader.class, "versionInfo", new VersionInfo("21.1.269", "4.0.46", "1.21.1", "20240808.144430"));
    FMLPaths.loadAbsolutePaths(tmp);
    LoadingModList lml = LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of()); setS(FMLLoader.class, "loadingModList", lml);
    ModList ml = ModList.of(List.of(), List.of());
    for (String s : new String[]{"minecraft", "neoforge", "ponder", "flywheel", "create", "voltaic", "ballistix", "titanium", "dysoncubeproject", "haldencollider", "mekanism", "mekanismgenerators", "mekanismadditions", "guideme", "ae2", "computercraft", "sophisticatedcore", "sophisticatedstorage", "createaddition", "bottledsun"}) MODS.put(s, new Box(info(s)));
    set(ml, "mods", new ArrayList<ModContainer>(MODS.values())); set(ml, "sortedContainers", new ArrayList<ModContainer>(MODS.values())); Map<String, ModContainer> ix = new HashMap<>(MODS); set(ml, "indexedMods", ix); set(ml, "sortedList", MODS.values().stream().map(ModContainer::getModInfo).toList()); set(ml, "modFileScanData", new ArrayList<>());
    Map<String, Object> files = new HashMap<>(); for (String q : MODS.keySet()) { Object mf = U.allocateInstance(net.neoforged.fml.loading.moddiscovery.ModFile.class), fi = U.allocateInstance(net.neoforged.fml.loading.moddiscovery.ModFileInfo.class); set(mf, "fileModFileScanData", new ModFileScanData()); set(fi, "modFile", mf); files.put(q, fi); } set(ml, "fileById", files);
    SharedConstants.tryDetectVersion(); Bootstrap.bootStrap(); GameData.unfreezeData(); ((net.minecraft.core.MappedRegistry<?>) (Object) BuiltInRegistries.REGISTRY).unfreeze();
    mod("neoforge", "net.neoforged.neoforge.common.NeoForgeMod");
    mod("ponder", "net.createmod.ponder.NeoForgePonder");
    mod("create", "com.simibubi.create.Create");
    for (String[] m : new String[][]{{"voltaic", "voltaic.Voltaic"}, {"ballistix", "ballistix.Ballistix"}, {"dysoncubeproject", "com.buuz135.dysoncubeproject.DysonCubeProject"}, {"haldencollider", "works.halden.collider.HaldenCollider"}, {"haldencollider", "works.halden.collider.client.ColliderClient"}, {"mekanism", "mekanism.common.Mekanism"}, {"mekanismgenerators", "mekanism.generators.common.MekanismGenerators"}, {"mekanismadditions", "mekanism.additions.common.MekanismAdditions"}, {"guideme", "guideme.internal.GuideME"}, {"ae2", "appeng.core.AppEngClient"}, {"computercraft", "dan200.computercraft.ComputerCraft"}, {"sophisticatedcore", "net.p3pp3rf1y.sophisticatedcore.SophisticatedCore"}, {"sophisticatedstorage", "net.p3pp3rf1y.sophisticatedstorage.SophisticatedStorage"}, {"createaddition", "com.mrh0.createaddition.CreateAddition"}}) if (!missing.contains(m[0])) try { mod(m[0], m[1]); } catch (Throwable t) { System.err.println("!! " + m[0] + " did not load"); t.printStackTrace(); }
    MODS.get("bottledsun").bus.addListener((RegisterEvent e) -> { try { for (String l : Files.readAllLines(ids)) { String[] w = l.split(" "); ResourceLocation r = ResourceLocation.parse(w[1]); if (missing.contains(w[1])) continue;
      if (w[0].equals("block")) e.register(Registries.BLOCK, r, () -> stub(r)); else e.register(Registries.ITEM, r, () -> BuiltInRegistries.BLOCK.containsKey(r) ? new BlockItem(BuiltInRegistries.BLOCK.get(r), new Item.Properties()) : new Item(new Item.Properties())); } } catch (java.io.IOException x) { throw new RuntimeException(x); } });
    setS(net.minecraft.client.Minecraft.class, "instance", U.allocateInstance(net.minecraft.client.Minecraft.class));
    Object sm = U.allocateInstance(net.minecraft.client.sounds.SoundManager.class); set(sm, "soundEngine", U.allocateInstance(net.minecraft.client.sounds.SoundEngine.class)); set(net.minecraft.client.Minecraft.getInstance(), "soundManager", sm);
    set(net.minecraft.client.Minecraft.getInstance(), "mouseHandler", U.allocateInstance(net.minecraft.client.MouseHandler.class)); set(net.minecraft.client.Minecraft.getInstance(), "timer", new net.minecraft.client.DeltaTracker.Timer(20f, 0, f -> f)); set(net.minecraft.client.Minecraft.getInstance(), "window", U.allocateInstance(com.mojang.blaze3d.platform.Window.class));
    call(Class.forName("net.neoforged.neoforge.registries.RegistryManager"), "postNewRegistryEvent"); GameData.postRegisterEvents(); GameData.freezeData(); call(net.neoforged.neoforge.fluids.CauldronFluidContent.class, "init"); net.neoforged.neoforge.capabilities.CapabilityHooks.init();
    System.out.println("booted: " + BuiltInRegistries.BLOCK.size() + " blocks, " + BuiltInRegistries.ITEM.size() + " items");
  }
  static Block stub(ResourceLocation r) {
    BlockBehaviour.Properties p = BlockBehaviour.Properties.of();
    if (r.getPath().equals("smoker_vent")) return new Block(p) { protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HEAT_LEVEL); } };
    if (r.getPath().equals("spore_lamp")) return new Block(p) { protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED); } };
    if (r.getNamespace().equals("bottledsun")) { var own = props(r.getPath()); if (!own.isEmpty()) return new Block(p) { protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { props(r.getPath()).forEach(b::add); } }; }
    return new Block(p);
  }
  /** the same block states as in items6.js and items7.js, so that a wrong value shows up here */
  static List<net.minecraft.world.level.block.state.properties.Property<?>> props(String id) {
    if (id.equals("culture_tank")) return List.of(TANK); if (id.equals("culture_nursery")) return List.of(NURSERY);
    if (id.equals("sm_trace")) return List.of(BlockStateProperties.NORTH, BlockStateProperties.EAST, BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.AGE_5);
    if (id.equals("sm_via")) return List.of(BlockStateProperties.HORIZONTAL_FACING, BlockStateProperties.AGE_5);
    return id.startsWith("sm_gate_") || id.startsWith("sm_pad_") ? List.of(BlockStateProperties.LIT) : List.of();
  }
  static final net.minecraft.world.level.block.state.properties.IntegerProperty TANK = net.minecraft.world.level.block.state.properties.IntegerProperty.create("look", 0, 18), NURSERY = net.minecraft.world.level.block.state.properties.IntegerProperty.create("look", 0, 10);
  public static void main(String[] a) throws Exception { boot(Path.of(a[0]), Set.of()); System.out.println(BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:belt"))); System.exit(0); }
}
