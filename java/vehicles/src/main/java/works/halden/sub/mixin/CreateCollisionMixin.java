package works.halden.sub.mixin;

import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create 6.0.10 works out which way to push you off a moving machine. If you are dead centre in one of its blocks there
 * is no answer, and it crashes the server, every tick, for as long as the machine is there (Create issue 10218).
 * No answer now means up, by nothing at all, which is enough to make the next tick have one.
 */
@Pseudo
@Mixin(targets = "com.simibubi.create.foundation.collision.ContinuousOBBCollider$ContinuousSeparationManifold", remap = false)
public abstract class CreateCollisionMixin {
    @Shadow(remap = false) Vec3 axis;
    @Shadow(remap = false) double separation;

    @Inject(method = "getTimeOfImpact", at = @At("HEAD"), remap = false, require = 0)
    private void haldensub$thereIsAlwaysUp(CallbackInfoReturnable<Double> cir) {
        if (axis == null) { axis = new Vec3(0, 1, 0); separation = 0; }
    }
}
