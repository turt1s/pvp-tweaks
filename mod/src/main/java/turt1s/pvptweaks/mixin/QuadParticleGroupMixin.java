package turt1s.pvptweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.ParticleGroupRenderState;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import turt1s.pvptweaks.particle.ParticleLights;

/** Particle menu: note which particle is being drawn, so QuadParticleRenderStateMixin can mark its quads. */
@Mixin(QuadParticleGroup.class)
public class QuadParticleGroupMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void pvptweaks$frame(Frustum frustum, Camera camera, float partialTick, CallbackInfoReturnable<ParticleGroupRenderState> cir) {
        ParticleLights.beginFrame();
    }

    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/particle/SingleQuadParticle;extract(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lnet/minecraft/client/Camera;F)V"))
    private void pvptweaks$particle(SingleQuadParticle particle, QuadParticleRenderState state, Camera camera, float partialTick, Operation<Void> original) {
        ParticleLights.beginParticle(particle);
        try {
            original.call(particle, state, camera, partialTick);
        } finally {
            ParticleLights.endParticle();
        }
    }
}
