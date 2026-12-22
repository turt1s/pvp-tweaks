package turt1s.pvptweaks.mixin;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import turt1s.pvptweaks.particle.ParticleLights;

/** Particle menu: remember each particle's type. */
@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "makeParticle", at = @At("RETURN"))
    private void pvptweaks$tag(ParticleOptions options, double x, double y, double z, double xd, double yd, double zd,
                               CallbackInfoReturnable<Particle> cir) {
        if (cir.getReturnValue() instanceof SingleQuadParticle quad) ParticleLights.tag(quad, options.getType());
    }
}
