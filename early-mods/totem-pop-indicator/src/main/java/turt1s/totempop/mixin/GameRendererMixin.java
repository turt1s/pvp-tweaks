package turt1s.totempop.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.totempop.TotemPop;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // Called by the client only when *your own* totem (or other death-protection item) pops.
    @Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true)
    private void totempop$redirect(ItemStack stack, CallbackInfo ci) {
        if (TotemPop.onPop(stack)) ci.cancel();
    }
}
