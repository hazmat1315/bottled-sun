package works.halden.sub.mixin;

import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import works.halden.sub.DryHull;

import java.util.Set;

/** People inside a sealed hull are not in the water it is in. See DryHull. */
@Mixin(Entity.class)
public abstract class EntityDryMixin {
    @Shadow protected boolean wasTouchingWater;
    @Shadow protected boolean wasEyeInWater;
    @Shadow protected Object2DoubleMap<TagKey<Fluid>> fluidHeight;
    @Shadow protected Object2DoubleMap<FluidType> forgeFluidTypeHeight;
    @Shadow private FluidType forgeFluidTypeOnEyes;
    @Shadow @Final private Set<TagKey<Fluid>> fluidOnEyes;
    @Unique private boolean haldensub$dry;

    @Inject(method = "updateInWaterStateAndDoFluidPushing", at = @At("HEAD"), cancellable = true)
    private void haldensub$dryHull(CallbackInfoReturnable<Boolean> cir) {
        haldensub$dry = DryHull.dry((Entity) (Object) this);
        if (!haldensub$dry) return;
        fluidHeight.clear();
        forgeFluidTypeHeight.clear();
        wasTouchingWater = false;
        cir.setReturnValue(false);
    }

    @Inject(method = "updateFluidOnEyes", at = @At("HEAD"), cancellable = true)
    private void haldensub$dryEyes(CallbackInfo ci) {
        if (!haldensub$dry) return;
        wasEyeInWater = false;
        fluidOnEyes.clear();
        forgeFluidTypeOnEyes = NeoForgeMod.EMPTY_TYPE.value();
        ci.cancel();
    }
}
