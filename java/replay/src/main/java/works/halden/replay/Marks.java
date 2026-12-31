package works.halden.replay;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * How far the story has got. stage: chapter Cores and later chapters, 0 to 13. orders: factory orders filled.
 * swarm: Dyson swarm steps, 5 is finished. suns: one bit for each dead sun that burns again.
 * landmark: where the Bottle stands, if it does.
 */
public record Marks(int stage, int orders, int swarm, int suns, boolean landmark, int x, int z) implements CustomPacketPayload {
    public static final Type<Marks> TYPE = new Type<>(HaldenReplay.id("marks"));
    public static final Marks NONE = new Marks(0, 0, 0, 0, false, 0, 0);
    public static final StreamCodec<RegistryFriendlyByteBuf, Marks> CODEC = StreamCodec.of((b, m) -> {
        b.writeVarInt(m.stage);
        b.writeVarInt(m.orders);
        b.writeVarInt(m.swarm);
        b.writeVarInt(m.suns);
        b.writeBoolean(m.landmark);
        b.writeInt(m.x);
        b.writeInt(m.z);
    }, b -> new Marks(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readInt(), b.readInt()));

    @Override
    public Type<Marks> type() {
        return TYPE;
    }
}
