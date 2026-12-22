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
		int swapTicker = ((LivingEntityAccessor) player).pvptweaks$getItemSwapTicker();

		// Pulling out a different item starts "pull-out" mode. Swinging at the air resets the swap timer
		// without changing item, which ends it, so swings and the dip after them stay exactly vanilla.
		// Hitting something doesn't touch the swap timer, and vanilla doesn't dip for it either.
		// The game resets the timer one tick AFTER we see the new item, so ignore resets in that window.
		if (CooldownAnim.ticksSinceSwap < 100) CooldownAnim.ticksSinceSwap++;
		if (!ItemStack.isSameItem(held, CooldownAnim.lastHeld)) {
			CooldownAnim.pullingOut = true;
			CooldownAnim.ticksSinceSwap = 0;
			CooldownAnim.readyTicks = 100;
			CooldownAnim.riseProgress = 0.0F;
			CooldownAnim.bumped = false;
		} else if (swapTicker < CooldownAnim.lastSwapTicker && CooldownAnim.ticksSinceSwap > 2) {
			CooldownAnim.pullingOut = false;
			CooldownAnim.readyTicks = 100;
		}
		CooldownAnim.lastHeld = held;
		CooldownAnim.lastSwapTicker = swapTicker;

		// Charge worked out from the held item itself, not the (server-delayed) attack-speed attribute.
		float p = CooldownAnim.ticksSinceSwap <= 2 && CooldownAnim.pullingOut ? 0.0F
				: Mth.clamp(swapTicker / CooldownAnim.delayFor(player, held), 0.0F, 1.0F);
		if (CooldownAnim.pullingOut) CooldownAnim.riseProgress = Math.max(CooldownAnim.riseProgress, p);

		if (CooldownAnim.pullingOut && !CooldownAnim.bumped && CooldownAnim.riseProgress >= 1.0F) {
			CooldownAnim.bumped = true;
			CooldownAnim.readyTicks = 0;
		} else if (CooldownAnim.readyTicks < 100) {
			CooldownAnim.readyTicks++;
		}

		if (CooldownAnim.style != CooldownAnim.Style.RISE || !CooldownAnim.pullingOut || player.isHandsBusy()) return;
		if (this.mainHandItem != held || !CooldownAnim.isSlowWeapon(player, held)) return;

		// Stays in control after the weapon is fully up (target 1 = same as vanilla when charged), so a late
		// attack-speed update from the server can't make vanilla drop the weapon back down.
		float target = RISE_START + (1.0F - RISE_START) * CooldownAnim.riseProgress;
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
