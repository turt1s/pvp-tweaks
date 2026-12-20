package turt1s.pvptweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.pvptweaks.ShaderCompat;

import java.util.function.Function;

/**
 * MobHealthBar draws its hearts with its own custom render pipeline. Iris doesn't know that pipeline,
 * so with a shader pack on it gets no shader program and lands in the G-buffers half-written,
 * which makes the hearts look see-through. While shaders are on, draw the same quads with the
 * vanilla text render type instead (the same path name tags use), which Iris does handle.
 * The textures only use fully clear or fully solid pixels, so nothing changes visually otherwise.
 */
@Pseudo
@Mixin(targets = "yourdailymodder.mobhealthbar.setup.GuiHelper", remap = false)
public abstract class HpBarBlitMixin {
    @Inject(method = "innerBlit", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void pvptweaks$shaderSafeBlit(PoseStack pose, Function<Identifier, RenderType> type, Identifier texture,
                                                 int x1, int x2, int y1, int y2,
                                                 float u1, float u2, float v1, float v2, int color, CallbackInfo ci) {
        if (!ShaderCompat.useShaderSafeHealthBar()) return;
        ci.cancel();
        Matrix4f m = pose.last().pose();
        int light = 15728880;
        VertexConsumer vc = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(RenderTypes.text(texture));
        vc.addVertex(m, x1, y1, 0.0F).setColor(color).setUv(u1, v1).setLight(light);
        vc.addVertex(m, x1, y2, 0.0F).setColor(color).setUv(u1, v2).setLight(light);
        vc.addVertex(m, x2, y2, 0.0F).setColor(color).setUv(u2, v2).setLight(light);
        vc.addVertex(m, x2, y1, 0.0F).setColor(color).setUv(u2, v1).setLight(light);
    }
}
