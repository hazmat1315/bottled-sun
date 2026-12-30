package works.halden.collider.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import works.halden.collider.ControllerBlockEntity;
import works.halden.collider.HaldenCollider;

/** Everything that only exists on a client. Never loaded by a dedicated server. */
@Mod(value = HaldenCollider.ID, dist = Dist.CLIENT)
public final class ColliderClient {
    public ColliderClient(IEventBus modBus) {
        ControllerBlockEntity.clientTicker = DeskClient::tick;
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(HaldenCollider.CONTROLLER_BE.get(), RingRenderer::new);
            e.registerBlockEntityRenderer(HaldenCollider.DETECTOR_BE.get(), HallRenderer::new);
        });
        modBus.addListener((RegisterMenuScreensEvent e) -> {
            e.register(HaldenCollider.CONTROLLER_MENU.get(), ControllerScreen::new);
            e.register(HaldenCollider.PART_MENU.get(), PartScreen::new);
        });
    }
}
