package works.halden.collider.jei;

import java.util.List;
import java.util.Locale;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import works.halden.collider.CollidingRecipe;
import works.halden.collider.HaldenCollider;

/** Shows collisions in JEI. Only loaded when JEI is there. */
@JeiPlugin
public final class ColliderJei implements IModPlugin {
    static final RecipeType<RecipeHolder<CollidingRecipe>> TYPE = RecipeType.createRecipeHolderType(HaldenCollider.id("colliding"));

    @Override
    public ResourceLocation getPluginUid() {
        return HaldenCollider.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new Category(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level != null) registration.addRecipes(TYPE, level.getRecipeManager().getAllRecipesFor(HaldenCollider.COLLIDING.get()));
        registration.addIngredientInfo(new ItemStack(HaldenCollider.DETECTOR.get()), VanillaTypes.ITEM_STACK, Component.translatable("jei.haldencollider.hall"));
        registration.addIngredientInfo(new ItemStack(HaldenCollider.COLLIDER_CONTROLLER.get()), VanillaTypes.ITEM_STACK, Component.translatable("jei.haldencollider.ring"));
        registration.addIngredientInfo(new ItemStack(HaldenCollider.CRYO_PUMP.get()), VanillaTypes.ITEM_STACK, Component.translatable("jei.haldencollider.cold"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (var b : List.of(HaldenCollider.COLLIDER_CONTROLLER, HaldenCollider.DETECTOR, HaldenCollider.INJECTOR)) registration.addRecipeCatalyst(new ItemStack(b.get()), TYPE);
    }

    private static final class Category implements IRecipeCategory<RecipeHolder<CollidingRecipe>> {
        private static final int W = 150, H = 66, MIDDLE = 46, ROW = 12;
        private final IDrawable icon;
        private final IDrawable slot;

        Category(IGuiHelper gui) {
            icon = gui.createDrawableItemStack(new ItemStack(HaldenCollider.DETECTOR.get()));
            slot = gui.getSlotDrawable();
        }

        @Override
        public RecipeType<RecipeHolder<CollidingRecipe>> getRecipeType() {
            return TYPE;
        }

        @Override
        public Component getTitle() {
            return Component.translatable("jei.haldencollider.title");
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public int getWidth() {
            return W;
        }

        @Override
        public int getHeight() {
            return H;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<CollidingRecipe> holder, IFocusGroup focuses) {
            CollidingRecipe r = holder.value();
            for (int i = 0; i < r.inputs().size(); i++) {
                SizedIngredient in = r.inputs().get(i);
                builder.addSlot(RecipeIngredientRole.INPUT, i == 0 ? 6 : MIDDLE + 26, ROW).setBackground(slot, -1, -1).addItemStacks(List.of(in.getItems()));
            }
            int x = 94;
            for (int i = 0; i < r.results().size(); i++) {
                CollidingRecipe.Result out = r.results().get(i);
                IRecipeSlotBuilder s = builder.addSlot(RecipeIngredientRole.OUTPUT, x + i % 3 * 18, r.results().size() > 3 ? ROW - 9 + i / 3 * 18 : ROW).setBackground(slot, -1, -1).addItemStack(out.stack());
                if (out.chance() < 1 || out.rare()) s.addRichTooltipCallback((view, lines) -> {
                    lines.add(Component.translatable("gui.haldencollider.chance", percent(out.chance())).withStyle(ChatFormatting.GOLD));
                    if (out.rare()) lines.add(Component.translatable("gui.haldencollider.rare").withStyle(ChatFormatting.LIGHT_PURPLE));
                });
            }
        }

        static String number(long fe) {
            double n = fe >= 1_000_000_000L ? fe / 1.0E9 : fe / 1.0E6;
            return n == Math.rint(n) ? String.format(Locale.ROOT, "%.0f", n) : String.format(Locale.ROOT, "%.1f", n);
        }

        static String percent(float chance) {
            float p = chance * 100;
            return p == Math.round(p) ? String.valueOf(Math.round(p)) : String.format(Locale.ROOT, "%.1f", p);
        }

        @Override
        public void draw(RecipeHolder<CollidingRecipe> holder, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
            CollidingRecipe r = holder.value();
            Font font = Minecraft.getInstance().font;
            // two beads on their way to each other, and the flash between them
            double t = System.currentTimeMillis() % 1600 / 1600.0;
            int y = ROW + 8, a = 26, b = r.inputs().size() > 1 ? MIDDLE + 24 : 70, mid = (a + b) / 2;
            g.fill(a, y, b, y + 1, 0xFF6A7682);
            if (t < 0.75) {
                int d = (int) ((mid - a) * t / 0.75);
                bead(g, a + d, y);
                bead(g, b - d, y);
            } else {
                int s = (int) ((t - 0.75) * 32), al = (int) (255 * (1 - (t - 0.75) * 4)) << 24;
                g.fill(mid - s, y, mid + s + 1, y + 1, al | 0x40D8FF);
                g.fill(mid, y - s, mid + 1, y + s + 1, al | 0x40D8FF);
                g.fill(mid - 1, y - 1, mid + 2, y + 2, al | 0xFFFFFF);
            }
            for (int i = 0; i < r.results().size(); i++) {
                CollidingRecipe.Result out = r.results().get(i);
                if (r.results().size() > 3 || out.chance() >= 1 && !out.rare()) continue;
                String p = percent(out.chance()) + "%";
                g.drawString(font, p, 94 + i * 18 + 8 - font.width(p) / 2, ROW + 19, out.rare() ? 0xFFA040C0 : 0xFF606060, false);
            }
            g.drawString(font, Component.translatable("jei.haldencollider.energy", Math.round(r.energy())), 4, 43, 0xFF1C6C84, false);
            Component time = Component.translatable(r.fe() >= 1_000_000_000L ? "jei.haldencollider.time_big" : "jei.haldencollider.time", String.format(Locale.ROOT, "%.0f", r.time() / 20.0), number(r.fe()));
            g.drawString(font, time, 4, 55, 0xFF606060, false);
        }

        private static void bead(GuiGraphics g, int x, int y) {
            g.fill(x - 2, y - 1, x + 3, y + 2, 0x8040D8FF);
            g.fill(x - 1, y - 2, x + 2, y + 3, 0x8040D8FF);
            g.fill(x - 1, y - 1, x + 2, y + 2, 0xFFFFFFFF);
        }
    }
}
