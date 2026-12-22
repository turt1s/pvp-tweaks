package turt1s.pvptweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.pvptweaks.totem.TotemPop;

/**
 * Totem style 4 "Corner Fly": the same full-size 3D totem as vanilla, but it rises up
 * from the bottom-left corner, hovers for a moment, then flies out the top-left corner.
 */
@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private ItemStack itemActivationItem;
    @Shadow private int itemActivationTicks;

    private static final float TAN_HALF_FOV = (float) Math.tan(Math.toRadians(35.0));
    private static final float ITEM_SIZE = 0.8F;

    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void pvptweaks$cornerFly(PoseStack matrices, float tickProgress, SubmitNodeCollector queue, CallbackInfo ci) {
        if (TotemPop.style != TotemPop.STYLE_CORNER_FLY) return;
        ci.cancel();
        if (this.itemActivationItem == null || this.itemActivationTicks <= 0) return;

        float p = Mth.clamp((40 - this.itemActivationTicks + tickProgress) / 40.0F, 0.0F, 1.0F);
        float aspect = (float) this.minecraft.getWindow().getWidth() / this.minecraft.getWindow().getHeight();

        float d = ITEM_SIZE / (2.0F * TAN_HALF_FOV * TotemPop.flySize);
        float halfH = TAN_HALF_FOV * d, halfW = halfH * aspect;
        float half = ITEM_SIZE * 0.5F;
        float restX = -halfW + half * 1.1F + 0.02F * d + TotemPop.offsetX * 0.01F * halfH;
        float restY = -halfH + half * 1.1F + 0.02F * d + TotemPop.offsetY * 0.01F * halfH;

        float rise = easeOutBack(Mth.clamp(p / 0.24F, 0.0F, 1.0F));
        float hoverQ = Mth.clamp((p - 0.24F) / 0.28F, 0.0F, 1.0F);
        float flyQ = Mth.clamp((p - 0.52F) / 0.48F, 0.0F, 1.0F);
        float fly = flyQ * flyQ * flyQ;

        float startY = -halfH - half * 1.6F;
        float bob = 0.035F * d * (1.0F - Mth.cos(hoverQ * (float) Math.PI * 2.0F)) * 0.5F;
        float topY = halfH + half * 2.0F;

        float y = Mth.lerp(rise, startY, restY) + bob + fly * (topY - restY);
        float x = restX - fly * half * 0.9F;
        float depthMul = 1.0F + fly * 0.6F;
        float scale = Mth.lerp(Mth.clamp(rise, 0.0F, 1.2F), 0.55F, 1.0F);

        float entry = 1.0F - (float) Math.pow(1.0F - Mth.clamp(p / 0.32F, 0.0F, 1.0F), 3);
        float spin = 540.0F * entry + 40.0F * p + 600.0F * fly;
        float tilt = 8.0F * (1.0F - rise) * (rise > 0 ? 1 : 0)
                + 4.0F * Mth.sin(hoverQ * (float) Math.PI * 2.0F)
                + 14.0F * Mth.sin(flyQ * (float) Math.PI * 0.5F);
        float pitch = -10.0F * fly;

        matrices.pushPose();
        matrices.translate(x * depthMul, y * depthMul, -d * depthMul);
        matrices.scale(0.8F * scale, 0.8F * scale, 0.8F * scale);
        matrices.mulPose(Axis.ZP.rotationDegrees(tilt));
        matrices.mulPose(Axis.XP.rotationDegrees(pitch));
        matrices.mulPose(Axis.YP.rotationDegrees(spin));
        this.minecraft.gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
        ItemStackRenderState state = new ItemStackRenderState();
        this.minecraft.getItemModelResolver().updateForTopItem(state, this.itemActivationItem, ItemDisplayContext.FIXED, this.minecraft.level, null, 0);
        state.submit(matrices, queue, 15728880, OverlayTexture.NO_OVERLAY, 0);
        matrices.popPose();
    }

    private static float easeOutBack(float t) {
        float c1 = 1.4F, c3 = c1 + 1.0F;
        float u = t - 1.0F;
        return 1.0F + c3 * u * u * u + c1 * u * u;
    }
}
