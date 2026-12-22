package turt1s.pvptweaks.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.pvptweaks.shield.ShieldBreakRing;

import java.util.List;

/** A shield disabled by an axe plays "item.shield.break" at the holder: show the ring there. */
@Mixin(ClientPacketListener.class)
public class ShieldSoundMixin {
    @Inject(method = "handleSoundEvent", at = @At("TAIL"))
    private void pvptweaks$shieldBreakRing(ClientboundSoundPacket packet, CallbackInfo ci) {
        if (!packet.getSound().value().location().equals(SoundEvents.SHIELD_BREAK.value().location())) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 at = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        List<LivingEntity> near = mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(1.5), e -> true);
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : near) {
            double d = e.position().distanceToSqr(at);
            if (d < bestD) { bestD = d; best = e; }
        }
        if (best != null) ShieldBreakRing.spawnFor(best);
        else ShieldBreakRing.spawnAt(at.add(0.0, 1.0, 0.0), 1.0f);
    }
}
