package turt1s.pvptweaks.compat;

import net.masuno.particles.WindParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.pvptweaks.TweaksConfig;

/**
 * MasEffects wind charge wave: its petal animation plays over the first half of
 * its life, then the last frame used to hang around. Fade it out as the
 * animation finishes and remove it when the animation ends.
 */
@Mixin(WindParticle.class)
public abstract class WindWaveFadeMixin extends SingleQuadParticle {
    @Unique private float pvptweaks$startAlpha = -1.0f;

    protected WindWaveFadeMixin(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void pvptweaks$fade(CallbackInfo ci) {
        if (!TweaksConfig.windWaveFade) return;
        if (pvptweaks$startAlpha < 0.0f) pvptweaks$startAlpha = this.alpha > 0.01f ? this.alpha : 1.0f;
        // the petal animation plays over the first half of the life
        int animEnd = Math.max(1, this.lifetime / 2);
        float t = Math.min(1.0f, (float) this.age / animEnd);
        float k = Math.max(0.0f, (t - 0.35f) / 0.65f);
        this.alpha = pvptweaks$startAlpha * (1.0f - k * k * (3.0f - 2.0f * k));
        if (this.age >= animEnd) this.remove();
    }
}
