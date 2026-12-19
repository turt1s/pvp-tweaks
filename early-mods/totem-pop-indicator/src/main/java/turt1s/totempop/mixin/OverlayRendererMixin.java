package turt1s.totempop.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.totempop.TotemPop;

/**
 * Style 4 "Corner Fly": the same full-size 3D totem as vanilla, but it rises up
 * from the bottom-left corner, hovers for a moment, then flies away into the distance.
 */
@Mixin(InGameOverlayRenderer.class)
public abstract class OverlayRendererMixin {
    @Shadow @Final private MinecraftClient client;
    @Shadow private ItemStack floatingItem;
    @Shadow private int floatingItemTimer;

    // The 3D HUD overlay uses a fixed 70 degree vertical FOV.
    private static final float TAN_HALF_FOV = (float) Math.tan(Math.toRadians(35.0));
    private static final float ITEM_SIZE = 0.8F; // vanilla scales the item to 0.8 blocks

    @Inject(method = "renderFloatingItem", at = @At("HEAD"), cancellable = true)
    private void totempop$cornerFly(MatrixStack matrices, float tickProgress, OrderedRenderCommandQueue queue, CallbackInfo ci) {
        if (TotemPop.style != TotemPop.STYLE_CORNER_FLY) return;
        ci.cancel();
        if (this.floatingItem == null || this.floatingItemTimer <= 0) return;

        float p = MathHelper.clamp((40 - this.floatingItemTimer + tickProgress) / 40.0F, 0.0F, 1.0F);
        float aspect = (float) this.client.getWindow().getFramebufferWidth() / this.client.getWindow().getFramebufferHeight();

        // depth that makes the totem take up `size` of the screen height
        float d = ITEM_SIZE / (2.0F * TAN_HALF_FOV * TotemPop.flySize);
        float halfH = TAN_HALF_FOV * d, halfW = halfH * aspect;
        float half = ITEM_SIZE * 0.5F;
        float restX = -halfW + half * 1.1F + 0.02F * d + TotemPop.offsetX * 0.01F * halfH;
        float restY = -halfH + half * 1.1F + 0.02F * d + TotemPop.offsetY * 0.01F * halfH;

        float x = restX, y = restY, depthMul = 1.0F, scale = 1.0F, spin, tilt = 0.0F;
        if (p < 0.2F) {                       // rise up out of the corner
            float q = p / 0.2F;
            float e = 1.0F - (1.0F - q) * (1.0F - q) * (1.0F - q);
            y = MathHelper.lerp(e, -halfH - half * 1.5F, restY);
            scale = 0.7F + 0.3F * e + 0.12F * MathHelper.sin(q * (float) Math.PI);
            spin = 360.0F * e;
        } else if (p < 0.55F) {               // hover
            float q = (p - 0.2F) / 0.35F;
            y = restY + 0.04F * d * MathHelper.sin(q * (float) Math.PI * 2.0F);
            spin = 360.0F + 20.0F * MathHelper.sin(q * (float) Math.PI * 2.0F);
            tilt = 6.0F * MathHelper.sin(q * (float) Math.PI * 3.0F);
        } else {                              // fly away up and into the distance
            float q = (p - 0.55F) / 0.45F;
            float e = q * q;
            x = restX + e * halfW * 0.7F;
            y = restY + e * halfH * 1.9F;
            depthMul = 1.0F + e * 7.0F;
            spin = 360.0F + 900.0F * e;
            tilt = -15.0F * e;
        }

        matrices.push();
        // multiplying x, y and z together keeps the screen position but moves it further away
        matrices.translate(x * depthMul, y * depthMul, -d * depthMul);
        matrices.scale(0.8F * scale, 0.8F * scale, 0.8F * scale);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(tilt));
        this.client.gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_3D);
        ItemRenderState state = new ItemRenderState();
        this.client.getItemModelManager().clearAndUpdate(state, this.floatingItem, ItemDisplayContext.FIXED, this.client.world, null, 0);
        state.render(matrices, queue, 15728880, OverlayTexture.DEFAULT_UV, 0);
        matrices.pop();
    }
}
