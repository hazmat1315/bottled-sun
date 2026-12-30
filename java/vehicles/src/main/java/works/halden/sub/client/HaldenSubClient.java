package works.halden.sub.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import works.halden.sub.HaldenSub;
import works.halden.sub.HaldenCraft;
import works.halden.sub.ShipControls;
import works.halden.sub.ShipEntity;
import works.halden.sub.ShipType;
import works.halden.sub.ShuttleFuel;
import works.halden.sub.SubmarineEntity;

/** Everything that only exists on a client. Never loaded by a dedicated server. */
@Mod(value = HaldenSub.ID, dist = Dist.CLIENT)
public final class HaldenSubClient {
    /** Only listens while you sit in one of our craft, so it can share its key with anything outside. */
    private static final IKeyConflictContext ABOARD = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            return Minecraft.getInstance().screen == null && riding() != null;
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            // NeoForge ignores a plain key while Alt is held unless its context overlaps the normal game one,
            // and the default key here is Alt itself
            return other == this || other == KeyConflictContext.IN_GAME;
        }
    };

    /** Not Ctrl: on a Mac, Ctrl and a left click make a right click, and the left click fires the laser. */
    public static final KeyMapping DIVE = new KeyMapping("key.haldensub.dive", ABOARD,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "key.categories.haldensub");
    public static final KeyMapping BOOST = new KeyMapping("key.haldensub.boost", ABOARD,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.haldensub");

    static int ticksAboard;
    private static EngineSound engine;
    private static EngineSound laser;
    private static int toldShip = -1;
    private static int toldFlags;

    public HaldenSubClient(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.register(DIVE);
            e.register(BOOST);
        });
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> {
            e.registerLayerDefinition(SubmarineModel.LAYER, SubmarineModel::create);
            e.registerLayerDefinition(ShipModel.SHUTTLE, ShipModel::shuttle);
            e.registerLayerDefinition(ShipModel.HAULER, ShipModel::hauler);
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerEntityRenderer(HaldenSub.SUBMARINE.get(), SubmarineRenderer::new);
            e.registerEntityRenderer(HaldenSub.SHUTTLE.get(), c -> new ShipRenderer(c, ShipType.SHUTTLE));
            e.registerEntityRenderer(HaldenSub.HAULER.get(), c -> new ShipRenderer(c, ShipType.HAULER));
        });
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAbove(VanillaGuiLayers.AIR_LEVEL, HaldenSub.id("gauges"), GaugeLayer::render));

        NeoForge.EVENT_BUS.addListener(HaldenSubClient::steer);
        NeoForge.EVENT_BUS.addListener(HaldenSubClient::tick);
        NeoForge.EVENT_BUS.addListener(HaldenSubClient::fog);
        NeoForge.EVENT_BUS.addListener(HaldenSubClient::shake);
        NeoForge.EVENT_BUS.addListener(HaldenSubClient::cameraDistance);
        NeoForge.EVENT_BUS.addListener(HaldenSubClient::keepDry);
        NeoForge.EVENT_BUS.addListener(HaldenSubClient::hideAir);
        NeoForge.EVENT_BUS.addListener(HaldenSubClient::trigger);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, HaldenSubClient::tiltRider);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, true, RenderLivingEvent.Post.class, HaldenSubClient::untiltRider);
    }

    /**
     * Like isDown(), but looks at the keyboard itself: with Alt held, NeoForge hands a press of R only to whoever asked for
     * Alt + R, and the guns did, so boosting on the way down would do nothing.
     */
    private static boolean held(KeyMapping key) {
        if (key.isDown()) return true;
        InputConstants.Key bound = key.getKey();
        return Minecraft.getInstance().screen == null && key.getKeyModifier() == KeyModifier.NONE
                && bound.getType() == InputConstants.Type.KEYSYM && bound != InputConstants.UNKNOWN
                && InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), bound.getValue());
    }

    /** The use button fires too, unless the pilot holds something that has a use of its own. */
    private static boolean useFires(Player pilot) {
        ItemStack main = pilot.getMainHandItem(), off = pilot.getOffhandItem();
        return (main.isEmpty() || main.getItem() instanceof DiggerItem) && !HaldenCraft.isPlate(off) && ShuttleFuel.of(off) == 0;
    }

    static HaldenCraft riding() {
        var player = Minecraft.getInstance().player;
        return player != null && player.getVehicle() instanceof HaldenCraft craft ? craft : null;
    }

    private static SubmarineEntity diving() {
        return riding() instanceof SubmarineEntity sub ? sub : null;
    }

    /** The ship you are flying, if you are the one flying it. */
    private static ShipEntity piloting() {
        return riding() instanceof ShipEntity ship && ship.getControllingPassenger() == Minecraft.getInstance().player ? ship : null;
    }

    private static void steer(MovementInputUpdateEvent event) {
        if (event.getEntity().getVehicle() instanceof HaldenCraft sub && sub.getControllingPassenger() == event.getEntity()) {
            var in = event.getInput();
            sub.setInput(in.up, in.down, in.left, in.right, in.jumping, held(DIVE));
            if (sub instanceof ShipEntity ship) {
                Minecraft mc = Minecraft.getInstance();
                ship.setTriggers(held(BOOST), mc.screen == null && (mc.options.keyAttack.isDown() || mc.options.keyUse.isDown() && useFires(mc.player)));
            }
        }
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        HaldenCraft sub = riding();
        if (sub == null) {
            ticksAboard = 0;
            engine = laser = null;
            toldShip = -1;
            return;
        }
        if (mc.isPaused()) return;
        if (ticksAboard++ == 0) { // face the window when you sit down
            mc.player.setYRot(sub.getYRot());
            mc.player.yRotO = sub.getYRot();
            mc.player.setYHeadRot(sub.getYRot());
            mc.player.setXRot(0F);
        }
        if (engine == null || engine.isStopped() || engine.sub != sub) {
            engine = new EngineSound(sub, false);
            mc.getSoundManager().play(engine);
        }
        if (sub instanceof ShipEntity firing && firing.isFiring() && (laser == null || laser.isStopped() || laser.sub != sub)) {
            laser = new EngineSound(sub, true);
            mc.getSoundManager().play(laser);
        }
        ShipEntity ship = piloting();
        if (ship == null) {
            toldShip = -1;
        } else if (toldShip != ship.getId() || toldFlags != ship.heldControls()) {
            toldShip = ship.getId();
            toldFlags = ship.heldControls();
            PacketDistributor.sendToServer(new ShipControls(toldShip, (byte) toldFlags));
        }
    }

    /** The lamps: water is clearer around a submarine. */
    private static void fog(ViewportEvent.RenderFog event) {
        SubmarineEntity sub = diving();
        if (sub == null || event.getType() != FogType.WATER || event.getMode() == FogRenderer.FogMode.FOG_SKY) return;
        float far = Math.max(event.getFarPlaneDistance(), sub.hullType().sight);
        event.setNearPlaneDistance(Math.min(4F, far * 0.05F));
        event.setFarPlaneDistance(far);
        event.setCanceled(true);
    }

    /** Ships bank into their turns and the view goes along a little. A hull past its rating complains, and you feel it. */
    private static void shake(ViewportEvent.ComputeCameraAngles event) {
        HaldenCraft sub = riding();
        if (sub == null) return;
        if (sub instanceof ShipEntity && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            float bank = Mth.lerp((float) event.getPartialTick(), sub.leanO, sub.lean) * ShipRenderer.INSIDE_BANK;
            event.setRoll(event.getRoll() + bank * Minecraft.getInstance().options.screenEffectScale().get().floatValue());
        }
        double over = sub instanceof SubmarineEntity deep ? deep.getOverDepth() : 0;
        float force = (float) Math.min(1.0, over / 60.0) * 0.7F + (over > 0 ? 0.12F : 0F) + sub.hurtTime * 0.08F;
        if (force <= 0F) return;
        force *= Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        float t = (float) (sub.tickCount + event.getPartialTick());
        event.setRoll(event.getRoll() + Mth.sin(t * 1.7F) * force);
        event.setPitch(event.getPitch() + Mth.sin(t * 2.3F + 1F) * force * 0.5F);
    }

    private static void cameraDistance(CalculateDetachedCameraDistanceEvent event) {
        HaldenCraft craft = riding();
        if (craft != null) event.setDistance(Math.max(event.getDistance(), craft instanceof ShipEntity ship ? ship.shipType() == ShipType.HAULER ? 12F : 9F : 7F));
    }

    private static void keepDry(RenderBlockScreenEffectEvent event) {
        if (event.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.WATER && event.getPlayer().getVehicle() instanceof HaldenCraft) {
            event.setCanceled(true);
        }
    }

    private static void hideAir(RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.AIR_LEVEL) || riding() == null) return;
        var player = Minecraft.getInstance().player;
        if (player.getAirSupply() >= player.getMaxAirSupply()) event.setCanceled(true);
    }

    /** The pilot's attack button belongs to the laser, and so does the use button when it fires. */
    private static void trigger(InputEvent.InteractionKeyMappingTriggered event) {
        ShipEntity ship = piloting();
        if (ship != null && (event.isAttack() || event.isUseItem() && ship.getFuel() > 0 && useFires(Minecraft.getInstance().player))) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    private static ShipEntity seenFromOutside(LivingEntity rider) {
        Minecraft mc = Minecraft.getInstance();
        return rider.getVehicle() instanceof ShipEntity ship && !(rider == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) ? ship : null;
    }

    @SuppressWarnings("rawtypes")
    private static void tiltRider(RenderLivingEvent.Pre event) {
        ShipEntity ship = seenFromOutside(event.getEntity());
        if (ship == null) return;
        event.getPoseStack().pushPose();
        ShipRenderer.tiltRider(event.getPoseStack(), event.getEntity(), ship, event.getPartialTick());
    }

    @SuppressWarnings("rawtypes")
    private static void untiltRider(RenderLivingEvent.Post event) {
        if (seenFromOutside(event.getEntity()) != null) event.getPoseStack().popPose();
    }
}
