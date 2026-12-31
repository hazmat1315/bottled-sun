import java.util.*; import java.util.function.*;
import net.minecraft.core.*; import net.minecraft.core.registries.*; import net.minecraft.resources.*; import net.minecraft.server.packs.*; import net.minecraft.server.packs.repository.*; import net.minecraft.server.packs.resources.*; import net.minecraft.server.*; import net.minecraft.sounds.*; import net.minecraft.world.*; import net.minecraft.world.entity.*; import net.minecraft.world.entity.player.Player; import net.minecraft.world.flag.*; import net.minecraft.world.item.alchemy.*; import net.minecraft.world.item.crafting.*; import net.minecraft.world.level.*; import net.minecraft.world.level.block.state.*; import net.minecraft.world.level.chunk.*; import net.minecraft.world.level.dimension.*; import net.minecraft.world.level.entity.*; import net.minecraft.world.level.gameevent.*; import net.minecraft.world.level.material.*; import net.minecraft.world.level.saveddata.maps.*; import net.minecraft.world.level.storage.*; import net.minecraft.world.phys.*; import net.minecraft.world.scores.*; import net.minecraft.world.ticks.*;
/** An empty client-side world. Only there because every ponder scene is a copy of the world the player is in. */
public class FakeLevel extends Level {
  static RegistryAccess.Frozen REG;
  static FakeLevel make() throws Exception {
    LayeredRegistryAccess<RegistryLayer> l = RegistryLayer.createRegistryAccess();
    ResourceManager rm = new MultiPackResourceManager(PackType.SERVER_DATA, List.of(ServerPacksSource.createVanillaPackSource()));
    l = l.replaceFrom(RegistryLayer.WORLDGEN, RegistryDataLoader.load(rm, l.getAccessForLoading(RegistryLayer.WORLDGEN), RegistryDataLoader.WORLDGEN_REGISTRIES));
    REG = l.compositeAccess(); return new FakeLevel(REG);
  }
  final RecipeManager recipes; final Scoreboard board = new Scoreboard(); final TickRateManager rate = new TickRateManager(); final PotionBrewing brew = PotionBrewing.EMPTY;
  FakeLevel(RegistryAccess r) { super(new net.minecraft.client.multiplayer.ClientLevel.ClientLevelData(Difficulty.EASY, false, false), Level.OVERWORLD, r, r.registryOrThrow(Registries.DIMENSION_TYPE).getHolderOrThrow(BuiltinDimensionTypes.OVERWORLD), () -> net.minecraft.util.profiling.InactiveProfiler.INSTANCE, true, false, 0, 1000000); recipes = new RecipeManager(r); }
  public void sendBlockUpdated(BlockPos p, BlockState a, BlockState b, int f) { }
  public void playSeededSound(Player p, double x, double y, double z, Holder<SoundEvent> s, SoundSource c, float v, float q, long l) { }
  public void playSeededSound(Player p, Entity e, Holder<SoundEvent> s, SoundSource c, float v, float q, long l) { }
  public String gatherChunkSourceStats() { return ""; }
  public Entity getEntity(int i) { return null; }
  public TickRateManager tickRateManager() { return rate; }
  public MapItemSavedData getMapData(MapId i) { return null; }
  public void setMapData(MapId i, MapItemSavedData d) { }
  public MapId getFreeMapId() { return new MapId(0); }
  public void destroyBlockProgress(int i, BlockPos p, int k) { }
  public Scoreboard getScoreboard() { return board; }
  public RecipeManager getRecipeManager() { return recipes; }
  protected LevelEntityGetter<Entity> getEntities() { return new net.createmod.catnip.levelWrappers.DummyLevelEntityGetter<>(); }
  public PotionBrewing potionBrewing() { return brew; }
  public void setDayTimeFraction(float f) { } public float getDayTimeFraction() { return 0; } public float getDayTimePerTick() { return -1; } public void setDayTimePerTick(float f) { }
  public LevelTickAccess<net.minecraft.world.level.block.Block> getBlockTicks() { return BlackholeTickAccess.emptyLevelList(); }
  public LevelTickAccess<Fluid> getFluidTicks() { return BlackholeTickAccess.emptyLevelList(); }
  public ChunkSource getChunkSource() { return null; }
  public net.minecraft.world.level.lighting.LevelLightEngine getLightEngine() { if (light == null) { FakeLevel me = this; light = new net.minecraft.world.level.lighting.LevelLightEngine(new LightChunkGetter() { public LightChunk getChunkForLighting(int x, int z) { return null; } public BlockGetter getLevel() { return me; } }, false, false); } return light; } private net.minecraft.world.level.lighting.LevelLightEngine light;
  public void levelEvent(Player p, int t, BlockPos q, int d) { }
  public void gameEvent(Holder<GameEvent> e, Vec3 p, GameEvent.Context c) { }
  public List<? extends Player> players() { return List.of(); }
  public Holder<net.minecraft.world.level.biome.Biome> getUncachedNoiseBiome(int x, int y, int z) { return registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(net.minecraft.world.level.biome.Biomes.PLAINS); }
  public FeatureFlagSet enabledFeatures() { return FeatureFlags.DEFAULT_FLAGS; }
  public float getShade(Direction d, boolean b) { return 1; }
}
