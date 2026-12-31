package works.halden.ponder.mixin;

import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import works.halden.ponder.Looks;

/**
 * Ponder draws a block without asking its block entity what it looks like, so everything whose look is worked out at run time comes out invisible:
 * cables, buses, the cells in a drive. This answers the question for the mods in {@link Looks}, and for nobody else.
 */
@Mixin(PonderLevel.class)
public abstract class PonderLevelMixin {
    public ModelData getModelData(BlockPos pos) { return Looks.of((PonderLevel) (Object) this, pos); }
}
