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

        // Continuous, smooth curves (no sudden speed changes between phases):
        // rise out of the corner with a small overshoot, bob gently, then accelerate
        // up and out through the top-left corner of the screen.
        float rise = easeOutBack(MathHelper.clamp(p / 0.24F, 0.0F, 1.0F));
        float hoverQ = MathHelper.clamp((p - 0.24F) / 0.28F, 0.0F, 1.0F);
        float flyQ = MathHelper.clamp((p - 0.52F) / 0.48F, 0.0F, 1.0F);
        float fly = flyQ * flyQ * flyQ;           // starts at zero speed, then speeds up

        float startY = -halfH - half * 1.6F;
        float bob = 0.035F * d * (1.0F - MathHelper.cos(hoverQ * (float) Math.PI * 2.0F)) * 0.5F;
        float topY = halfH + half * 2.0F;         // fully off the top edge

        float y = MathHelper.lerp(rise, startY, restY) + bob + fly * (topY - restY);
        float x = restX - fly * half * 0.9F;      // drifts toward the left edge as it leaves
        float depthMul = 1.0F + fly * 0.6F;       // slight recede, keeps most of its size
        float scale = MathHelper.lerp(MathHelper.clamp(rise, 0.0F, 1.2F), 0.55F, 1.0F);

        // spin: fast burst on entry, slow drift while hovering, speeds up when flying off
        float entry = 1.0F - (float) Math.pow(1.0F - MathHelper.clamp(p / 0.32F, 0.0F, 1.0F), 3);
        float spin = 540.0F * entry + 40.0F * p + 600.0F * fly;
        // lean into the motion: tilt left as it rises, small wobble while hovering
        float tilt = 8.0F * (1.0F - rise) * (rise > 0 ? 1 : 0)
                + 4.0F * MathHelper.sin(hoverQ * (float) Math.PI * 2.0F)
                + 14.0F * MathHelper.sin(flyQ * (float) Math.PI * 0.5F);
        float pitch = -10.0F * fly;

        matrices.push();
        // multiplying x, y and z together keeps the screen position but moves it further away
        matrices.translate(x * depthMul, y * depthMul, -d * depthMul);
        matrices.scale(0.8F * scale, 0.8F * scale, 0.8F * scale);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(tilt));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
        this.client.gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_3D);
        ItemRenderState state = new ItemRenderState();
        this.client.getItemModelManager().clearAndUpdate(state, this.floatingItem, ItemDisplayContext.FIXED, this.client.world, null, 0);
        state.render(matrices, queue, 15728880, OverlayTexture.DEFAULT_UV, 0);
        matrices.pop();
    }

    private static float easeOutBack(float t) {
        float c1 = 1.4F, c3 = c1 + 1.0F;
        float u = t - 1.0F;
        return 1.0F + c3 * u * u * u + c1 * u * u;
    }
}
