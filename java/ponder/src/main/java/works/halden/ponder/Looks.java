package works.halden.ponder;

import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;

/** What a block entity in a scene says about its own look. See PonderLevelMixin */
public final class Looks {
    private Looks() { }
    /** Start of the class names of the mods this is for: AE2, Applied Mekanistics, Mekanism. Create's own scenes stay as they are */
    private static final String[] WHOSE = {"appeng.", "me.ramidzkh.", "mekanism."};

    public static ModelData of(PonderLevel level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return ModelData.EMPTY;
        String who = be.getClass().getName();
        for (String w : WHOSE) if (who.startsWith(w)) {
            try { return be.getModelData(); }
            catch (RuntimeException | LinkageError x) { HaldenPonder.LOG.error("{} at {} could not say what it looks like", who, pos, x); return ModelData.EMPTY; }
        }
        return ModelData.EMPTY;
    }
}
