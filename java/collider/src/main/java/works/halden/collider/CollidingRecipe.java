package works.halden.collider;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/**
 * haldencollider:colliding. inputs: one or two of {item or tag, count}. energy: TeV the beam must have. fe: energy for the
 * whole run, on top of what the ring itself uses. time: ticks at exactly that energy. results: {id, count, chance, rare}.
 */
public record CollidingRecipe(List<SizedIngredient> inputs, float energy, long fe, int time, List<Result> results) implements Recipe<CollidingRecipe.Input> {
    public record Result(ItemStack stack, float chance, boolean rare) {
        static final Codec<Result> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("id").forGetter(r -> r.stack.getItemHolder()),
                Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(r -> r.stack.getCount()),
                Codec.floatRange(0, 1).optionalFieldOf("chance", 1F).forGetter(Result::chance),
                Codec.BOOL.optionalFieldOf("rare", false).forGetter(Result::rare)).apply(i, (item, n, chance, rare) -> new Result(new ItemStack(item, n), chance, rare)));
        static final StreamCodec<RegistryFriendlyByteBuf, Result> STREAM = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Result::stack, ByteBufCodecs.FLOAT, Result::chance, ByteBufCodecs.BOOL, Result::rare, Result::new);
    }

    public record Input(ItemStack one, ItemStack two) implements RecipeInput {
        @Override
        public ItemStack getItem(int slot) {
            return slot == 0 ? one : two;
        }

        @Override
        public int size() {
            return 2;
        }
    }

    public static final class Serializer implements RecipeSerializer<CollidingRecipe> {
        private static final MapCodec<CollidingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                SizedIngredient.FLAT_CODEC.listOf(1, 2).fieldOf("inputs").forGetter(CollidingRecipe::inputs),
                Codec.floatRange(1, 10_000).fieldOf("energy").forGetter(CollidingRecipe::energy),
                Codec.LONG.optionalFieldOf("fe", 0L).forGetter(CollidingRecipe::fe),
                Codec.intRange(20, 72_000).optionalFieldOf("time", 400).forGetter(CollidingRecipe::time),
                Result.CODEC.listOf(1, 6).fieldOf("results").forGetter(CollidingRecipe::results)).apply(i, CollidingRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, CollidingRecipe> STREAM = StreamCodec.composite(
                SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()), CollidingRecipe::inputs, ByteBufCodecs.FLOAT, CollidingRecipe::energy,
                ByteBufCodecs.VAR_LONG, CollidingRecipe::fe, ByteBufCodecs.VAR_INT, CollidingRecipe::time,
                Result.STREAM.apply(ByteBufCodecs.list()), CollidingRecipe::results, CollidingRecipe::new);

        @Override
        public MapCodec<CollidingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CollidingRecipe> streamCodec() {
            return STREAM;
        }
    }

    /** How many to take from each slot, or null if this is not the recipe. Either order will do. */
    int[] plan(Input in) {
        SizedIngredient a = inputs.getFirst();
        if (inputs.size() == 1) return a.test(in.one) ? new int[] {a.count(), 0} : a.test(in.two) ? new int[] {0, a.count()} : null;
        SizedIngredient b = inputs.get(1);
        if (a.test(in.one) && b.test(in.two)) return new int[] {a.count(), b.count()};
        return a.test(in.two) && b.test(in.one) ? new int[] {b.count(), a.count()} : null;
    }

    static List<RecipeHolder<CollidingRecipe>> all(Level level) {
        return level.getRecipeManager().getAllRecipesFor(HaldenCollider.COLLIDING.get());
    }

    static boolean uses(Level level, ItemStack stack) {
        for (RecipeHolder<CollidingRecipe> r : all(level)) for (SizedIngredient in : r.value().inputs) if (in.ingredient().test(stack)) return true;
        return false;
    }

    /** The recipe for what is in the injector: the most demanding one the ring can manage, or else the easiest one it can not. */
    static RecipeHolder<CollidingRecipe> find(Level level, Input in, double energy) {
        RecipeHolder<CollidingRecipe> best = null;
        for (RecipeHolder<CollidingRecipe> r : all(level)) if (r.value().plan(in) != null && (best == null || better(r.value(), best.value(), energy))) best = r;
        return best;
    }

    private static boolean better(CollidingRecipe a, CollidingRecipe b, double energy) {
        boolean can = a.energy <= energy, could = b.energy <= energy;
        if (a.inputs.size() != b.inputs.size()) return a.inputs.size() > b.inputs.size(); // both slots full means both are meant
        if (can != could) return can;
        return can ? a.energy > b.energy : a.energy < b.energy;
    }

    @Override
    public boolean matches(Input in, Level level) {
        return plan(in) != null;
    }

    @Override
    public ItemStack assemble(Input in, HolderLookup.Provider lookup) {
        return getResultItem(lookup).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider lookup) {
        return results.getFirst().stack();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        for (SizedIngredient in : inputs) list.add(in.ingredient());
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true; // keeps it out of the crafting book
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HaldenCollider.COLLIDING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HaldenCollider.COLLIDING.get();
    }
}
