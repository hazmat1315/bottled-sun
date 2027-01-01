package works.halden.sub.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import works.halden.sub.DryHull;

/** And they do not see the sea as if they had their head in it. */
@Mixin(Camera.class)
public abstract class CameraDryMixin {
    @Shadow private Entity entity;

    @Shadow public abstract boolean isDetached();

    @Inject(method = "getFluidInCamera", at = @At("HEAD"), cancellable = true)
    private void haldensub$dryView(CallbackInfoReturnable<FogType> cir) {
        if (entity != null && !isDetached() && DryHull.dry(entity)) cir.setReturnValue(FogType.NONE);
    }
}
