package turt1s.pvptweaks.mixin;

import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import turt1s.pvptweaks.particle.ParticleEntry;
import turt1s.pvptweaks.particle.ParticleTag;

@Mixin(SingleQuadParticle.class)
public abstract class SingleQuadParticleMixin implements ParticleTag {
    @Shadow protected float rCol;
    @Shadow protected float gCol;
    @Shadow protected float bCol;
    @Unique private ParticleEntry pvptweaks$entry;

    @Override public void pvptweaks$setEntry(ParticleEntry entry) { pvptweaks$entry = entry; }

    @Override public ParticleEntry pvptweaks$getEntry() { return pvptweaks$entry; }

    @Override public int pvptweaks$getColor() { return ARGB.colorFromFloat(1.0f, rCol, gCol, bCol) & 0xFFFFFF; }
}
