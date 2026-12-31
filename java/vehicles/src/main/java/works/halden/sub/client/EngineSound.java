package works.halden.sub.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import works.halden.sub.HaldenSub;
import works.halden.sub.HaldenCraft;
import works.halden.sub.ShipEntity;

/** The hum of the motor, or of the laser, for the people inside. */
final class EngineSound extends AbstractTickableSoundInstance {
    final HaldenCraft sub;
    private final boolean laser;

    EngineSound(HaldenCraft sub, boolean laser) {
        super(laser ? HaldenSub.S_LASER.get() : sub instanceof ShipEntity ? HaldenSub.S_THRUSTER.get() : HaldenSub.S_ENGINE.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.sub = sub;
        this.laser = laser;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.x = sub.getX();
        this.y = sub.getY();
        this.z = sub.getZ();
    }

    @Override
    public void tick() {
        if (sub.isRemoved() || HaldenSubClient.riding() != sub) {
            stop();
            return;
        }
        x = sub.getX();
        y = sub.getY();
        z = sub.getZ();
        if (laser) {
            if (!((ShipEntity) sub).isFiring()) stop();
            volume = 0.45F;
            return;
        }
        float speed = sub instanceof ShipEntity ship ? Math.min(1.7F, ship.thrust) : (float) Math.min(1.0, GaugeLayer.speed(sub) / 0.4);
        volume += (0.12F + speed * 0.33F - volume) * 0.1F;
        pitch += (0.75F + speed * 0.55F - pitch) * 0.1F;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
