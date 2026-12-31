package works.halden.collider.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import works.halden.collider.ControllerBlockEntity;
import works.halden.collider.HaldenCollider;

/** The hum of the ring. It comes from whichever bit of tube is nearest, and climbs as the beam does. */
final class HumSound extends AbstractTickableSoundInstance {
    static final int EARSHOT = 18;
    private final ControllerBlockEntity desk;
    private final DeskClient state;
    private int age;

    HumSound(ControllerBlockEntity desk, DeskClient state) {
        super(HaldenCollider.S_HUM.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.desk = desk;
        this.state = state;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.pitch = 0.5F;
        follow();
    }

    private void follow() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        BlockPos best = desk.getBlockPos();
        double d = Double.MAX_VALUE;
        for (BlockPos p : state.path(desk)) {
            double e = p.distToCenterSqr(mc.player.position());
            if (e < d) {
                d = e;
                best = p;
            }
        }
        x = best.getX() + 0.5;
        y = best.getY() + 0.5;
        z = best.getZ() + 0.5;
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (desk.isRemoved() || mc.player == null || state.glow < 0.02F && volume < 0.03F || !state.box(desk).inflate(EARSHOT + 6).contains(mc.player.position())) {
            stop();
            return;
        }
        if (age++ % 6 == 0) follow();
        volume += (0.08F + 0.42F * state.glow - volume) * 0.1F;
        if (state.glow < 0.03F) volume *= 0.9F;
        float want = 0.5F + 0.75F * state.glow + 0.25F * Mth.clamp(desk.beam / 200F, 0, 1);
        pitch += (want - pitch) * 0.08F;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
