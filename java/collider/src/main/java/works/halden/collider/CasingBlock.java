package works.halden.collider;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;

/** The outside of the ring, block by block. There is no item for it: it comes and goes with the pieces. */
public final class CasingBlock extends RingBlock {
    public CasingBlock(Properties properties) {
        super(properties, null);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(CasingBlock::new);
    }
}
