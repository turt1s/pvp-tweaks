package turt1s.pvptweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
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
import turt1s.pvptweaks.cooldown.CooldownAnim;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
	@Shadow @Final private Minecraft minecraft;
	@Shadow private ItemStack mainHandItem;
	@Shadow private float mainHandHeight;
	@Shadow private float oMainHandHeight;

	/** Quick Rise: the weapon pops up to this height at once, then glides the rest of the way as it charges. */
	private static final float RISE_START = 0.65F;

	@Inject(method = "tick", at = @At("TAIL"))
	private void cooldownanim$tick(CallbackInfo ci) {
		LocalPlayer player = this.minecraft.player;
		if (player == null) return;

		ItemStack held = player.getMainHandItem();
		float p = player.getItemSwapScale(1.0F);

		// Pulling out a different item starts "pull-out" mode; an attack (charge reset without a swap) ends it,
		// so swings and the dip after a hit stay exactly vanilla.
		// Note: this runs before the player's own tick, so the game resets the swap timer one tick AFTER we
		// see the new item. Charge drops within that short window belong to the swap, not to an attack.
		if (CooldownAnim.ticksSinceSwap < 100) CooldownAnim.ticksSinceSwap++;
		if (!ItemStack.isSameItem(held, CooldownAnim.lastHeld)) {
			CooldownAnim.pullingOut = true;
			CooldownAnim.ticksSinceSwap = 0;
			CooldownAnim.readyTicks = 100;
		} else if (p < CooldownAnim.lastSwapScale && CooldownAnim.ticksSinceSwap > 2) {
			CooldownAnim.pullingOut = false;
			CooldownAnim.readyTicks = 100;
		}
		CooldownAnim.lastHeld = held;
		CooldownAnim.lastSwapScale = p;

		if (CooldownAnim.pullingOut && p >= 1.0F && CooldownAnim.ticksSinceSwap > 2) {
			CooldownAnim.pullingOut = false;
			CooldownAnim.readyTicks = 0;
		} else if (CooldownAnim.readyTicks < 100) {
			CooldownAnim.readyTicks++;
		}

		if (CooldownAnim.style != CooldownAnim.Style.RISE || !CooldownAnim.pullingOut || player.isHandsBusy()) return;
		if (this.mainHandItem != held || !CooldownAnim.isSlowWeapon(player, held)) return;

		float target = RISE_START + (1.0F - RISE_START) * p;
		this.mainHandHeight = this.oMainHandHeight + Mth.clamp(target - this.oMainHandHeight, -0.4F, 0.4F);
	}

	@Inject(method = "renderHandsWithItems", at = @At("HEAD"))
	private void cooldownanim$capturePartial(float partial, PoseStack poseStack, SubmitNodeCollector collector, LocalPlayer player, int light, CallbackInfo ci) {
		CooldownAnim.partialTick = partial;
	}

	@Inject(method = "applyItemArmTransform", at = @At("TAIL"))
	private void cooldownanim$armTransform(PoseStack poseStack, HumanoidArm arm, float equip, CallbackInfo ci) {
		LocalPlayer player = this.minecraft.player;
		if (player == null || CooldownAnim.style != CooldownAnim.Style.RISE) return;
		if (arm != player.getMainArm() || !CooldownAnim.isSlowWeapon(player, this.mainHandItem)) return;
		// Small upward pop when a freshly pulled-out weapon becomes ready.
		poseStack.translate(0.0F, 0.035F * CooldownAnim.bump(CooldownAnim.partialTick), 0.0F);
	}
}
