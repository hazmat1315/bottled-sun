import java.nio.file.*; import java.util.*;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.core.*; import net.minecraft.core.registries.*; import net.minecraft.world.level.block.*; import net.minecraft.world.level.block.entity.*; import net.minecraft.world.level.block.state.*;
/** Test only. Puts every Mekanism block down in a ponder world, one at a time and in every state, ticks it, saves it, loads it and asks for its model data. Prints what throws.  tools/mekcheck.sh lab */
public class MekLab {
  public static void main(String[] a) throws Exception {
    Harness.boot(Path.of(a[0]), Set.of()); FakeLevel base = FakeLevel.make(); int blocks = 0, tiles = 0, tick = 0; Map<String, String> bad = new TreeMap<>();
    for (Block b : BuiltInRegistries.BLOCK) { String id = BuiltInRegistries.BLOCK.getKey(b).toString(); if (!id.startsWith("mekanism")) continue; blocks++;
      List<BlockState> all = b.getStateDefinition().getPossibleStates(); if (all.size() > 64) all = all.subList(0, 64);
      for (BlockState st : all) { String at = "place"; try { PonderLevel w = SceneTest.world(base); BlockPos p = new BlockPos(2, 2, 2);
          for (Direction d : Direction.values()) w.setBlock(p.relative(d), Blocks.STONE.defaultBlockState(), 3);
          w.setBlock(p, st, 3); at = "newBlockEntity"; if (st.getBlock() instanceof EntityBlock e) { BlockEntity raw = e.newBlockEntity(p, st); if (raw == null) continue; if (st == all.get(0)) tiles++;
            at = "level"; BlockEntity t = w.getBlockEntity(p); if (t == null) { bad.put(id, "no tile"); continue; }
            at = "backup"; w.createBackup(); at = "modeldata"; t.getModelData();
            at = "ticker"; @SuppressWarnings("unchecked") BlockEntityTicker<BlockEntity> k = (BlockEntityTicker<BlockEntity>) e.getTicker(w, st, t.getType());
            if (k != null) { if (st == all.get(0)) tick++; at = "tick"; for (int i = 0; i < 80; i++) k.tick(w, p, st, t); }
            at = "restore"; w.restore(); at = "remove"; w.setBlock(p, Blocks.AIR.defaultBlockState(), 3); } }
        catch (Throwable x) { StackTraceElement[] s = x.getStackTrace(); bad.putIfAbsent(id + " " + at, x + " | " + s[0] + " < " + (s.length > 1 ? s[1] : "") + " < " + (s.length > 2 ? s[2] : "")); } } }
    System.out.println(blocks + " blocks, " + tiles + " with a tile, " + tick + " with a client ticker, " + bad.size() + " trouble"); bad.forEach((k, v) -> System.out.println("BAD " + k + ": " + v)); System.exit(0);
  }
}
