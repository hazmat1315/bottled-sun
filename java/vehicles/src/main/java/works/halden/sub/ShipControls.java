package works.halden.sub;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent by a pilot when the controls change. The server needs them for fuel, for the laser and for everybody else's view. */
public record ShipControls(int ship, byte flags) implements CustomPacketPayload {
    public static final int FORWARD = 1, BACK = 2, LEFT = 4, RIGHT = 8, UP = 16, DOWN = 32, BOOST = 64, FIRE = 128;

    public static final Type<ShipControls> TYPE = new Type<>(HaldenSub.id("ship_controls"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShipControls> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ShipControls::ship, ByteBufCodecs.BYTE, ShipControls::flags, ShipControls::new);

    @Override
    public Type<ShipControls> type() {
        return TYPE;
    }

    static void handle(ShipControls message, IPayloadContext context) {
        if (context.player().getVehicle() instanceof ShipEntity ship && ship.getId() == message.ship && ship.getControllingPassenger() == context.player()) {
            ship.setFlags(message.flags & 255);
        }
    }
}
