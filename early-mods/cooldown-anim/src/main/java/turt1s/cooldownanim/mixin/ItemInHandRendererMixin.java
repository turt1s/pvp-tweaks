package turt1s.cooldownanim.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import turt1s.cooldownanim.CooldownAnim;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
	@Shadow @Final private Minecraft minecraft;
	@Shadow private ItemStack mainHandItem;
	@Shadow private ItemStack offHandItem;
	@Shadow private float mainHandHeight;
	@Shadow private float oMainHandHeight;
	@Shadow private float offHandHeight;
	@Shadow private float oOffHandHeight;

	/** Quick Rise: the item pops up to this height at once, then glides the rest of the way as it charges. */
	private static final float RISE_START = 0.65F;

	@Inject(method = "tick", at = @At("TAIL"))
	private void cooldownanim$tick(CallbackInfo ci) {
		LocalPlayer player = this.minecraft.player;
		if (player == null) return;

		float pMain = CooldownAnim.progress(player, this.mainHandItem, true, 1.0F);
		float pOff = CooldownAnim.progress(player, this.offHandItem, false, 1.0F);

		// "ready" bump timers
		if (pMain < 1.0F) { CooldownAnim.mainWasCharging = true; CooldownAnim.mainReadyTicks = 100; }
		else if (CooldownAnim.mainWasCharging) { CooldownAnim.mainWasCharging = false; CooldownAnim.mainReadyTicks = 0; }
		else if (CooldownAnim.mainReadyTicks < 100) CooldownAnim.mainReadyTicks++;
		if (pOff < 1.0F) { CooldownAnim.offWasCharging = true; CooldownAnim.offReadyTicks = 100; }
		else if (CooldownAnim.offWasCharging) { CooldownAnim.offWasCharging = false; CooldownAnim.offReadyTicks = 0; }
		else if (CooldownAnim.offReadyTicks < 100) CooldownAnim.offReadyTicks++;

		// Only take over while vanilla is raising the item that is actually held (not mid-swap, not hands busy).
		if (CooldownAnim.style == CooldownAnim.Style.VANILLA || player.isHandsBusy()) return;
		boolean tilt = CooldownAnim.style == CooldownAnim.Style.TILT;
		if (this.mainHandItem == player.getMainHandItem()) {
			float target = tilt ? 1.0F : RISE_START + (1.0F - RISE_START) * pMain;
			this.mainHandHeight = this.oMainHandHeight + Mth.clamp(target - this.oMainHandHeight, -0.4F, 0.5F);
		}
		if (this.offHandItem == player.getOffhandItem()) {
			float target = tilt ? 1.0F : RISE_START + (1.0F - RISE_START) * pOff;
			this.offHandHeight = this.oOffHandHeight + Mth.clamp(target - this.oOffHandHeight, -0.4F, 0.5F);
		}
	}

	@Inject(method = "renderHandsWithItems", at = @At("HEAD"))
	private void cooldownanim$capturePartial(float partial, PoseStack poseStack, SubmitNodeCollector collector, LocalPlayer player, int light, CallbackInfo ci) {
		CooldownAnim.partialTick = partial;
	}

	@Inject(method = "applyItemArmTransform", at = @At("TAIL"))
	private void cooldownanim$armTransform(PoseStack poseStack, HumanoidArm arm, float equip, CallbackInfo ci) {
		LocalPlayer player = this.minecraft.player;
		if (player == null || CooldownAnim.style == CooldownAnim.Style.VANILLA) return;
		boolean main = arm == player.getMainArm();
		ItemStack stack = main ? this.mainHandItem : this.offHandItem;
		float partial = CooldownAnim.partialTick;
		float p = CooldownAnim.progress(player, stack, main, partial);
		float bump = CooldownAnim.bump(main ? CooldownAnim.mainReadyTicks : CooldownAnim.offReadyTicks, partial);
		int side = arm == HumanoidArm.RIGHT ? 1 : -1;

		if (CooldownAnim.style == CooldownAnim.Style.TILT) {
			// Item is fully up right away but held "lowered": tip dipped forward and turned in.
			// It swings up into its normal pose as the cooldown fills, with a small snap past rest when ready.
			float charge = 1.0F - CooldownAnim.easeOut(p);
			poseStack.translate(0.0F, -0.08F * charge, 0.0F);
			poseStack.mulPose(Axis.XP.rotationDegrees(-35.0F * charge + 7.0F * bump));
			poseStack.mulPose(Axis.ZP.rotationDegrees(side * 12.0F * charge));
		} else {
			// Quick Rise: small upward pop when the item becomes ready.
			poseStack.translate(0.0F, 0.035F * bump, 0.0F);
		}
	}
}
