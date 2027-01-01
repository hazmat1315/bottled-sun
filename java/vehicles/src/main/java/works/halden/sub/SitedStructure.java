package works.halden.sub;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

/**
 * One building from a template pool, put where a builder would put it. A jigsaw structure asks for the height of the
 * ground in one spot and hangs the rest over whatever is next to it. This one looks around for the most level plot
 * within {@code search} blocks, gives up if even that falls away by more than {@code max_drop}, tells the terrain where
 * its real ground floor is, and at the end lengthens everything that should be standing on the ground until it does.
 */
public final class SitedStructure extends Structure {
    public static final MapCodec<SitedStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.pool),
            Heightmap.Types.CODEC.fieldOf("heightmap").forGetter(s -> s.heightmap),
            Codec.intRange(0, 48).optionalFieldOf("sunk", 0).forGetter(s -> s.sunk),
            Codec.intRange(0, 48).optionalFieldOf("search", 24).forGetter(s -> s.search),
            Codec.intRange(0, 64).optionalFieldOf("max_drop", 6).forGetter(s -> s.maxDrop),
            Codec.intRange(0, 48).optionalFieldOf("feet", 0).forGetter(s -> s.feet),
            BlockState.CODEC.optionalFieldOf("footing").forGetter(s -> s.footing)
    ).apply(i, SitedStructure::new));

    /** No footing goes deeper than this. A hole that deep is a cave, and caves are allowed. */
    private static final int DEEPEST = 32;
    /** Ground thinner than this over a gap is a shelf. */
    private static final int SHELF = 8;
    /** How far round the building the ground is checked for shelves. */
    private static final int YARD = 8;
    /** Level enough: no need to look any further. */
    private static final int GOOD = 2;

    private final Holder<StructureTemplatePool> pool;
    private final Heightmap.Types heightmap;
    /** how many layers of the template are below ground */
    private final int sunk;
    private final int search;
    private final int maxDrop;
    /** the highest layer of the template that may be the underside of a foot, a wall or a floor */
    private final int feet;
    /** what footings are made of. Missing: more of whatever is above them */
    private final Optional<BlockState> footing;

    private SitedStructure(StructureSettings settings, Holder<StructureTemplatePool> pool, Heightmap.Types heightmap, int sunk, int search, int maxDrop, int feet, Optional<BlockState> footing) {
        super(settings);
        this.pool = pool;
        this.heightmap = heightmap;
        this.sunk = sunk;
        this.search = search;
        this.maxDrop = maxDrop;
        this.feet = feet;
        this.footing = footing;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        WorldgenRandom random = c.random();
        Rotation rotation = Rotation.getRandom(random);
        StructurePoolElement element = pool.value().getRandomTemplate(random);
        int cx = c.chunkPos().getMiddleBlockX(), cz = c.chunkPos().getMiddleBlockZ();
        // the same question every structure is asked, but before the expensive part
        if (!fits(c, cx, height(c, cx, cz), cz)) {
            return Optional.empty();
        }
        BoundingBox box = element.getBoundingBox(c.structureTemplateManager(), BlockPos.ZERO, rotation);
        int w = box.getXSpan(), d = box.getZSpan(), step = Math.clamp(Math.min(w, d) / 5, 4, 8);
        int nx = Math.max(1, w / 2 / step), nz = Math.max(1, d / 2 / step), reach = search / step;
        Long2IntOpenHashMap seen = new Long2IntOpenHashMap();
        int[] h = new int[(2 * nx + 1) * (2 * nz + 1)];
        double best = Double.MAX_VALUE;
        int bx = 0, by = 0, bz = 0;
        // from the middle outwards, so that a good plot close by ends the search
        search:
        for (int ring = 0; ring <= reach; ring++) {
            for (int ox = -ring; ox <= ring; ox++) {
                for (int oz = -ring; oz <= ring; oz += Math.abs(ox) == ring ? 1 : 2 * ring) {
                    int n = 0;
                    for (int ix = -nx; ix <= nx; ix++) {
                        for (int iz = -nz; iz <= nz; iz++) {
                            int gx = ox + ix, gz = oz + iz;
                            long key = ChunkPos.asLong(gx, gz);
                            int y = seen.getOrDefault(key, Integer.MIN_VALUE);
                            if (y == Integer.MIN_VALUE) {
                                y = height(c, cx + gx * step, cz + gz * step);
                                seen.put(key, y);
                            }
                            h[n++] = y;
                        }
                    }
                    Arrays.sort(h);
                    // the odd boulder or hole under a corner is dug away or filled in, so it does not count
                    int drop = h[h.length * 9 / 10] - h[h.length / 10], x = cx + ox * step, z = cz + oz * step, y = h[h.length * 3 / 5];
                    double score = drop + 0.25 * ring;
                    if (drop > maxDrop || score >= best || !fits(c, x, y, z)) {
                        continue;
                    }
                    best = score;
                    bx = x;
                    by = y;
                    bz = z;
                    if (drop <= GOOD) {
                        break search;
                    }
                }
            }
        }
        if (best == Double.MAX_VALUE) {
            return Optional.empty();
        }
        BlockPos at = new BlockPos(bx - w / 2 - box.minX(), by - sunk - box.minY(), bz - d / 2 - box.minZ());
        return Optional.of(new GenerationStub(new BlockPos(bx, by, bz), b -> b.addPiece(new PoolElementStructurePiece(c.structureTemplateManager(), element, at,
                sunk, rotation, element.getBoundingBox(c.structureTemplateManager(), at, rotation), LiquidSettings.IGNORE_WATERLOGGING))));
    }

    private int height(GenerationContext c, int x, int z) {
        return c.chunkGenerator().getFirstFreeHeight(x, z, heightmap, c.heightAccessor(), c.randomState());
    }

    private static boolean fits(GenerationContext c, int x, int y, int z) {
        return c.validBiome().test(c.chunkGenerator().getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z), c.randomState().sampler()));
    }

    @Override
    public void afterPlace(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos pos, PiecesContainer pieces) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (StructurePiece piece : pieces.pieces()) {
            BoundingBox b = piece.getBoundingBox();
            for (int x = Math.max(b.minX(), chunk.minX()); x <= Math.min(b.maxX(), chunk.maxX()); x++) {
                for (int z = Math.max(b.minZ(), chunk.minZ()); z <= Math.min(b.maxZ(), chunk.maxZ()); z++) {
                    foot(level, p, x, z, b.minY());
                }
            }
            if (terrainAdaptation() == TerrainAdjustment.NONE) {
                continue;
            }
            for (int x = Math.max(b.minX() - YARD, chunk.minX()); x <= Math.min(b.maxX() + YARD, chunk.maxX()); x++) {
                for (int z = Math.max(b.minZ() - YARD, chunk.minZ()); z <= Math.min(b.maxZ() + YARD, chunk.maxZ()); z++) {
                    thicken(level, p, x, z, b.minY() + sunk - 1);
                }
            }
        }
    }

    /**
     * Next to a cliff the game levels the plot with a thin shelf of ground that has nothing under it. Where the ground is
     * less than {@link #SHELF} thick and there is a gap below, the gap is filled.
     */
    private static void thicken(WorldGenLevel level, BlockPos.MutableBlockPos p, int x, int z, int ground) {
        int y = ground;
        while (y > ground - 6 && open(level.getBlockState(p.set(x, y, z)))) {
            y--;
        }
        int top = y;
        BlockState last = null;
        while (top - y < SHELF && !open(level.getBlockState(p.set(x, y, z)))) {
            last = level.getBlockState(p);
            y--;
        }
        if (last == null || top - y >= SHELF || !last.isCollisionShapeFullBlock(level, p.set(x, y + 1, z))) {
            return;
        }
        int bottom = y;
        while (bottom > level.getMinBuildHeight() && y - bottom <= DEEPEST && open(level.getBlockState(p.set(x, bottom, z)))) {
            bottom--;
        }
        if (y - bottom > DEEPEST || bottom <= level.getMinBuildHeight()) {
            return;
        }
        for (int k = y; k > bottom; k--) {
            level.setBlock(p.set(x, k, z), last, Block.UPDATE_CLIENTS);
        }
    }

    private void foot(WorldGenLevel level, BlockPos.MutableBlockPos p, int x, int z, int low) {
        int y = low + feet;
        while (y >= low && open(level.getBlockState(p.set(x, y, z)))) {
            y--;
        }
        if (y < low) {
            return;
        }
        BlockState above = level.getBlockState(p.set(x, y, z));
        while (y > level.getMinBuildHeight() && !open(level.getBlockState(p.set(x, y - 1, z)))) {
            y--;
            if (y < low) {
                return;
            }
            above = level.getBlockState(p);
        }
        int bottom = y - 1;
        while (bottom > level.getMinBuildHeight() && y - bottom <= DEEPEST && open(level.getBlockState(p.set(x, bottom, z)))) {
            bottom--;
        }
        if (y - bottom > DEEPEST || bottom <= level.getMinBuildHeight()) {
            return;
        }
        BlockState fill = footing.orElse(above.isCollisionShapeFullBlock(level, p.set(x, y, z)) ? above : null);
        if (fill == null) {
            return;
        }
        for (int k = y - 1; k > bottom; k--) {
            level.setBlock(p.set(x, k, z), fill, Block.UPDATE_CLIENTS);
        }
    }

    private static boolean open(BlockState s) {
        return s.isAir() || s.canBeReplaced() || !s.getFluidState().isEmpty() && !s.blocksMotion();
    }

    @Override
    public StructureType<?> type() {
        return HaldenSub.SITED.get();
    }
}
