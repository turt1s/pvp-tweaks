package com.turt1s.mhbshadowfix.mixin;

import net.irisshaders.iris.api.v0.IrisApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * MobHealthBar draws straight into Minecraft's main buffer instead of the
 * entity submit queue. When Iris renders its shadow pass, entities are
 * rendered a second time from the sun's point of view, and the bar gets
 * drawn with that shadow camera's matrices, leaving a stray copy floating
 * somewhere in the world. Skip the bar while the shadow pass is running.
 */
@Pseudo
@Mixin(targets = "yourdailymodder.mobhealthbar.ForgeRegistryEvents", remap = false)
public abstract class HpBarShadowPassMixin {
    @Inject(method = "renderHpBar", at = @At("HEAD"), cancellable = true, remap = false)
    private static void mhbshadowfix$skipInShadowPass(CallbackInfo ci) {
        if (IrisApi.getInstance().isRenderingShadowPass()) {
            ci.cancel();
        }
    }
}
