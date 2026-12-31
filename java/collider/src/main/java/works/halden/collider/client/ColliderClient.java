package works.halden.collider.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import works.halden.collider.ControllerBlockEntity;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import works.halden.collider.HaldenCollider;
import works.halden.collider.Kind;
import works.halden.collider.PartItem;
import works.halden.collider.RingBlock;

/** Everything that only exists on a client. Never loaded by a dedicated server. */
@Mod(value = HaldenCollider.ID, dist = Dist.CLIENT)
public final class ColliderClient {
    public ColliderClient(IEventBus modBus) {
        ControllerBlockEntity.clientTicker = DeskClient::tick;
        ControllerBlockEntity.clientGone = RingGeometry::hide;
        NeoForge.EVENT_BUS.addListener(RingGeometry::add);
        NeoForge.EVENT_BUS.addListener(RingRenderer::world);
        NeoForge.EVENT_BUS.addListener((LevelEvent.Unload e) -> {
            if (e.getLevel().isClientSide()) RingGeometry.forget();
        });
        // no box round a single invisible block
        NeoForge.EVENT_BUS.addListener((RenderHighlightEvent.Block e) -> {
            if (e.getCamera().getEntity().level().getBlockState(e.getTarget().getBlockPos()).getBlock() instanceof RingBlock) e.setCanceled(true);
        });
        modBus.addListener((RegisterClientExtensionsEvent e) -> {
            IClientItemExtensions look = new IClientItemExtensions() {
                private PartItemRenderer renderer;

                @Override
                public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    return renderer == null ? renderer = new PartItemRenderer() : renderer;
                }
            };
            for (Kind k : Kind.values()) if (HaldenCollider.part(k).asItem() instanceof PartItem p) e.registerItem(look, p);
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(HaldenCollider.CONTROLLER_BE.get(), RingRenderer::new);
        });
        modBus.addListener((RegisterMenuScreensEvent e) -> {
            e.register(HaldenCollider.CONTROLLER_MENU.get(), ControllerScreen::new);
            e.register(HaldenCollider.PART_MENU.get(), PartScreen::new);
        });
    }
}
