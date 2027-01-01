package works.halden.sub;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.SubLevel;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Keeps the water out of craft built from blocks. Sable draws a closed hull as dry, but the people in it still drown.
 * Starting where somebody stands, this spreads out through the open blocks that are below the waterline. If that reaches
 * the outside, the hull leaks and they are as wet as they look. If it does not, they are dry. An open boat works too,
 * because air above the waterline is not a leak.
 */
public final class DryHull {
    private static final boolean ON = ModList.get() != null && ModList.get().isLoaded("sable");
    private static final int BIGGEST = 12000;
    private static final int REMEMBER = 20;
    private static final Map<SubLevel, List<Room>> SERVER = new WeakHashMap<>();
    private static final Map<SubLevel, List<Room>> CLIENT = new WeakHashMap<>();

    private record Room(long until, boolean dry, LongOpenHashSet cells) {
    }

    private DryHull() {
    }

    /** Is this entity somewhere that would be under water, if it were not for the hull round it? */
    public static boolean dry(Entity e) {
        return ON && Inner.find(e, true) != null;
    }

    /** Is this entity aboard a craft with this block within reach of it, in the craft's own space? */
    public static boolean carries(Entity e, String block, int reach) {
        return ON && Inner.carries(e, block, reach);
    }

    /** Everything that touches Sable's classes, so that they are only loaded when it is there. */
    private static final class Inner {
        static SubLevel find(Entity e, boolean mustBeDry) {
            Level level = e.level();
            Vec3 at = e.position().add(0.0, Math.min(0.4, e.getBbHeight() * 0.5), 0.0);
            if (mustBeDry && level.getFluidState(BlockPos.containing(at)).isEmpty() && level.getFluidState(BlockPos.containing(e.getEyePosition())).isEmpty()) return null;
            SubLevelContainer all = SubLevelContainer.getContainer(level);
            if (all == null) return null;
            for (SubLevel ship : all.getAllSubLevels()) {
                if (ship.isRemoved() || !ship.boundingBox().contains(at.x, at.y, at.z)) continue;
                Pose3dc pose = ship.logicalPose();
                BlockPos cell = BlockPos.containing(pose.transformPositionInverse(at));
                if (!mustBeDry) return ship;
                if (sealed(level, cell)) cell = BlockPos.containing(pose.transformPositionInverse(e.getEyePosition()));
                if (room(level, ship, pose, cell).dry) return ship;
            }
            return null;
        }

        static Room room(Level level, SubLevel ship, Pose3dc pose, BlockPos start) {
            List<Room> known = (level.isClientSide ? CLIENT : SERVER).computeIfAbsent(ship, s -> new ArrayList<>());
            long now = level.getGameTime(), key = start.asLong();
            known.removeIf(r -> r.until < now || r.until > now + REMEMBER);
            for (Room r : known) if (r.cells.contains(key)) return r;
            Room r = spread(level, ship, pose, start, now + REMEMBER);
            known.add(r);
            return r;
        }

        static Room spread(Level level, SubLevel ship, Pose3dc pose, BlockPos start, long until) {
            BoundingBox3ic box = ship.getPlot().getBoundingBox();
            LongOpenHashSet seen = new LongOpenHashSet();
            LongArrayFIFOQueue todo = new LongArrayFIFOQueue();
            seen.add(start.asLong());
            todo.enqueue(start.asLong());
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            while (!todo.isEmpty()) {
                long at = todo.dequeueLong();
                int x = BlockPos.getX(at), y = BlockPos.getY(at), z = BlockPos.getZ(at);
                if (x < box.minX() || y < box.minY() || z < box.minZ() || x > box.maxX() || y > box.maxY() || z > box.maxZ() || seen.size() > BIGGEST) return new Room(until, false, seen);
                for (Direction d : Direction.values()) {
                    p.set(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ());
                    long next = p.asLong();
                    if (seen.contains(next) || sealed(level, p)) continue;
                    Vec3 world = pose.transformPosition(Vec3.atCenterOf(p));
                    if (level.getFluidState(BlockPos.containing(world)).isEmpty()) continue;
                    seen.add(next);
                    todo.enqueue(next);
                }
            }
            return new Room(until, true, seen);
        }

        @SuppressWarnings("deprecation")
        static boolean sealed(Level level, BlockPos pos) {
            BlockState s = level.getBlockState(pos);
            if (s.isAir()) return false;
            if (s.getBlock() instanceof DoorBlock || s.getBlock() instanceof TrapDoorBlock) return !s.getValue(BlockStateProperties.OPEN);
            if (s.getBlock() instanceof SlabBlock) return s.getValue(SlabBlock.TYPE) == SlabType.DOUBLE;
            return !s.hasProperty(BlockStateProperties.WATERLOGGED) && s.blocksMotion();
        }

        static boolean carries(Entity e, String block, int reach) {
            SubLevel ship = find(e, false);
            if (ship == null) return false;
            BlockPos c = BlockPos.containing(ship.logicalPose().transformPositionInverse(e.position()));
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-reach, -reach, -reach), c.offset(reach, reach, reach))) {
                BlockState s = e.level().getBlockState(p);
                if (!s.isAir() && BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString().equals(block)) return true;
            }
            return false;
        }
    }
}
