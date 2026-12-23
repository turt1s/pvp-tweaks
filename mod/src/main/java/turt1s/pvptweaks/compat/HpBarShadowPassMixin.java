package turt1s.pvptweaks.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.pvptweaks.ShaderCompat;

/**
 * MobHealthBar draws straight into Minecraft's main buffer, so Iris's shadow pass draws a
 * stray copy of the bars with the shadow camera's matrices. Skip the bar during that pass.
 * Does nothing if MobHealthBar or Iris isn't installed.
 */
@Pseudo
@Mixin(targets = "yourdailymodder.mobhealthbar.ForgeRegistryEvents", remap = false)
public abstract class HpBarShadowPassMixin {
    @Inject(method = "renderHpBar", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void pvptweaks$skipInShadowPass(CallbackInfo ci) {
        if (ShaderCompat.skipHealthBar()) ci.cancel();
    }
}
