package works.halden.sub;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A packed craft. It keeps the hull, the cargo and the name. */
@SuppressWarnings("deprecation") // NeoForge marks a few vanilla methods; they are still the right ones here
public abstract class CraftItem extends Item {
    private static final double[] ON_GROUND = {0.0, 0.5, 1.0};
    private static final double[] ON_WATER = {-0.95, -0.5, 0.0};
    private static final double[] LOOSE = {-1.0, 0.0, 1.0};

    protected CraftItem(Properties properties) {
        super(properties);
    }

    protected abstract HaldenCraft create(Level level);

    /** Whether it may be let go in the open, away from any ground. */
    protected boolean floatsHere(Level level, boolean diving) {
        return diving;
    }

    protected boolean sitsInWater() {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean diving = player.isEyeInFluid(FluidTags.WATER);
        HaldenCraft craft = create(level);
        double half = craft.getBbWidth() / 2.0 + 0.05;
        BlockHitResult hit = getPlayerPOVHitResult(level, player, diving ? ClipContext.Fluid.NONE : ClipContext.Fluid.ANY);
        Vec3 at;
        double[] lifts;
        if (hit.getType() == HitResult.Type.BLOCK) {
            boolean water = sitsInWater() && !diving && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER);
            at = hit.getLocation();
            if (hit.getDirection().getAxis().isHorizontal()) at = at.add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(half));
            lifts = water ? ON_WATER : ON_GROUND;
        } else if (floatsHere(level, diving)) {
            at = player.getEyePosition().add(player.getLookAngle().scale(half + 2.0));
            lifts = LOOSE;
        } else {
            return InteractionResultHolder.pass(stack);
        }
        craft.setYRot(player.getYRot());
        craft.unpack(stack);
        boolean fits = false;
        for (double lift : lifts) {
            craft.setPos(at.x, at.y + lift, at.z);
            if (level.noCollision(craft, craft.getBoundingBox().deflate(0.02))) {
                fits = true;
                break;
            }
        }
        if (!fits) {
            if (level.isClientSide) player.displayClientMessage(Component.translatable("item.haldensub.no_room", getDescription()), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            craft.setOldPosAndRot();
            level.addFreshEntity(craft);
            level.playSound(null, craft.getX(), craft.getY(), craft.getZ(), HaldenSub.S_HATCH.get(), SoundSource.NEUTRAL, 0.8F, 0.8F);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, at);
            stack.consume(1, player);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static float integrity(ItemStack stack) {
        return stack.getOrDefault(HaldenSub.INTEGRITY.get(), 100F);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return integrity(stack) < 100F;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.max(1, Math.round(integrity(stack) * 0.13F));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(integrity(stack) / 300F, 1F, 1F);
    }

    protected static void describe(ItemStack stack, List<Component> lines) {
        float left = integrity(stack);
        if (left < 100F) {
            lines.add(Component.translatable("item.haldensub.integrity", Mth.ceil(left)).withStyle(left < 40F ? ChatFormatting.RED : ChatFormatting.GOLD));
        }
        long stacks = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyStream().count();
        if (stacks > 0) lines.add(Component.translatable("item.haldensub.cargo", stacks).withStyle(ChatFormatting.GRAY));
    }

    /** No craft inside craft. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void onDestroyed(ItemEntity entity) {
        ItemContainerContents cargo = entity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        if (cargo != null) ItemUtils.onContainerDestroyed(entity, cargo.nonEmptyItemsCopy());
    }
}
