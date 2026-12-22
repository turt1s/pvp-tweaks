package turt1s.pvptweaks.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.pvptweaks.shield.ShieldBreakRing;

/** A shield that runs out of durability: the client runs breakItem from the entity event. */
@Mixin(LivingEntity.class)
public class ShieldBreakItemMixin {
    @Inject(method = "breakItem", at = @At("HEAD"))
    private void pvptweaks$shieldBroken(ItemStack stack, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.level().isClientSide() || stack.isEmpty()) return;
        if (stack.has(DataComponents.BLOCKS_ATTACKS)) ShieldBreakRing.spawnFor(self);
    }
}
