package turt1s.pvptweaks.mixin;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.pvptweaks.totem.TotemPop;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // Called by the client only when *your own* totem (or other death-protection item) pops.
    @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
    private void pvptweaks$totemPop(ItemStack stack, CallbackInfo ci) {
        if (TotemPop.onPop(stack)) ci.cancel();
    }
}
