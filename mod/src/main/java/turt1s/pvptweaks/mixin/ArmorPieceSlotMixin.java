package turt1s.pvptweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.pvptweaks.ArmorSlotMarker;

/** Remembers which armor piece is being submitted (for the trim marker). */
@Mixin(HumanoidArmorLayer.class)
public class ArmorPieceSlotMixin {
    @Inject(method = "renderArmorPiece", at = @At("HEAD"))
    private void pvptweaks$slotStart(PoseStack pose, SubmitNodeCollector collector, ItemStack stack, EquipmentSlot slot,
                                     int light, HumanoidRenderState state, CallbackInfo ci) {
        ArmorSlotMarker.current = slot;
    }

    @Inject(method = "renderArmorPiece", at = @At("RETURN"))
    private void pvptweaks$slotEnd(PoseStack pose, SubmitNodeCollector collector, ItemStack stack, EquipmentSlot slot,
                                   int light, HumanoidRenderState state, CallbackInfo ci) {
        ArmorSlotMarker.current = null;
    }
}
