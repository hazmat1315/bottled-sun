package works.halden.sub;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What being indoors does for you. */
public final class RiderEvents {
    private RiderEvents() {}

    /** Last word, after any mod that thinks there is no air out there. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void breathe(LivingBreatheEvent event) {
        if (event.getEntity().getVehicle() instanceof HaldenCraft) event.setCanBreathe(true);
    }

    /** Anything that bites a rider bites the hull instead. */
    @SubscribeEvent
    public static void shield(LivingIncomingDamageEvent event) {
        if (!(event.getEntity().getVehicle() instanceof HaldenCraft craft)) return;
        DamageSource source = event.getSource();
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING)
                || source.is(DamageTypes.FALL) || source.is(DamageTypes.FLY_INTO_WALL)
                || source.is(DamageTypeTags.IS_EXPLOSION) // the hull is hit by the blast on its own account
                || craft instanceof ShipEntity && weather(source)) {
            event.setCanceled(true);
            return;
        }
        // thorns, poison and the rider's own mistakes still count
        if (source.getDirectEntity() != null && source.getEntity() != event.getEntity()) {
            event.setCanceled(true);
            craft.hitHull(source, event.getAmount());
        }
    }

    /** Cold, heat, and Northstar's vacuum and acid rain, all of which it deals out as damage. */
    private static boolean weather(DamageSource source) {
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FREEZING)) return true;
        ResourceKey<DamageType> key = source.typeHolder().getKey();
        return source.getDirectEntity() == null && key != null && key.location().getNamespace().equals("northstar");
    }

    /** Hot and cold planets set fire to people or freeze them every tick. Not the ones who are indoors. */
    @SubscribeEvent
    public static void comfort(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.getVehicle() instanceof ShipEntity && !player.level().isClientSide) {
            if (player.getRemainingFireTicks() > 0) {
                player.setRemainingFireTicks(0);
                player.setSharedFlagOnFire(false);
            }
            if (player.getTicksFrozen() > 0) player.setTicksFrozen(0);
        }
    }

    /**
     * Northstar sends everything that crosses the edge of space to the next dimension by itself. A rider's feet can cross
     * a moment before the craft does, which would leave the craft behind, so riders wait for it.
     */
    @SubscribeEvent
    public static void crossTogether(EntityTravelToDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getVehicle() instanceof HaldenCraft
                && (player.getY() < player.level().getMinBuildHeight() + 4 || player.getY() > player.level().getMaxBuildHeight())) {
            event.setCanceled(true);
        }
    }

    /** A rider can patch the hull and fill the tank from the inside. */
    @SubscribeEvent
    public static void useInside(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (player.getVehicle() instanceof HaldenCraft craft
                && (craft.tryRepair(player, event.getItemStack()) || craft.tryFeed(player, event.getItemStack()))) {
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
            event.setCanceled(true);
        }
    }
}
