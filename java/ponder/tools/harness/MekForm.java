import java.io.*; import java.nio.file.*; import java.util.*;
import it.unimi.dsi.fastutil.longs.*; import mekanism.common.lib.multiblock.*;
import net.createmod.ponder.api.level.PonderLevel; import net.createmod.ponder.foundation.registration.PonderSceneRegistry;
import net.minecraft.core.*; import net.minecraft.world.level.*; import net.minecraft.world.level.block.entity.*; import net.minecraft.world.level.block.state.*; import net.minecraft.world.level.chunk.*; import net.minecraft.world.level.chunk.status.*; import net.minecraft.world.level.levelgen.structure.templatesystem.*; import net.minecraft.world.level.material.*;
/** Test only. MekForm ids.txt ponder-folder name...: puts each schematic down and asks Mekanism whether the structure in it would form, and if not, why.  tools/mekcheck.sh form */
public class MekForm {
  public static class Bit extends LevelChunk { PonderLevel w; Bit() { super(null, null); } @Override public BlockState getBlockState(BlockPos p) { return w.getBlockState(p); } @Override public BlockEntity getBlockEntity(BlockPos p) { return w.getBlockEntity(p); } @Override public BlockEntity getBlockEntity(BlockPos p, EntityCreationType t) { return w.getBlockEntity(p); } @Override public FluidState getFluidState(BlockPos p) { return w.getFluidState(p); } }
  /** the first half of FormationProtocol.doUpdate: the half that looks and does not touch */
  static String ask(IMultiblock<?> m) throws Exception { var pr = m.createFormationProtocol(); IStructureValidator<?> v = m.getManager().createValidator(); var init = IStructureValidator.class.getMethod("init", Level.class, MultiblockManager.class, Structure.class); init.invoke(v, m.getLevel(), m.getManager(), m.getStructure());
    if (!v.precheck()) return "does not form: the outside is the wrong shape"; var b = FormationProtocol.class.getDeclaredMethod("buildStructure", IStructureValidator.class); b.setAccessible(true); Object r = b.invoke(pr, v); FormationProtocol.FormationResult f = null; MultiblockData d = null;
    for (var c : r.getClass().getDeclaredFields()) { c.setAccessible(true); if (c.get(r) instanceof FormationProtocol.FormationResult x) f = x; if (c.get(r) instanceof MultiblockData x) d = x; } if (!f.isFormed()) return "does not form: " + f.getResultText();
    net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag(); try { d.writeUpdateTag(t, m.getLevel().registryAccess()); } catch (Throwable x) { t.putString("oops", x.toString()); } return "FORMS, volume " + d.getVolume() + "  " + t; }
  public static void main(String[] a) throws Exception { Harness.boot(Path.of(a[0]), Set.of()); FakeLevel base = FakeLevel.make(); int bad = 0;
    for (int i = 2; i < a.length; i++) { Bit bit = (Bit) Harness.U.allocateInstance(Bit.class);
      PonderLevel w = new PonderLevel(BlockPos.ZERO, base) { @Override public ChunkAccess getChunk(int x, int z, ChunkStatus s, boolean f) { return bit; } @Override public LevelChunk getChunk(int x, int z) { return bit; } }; bit.w = w; StructureTemplate t;
      try (InputStream in = Files.newInputStream(Path.of(a[1], a[i] + ".nbt"))) { t = PonderSceneRegistry.loadSchematic(in); } t.placeInWorld(w, BlockPos.ZERO, BlockPos.ZERO, new StructurePlaceSettings(), w.random, 2);
      String said = "no multiblock in it"; var v = Structure.class.getDeclaredMethod("validate", IMultiblockBase.class, Long2ObjectMap.class); v.setAccessible(true);
      for (BlockPos p : BlockPos.betweenClosed(BlockPos.ZERO, new BlockPos(t.getSize()))) if (w.getBlockEntity(p) instanceof IMultiblock<?> m && m instanceof BlockEntity e) { v.invoke(null, m, new Long2ObjectOpenHashMap<>()); said = ask(m); break; }
      if (!said.startsWith("FORMS")) bad++; System.out.println("FORM " + a[i] + ": " + said); }
    System.exit(bad > 0 ? 1 : 0); }
}
