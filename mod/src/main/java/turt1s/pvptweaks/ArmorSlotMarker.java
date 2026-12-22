package turt1s.pvptweaks;

import net.minecraft.world.entity.EquipmentSlot;

/**
 * Tells the patched Photon (r33+) which armor piece a trim layer belongs to,
 * so trim glow and light can be switched per piece. The trim layer's vertex
 * colour becomes (255, 255, 250 + piece); vanilla draws it white, so the
 * change is invisible and only happens while a shader pack is on.
 */
public final class ArmorSlotMarker {
    public static EquipmentSlot current = null;

    private ArmorSlotMarker() {}

    public static int trimColor(int original) {
        if (current == null || original != -1 || !ShaderCompat.shadersOn()) return original;
        int piece = switch (current) {
            case HEAD -> 0;
            case CHEST -> 1;
            case LEGS -> 2;
            case FEET -> 3;
            default -> -1;
        };
        if (piece < 0) return original;
        return 0xFFFFFF00 | (250 + piece);
    }
}
