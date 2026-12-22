package turt1s.pvptweaks.particle;

/** Added to every quad particle: which menu entry it belongs to. */
public interface ParticleTag {
    void pvptweaks$setEntry(ParticleEntry entry);

    ParticleEntry pvptweaks$getEntry();

    /** Current colour as 0xRRGGBB. */
    int pvptweaks$getColor();
}
