package works.halden.ponder;

import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client only. A server that has this jar loads nothing from it. */
@Mod(value = HaldenPonder.ID, dist = Dist.CLIENT)
public final class HaldenPonder {
    public static final String ID = "haldenponder";
    static final Logger LOG = LoggerFactory.getLogger("Halden Works Ponders");

    public HaldenPonder(IEventBus bus) {
        // Ponder reads its plugins at load complete, which is after this
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> { PonderIndex.addPlugin(new Plugin()); PonderIndex.addPlugin(new OtherMods()); PonderIndex.addPlugin(new MekPlugin()); }));
    }
}
