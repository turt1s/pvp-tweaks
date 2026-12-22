package turt1s.pvptweaks.mixin;

import net.minecraft.client.renderer.state.QuadParticleRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import turt1s.pvptweaks.particle.ParticleLights;

/** Particle menu: the second int is the packed lightmap value. */
@Mixin(QuadParticleRenderState.class)
public class QuadParticleRenderStateMixin {
    @ModifyVariable(method = "add", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int pvptweaks$mark(int light) {
        return ParticleLights.encode(light);
    }
}
