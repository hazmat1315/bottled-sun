package works.halden.sub.mixin;

import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import works.halden.sub.SableGuard;

/**
 * A shell that destroys a whole craft can still ask it how fast it was going, and Sable answers by crashing the game.
 * Something that no longer exists is standing still, so say that instead.
 */
@Pseudo
@Mixin(targets = "dev.ryanhcode.sable.physics.impl.rapier.RapierPhysicsPipeline", remap = false)
public abstract class RapierPipelineMixin {
    @Inject(method = {"getLinearVelocity", "getAngularVelocity"}, at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void haldensub$goneIsStill(@Coerce Object body, Vector3d dest, CallbackInfoReturnable<Vector3d> cir) {
        if (SableGuard.gone(body)) cir.setReturnValue(dest.zero());
    }
}
