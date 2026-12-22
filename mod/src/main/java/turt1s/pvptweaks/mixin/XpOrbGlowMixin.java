package turt1s.pvptweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.ExperienceOrbRenderer;
import net.minecraft.client.renderer.entity.state.ExperienceOrbRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import turt1s.pvptweaks.ShaderCompat;
import turt1s.pvptweaks.TweaksConfig;
import turt1s.pvptweaks.XpOrbSeed;

/**
 * Tells the patched Photon (r31+) about each XP orb through its vertex colour,
 * only while a shader pack is on (vanilla rendering is untouched):
 *  blue  128..255 = glow amount (none for the first 1.5 s, then fades in)
 *  red   = this orb's place in the colour loop (r32+), green = its loop speed
 *  alpha = 131 instead of 128, so nothing else is mistaken for an orb (r34+)
 * Vanilla blue never goes above ~51, so the shader can tell it apart.
 */
@Mixin(ExperienceOrbRenderer.class)
public class XpOrbGlowMixin {
    @Unique private static boolean pvptweaks$active = false;
    @Unique private static float pvptweaks$glow = 1.0f;
    @Unique private static int pvptweaks$phase = 0;
    @Unique private static int pvptweaks$speed = 128;

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/ExperienceOrb;Lnet/minecraft/client/renderer/entity/state/ExperienceOrbRenderState;F)V", at = @At("TAIL"))
    private void pvptweaks$seed(ExperienceOrb orb, ExperienceOrbRenderState state, float partialTick, CallbackInfo ci) {
        ((XpOrbSeed) state).pvptweaks$setSeed(orb.getUUID().hashCode());
    }

    // the geometry lambda in submit(); runs right before the four vertex() calls
    @Inject(method = "method_72982", at = @At("HEAD"), remap = false)
    private static void pvptweaks$readAge(int a, int b, float c, float d, ExperienceOrbRenderState state, float e, float f,
                                          PoseStack.Pose pose, VertexConsumer consumer, CallbackInfo ci) {
        pvptweaks$active = (TweaksConfig.xpGlowDelay || TweaksConfig.xpGlowDesync) && ShaderCompat.shadersOn();
        if (!pvptweaks$active) return;
        if (TweaksConfig.xpGlowDelay) {
            float t = Mth.clamp((state.ageInTicks - 30.0f) / 30.0f, 0.0f, 1.0f);
            pvptweaks$glow = t * t * (3.0f - 2.0f * t);
        } else {
            pvptweaks$glow = 1.0f;
        }
        if (TweaksConfig.xpGlowDesync) {
            int h = ((XpOrbSeed) state).pvptweaks$getSeed() * 0x9E3779B1;
            pvptweaks$phase = (h >>> 24) & 255;
            pvptweaks$speed = (h >>> 16) & 255;
        } else {
            pvptweaks$phase = 0;
            pvptweaks$speed = 128;
        }
    }

    @ModifyArgs(method = "vertex", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(IIII)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static void pvptweaks$encode(Args args) {
        if (!pvptweaks$active) return;
        args.set(0, pvptweaks$phase);
        args.set(1, pvptweaks$speed);
        args.set(2, 128 + Math.round(pvptweaks$glow * 127.0f));
        args.set(3, 131); // exact marker (vanilla alpha is 128), patched Photon r34+
    }
}
