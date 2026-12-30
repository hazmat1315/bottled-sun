package works.halden.replay.client;

import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import works.halden.replay.core.Pal;
import works.halden.replay.core.Site;

/** Block states to palette names and back. Only properties that change the shape are kept, so a machine switching on is not news. */
final class Blocks {
    private static final Set<String> SHAPE = Set.of("axis", "facing", "horizontal_facing", "horizontal_axis", "half", "type", "shape", "face", "part", "hinge", "attachment",
            "north", "south", "east", "west", "up", "down", "top", "bottom", "slope", "casing", "orientation", "rotation", "vertical", "vertical_direction", "ceiling",
            "axis_along_first", "along_first", "top_shaft", "bottom_shaft", "flipped", "leaves", "thickness");

    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores"));

    private final Site site;
    private final Reference2IntOpenHashMap<BlockState> known = new Reference2IntOpenHashMap<>();

    Blocks(Site site) {
        this.site = site;
        known.defaultReturnValue(-1);
    }

    /** The palette number of a state. 0 for air and for things not worth drawing. */
    int of(BlockState s) {
        int i = known.getInt(s);
        if (i < 0) known.put(s, i = look(s));
        return i;
    }

    private int look(BlockState s) {
        Block b = s.getBlock();
        if (s.isAir() || b instanceof SnowLayerBlock || b instanceof BaseFireBlock) return 0;
        boolean wet = !s.getFluidState().isEmpty();
        if (b instanceof LiquidBlock) return site.pal(name(b), wet && s.getFluidState().is(FluidTags.WATER) ? 0x3F76E4 : colour(s), Pal.NATURAL | Pal.FLUID);
        // kelp, seagrass, bubbles: that is just the sea
        if (wet && !s.hasProperty(BlockStateProperties.WATERLOGGED)) return of(s.getFluidState().createLegacyBlock());
        if (s.getRenderShape() == RenderShape.INVISIBLE) return 0;
        int f = 0;
        if (s.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES) || s.is(BlockTags.DIRT) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.SAND) || s.is(ORES)
                || s.is(net.minecraft.world.level.block.Blocks.BEDROCK)) f = Pal.GROUND;
        else if (s.is(BlockTags.LEAVES)) f = Pal.NATURAL | Pal.LEAVES;
        else if (s.is(BlockTags.LOGS) && name(b).endsWith("_log") || s.canBeReplaced() || b instanceof BushBlock || b instanceof VineBlock || s.is(BlockTags.FLOWERS) || s.is(BlockTags.CROPS)
                || s.is(BlockTags.ICE)) f = Pal.NATURAL;
        StringBuilder key = new StringBuilder(name(b));
        BlockState plain = b.defaultBlockState();
        char sep = '[';
        for (Property<?> p : s.getProperties()) {
            if (!SHAPE.contains(p.getName()) || s.getValue(p).equals(plain.getValue(p))) continue;
            key.append(sep).append(p.getName()).append('=').append(value(s, p));
            sep = ',';
        }
        if (sep == ',') key.append(']');
        return site.pal(key.toString(), colour(s), f);
    }

    static String name(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).toString();
    }

    private static <T extends Comparable<T>> String value(BlockState s, Property<T> p) {
        return p.getName(s.getValue(p));
    }

    private static int colour(BlockState s) {
        try {
            return s.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col;
        } catch (RuntimeException e) {
            return 0x909090;
        }
    }

    static String id(String key) {
        int i = key.indexOf('[');
        return i < 0 ? key : key.substring(0, i);
    }

    /** The state to draw for a name, dressed for the occasion: lamps lit, crops ripe. Null if the block no longer exists. */
    static BlockState parse(String key) {
        ResourceLocation at = ResourceLocation.tryParse(id(key));
        Optional<Block> b = at == null ? Optional.empty() : BuiltInRegistries.BLOCK.getOptional(at);
        if (b.isEmpty()) return null;
        BlockState s = b.get().defaultBlockState();
        int i = key.indexOf('[');
        if (i > 0) for (String kv : key.substring(i + 1, key.length() - 1).split(",")) {
            int q = kv.indexOf('=');
            Property<?> p = q < 0 ? null : b.get().getStateDefinition().getProperty(kv.substring(0, q));
            if (p != null) s = with(s, p, kv.substring(q + 1));
        }
        if (s.hasProperty(BlockStateProperties.LIT)) s = s.setValue(BlockStateProperties.LIT, true);
        if (b.get() instanceof CropBlock) for (Property<?> p : s.getProperties()) if (p instanceof IntegerProperty n && p.getName().equals("age")) s = s.setValue(n, n.getPossibleValues().stream().max(Integer::compare).orElse(0));
        return s;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState s, Property<T> p, String v) {
        return p.getValue(v).map(x -> s.setValue(p, x)).orElse(s);
    }
}
