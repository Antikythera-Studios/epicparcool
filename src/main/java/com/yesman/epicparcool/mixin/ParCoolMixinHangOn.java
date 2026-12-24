package com.yesman.epicparcool.mixin;

import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.alrex.parcool.api.action.ContinuableAction;
import com.alrex.parcool.common.action.impl.HangOn;
import com.yesman.epicparcool.ParCoolUtils;

import net.minecraft.world.phys.Vec3;

@Mixin(value = HangOn.class)
public abstract class ParCoolMixinHangOn extends ContinuableAction {
	private ParCoolMixinHangOn() {
		super(null, null);
	}

	@ModifyArg(
		at = @At(
			value = "INVOKE",
			target = "Lcom/alrex/parcool/common/action/BehaviorEnforcer;setMarkerEnforcingMovePoint(Lcom/alrex/parcool/common/action/BehaviorEnforcer$Marker;Ljava/util/function/Supplier;)V"
		),
		method = "onStartInLocalClient()V",
		index = 1,
		remap = false
	)
	private Supplier<Vec3> epicparcool$yieldMovePoint(Supplier<Vec3> movePoint) {
		return ParCoolUtils.yieldToActionAnimation(this.parkourability.player(), ParCoolUtils.keepClingHeight(this.parkourability.player(), movePoint));
	}

	@Inject(at = @At(value = "HEAD"), method = "canContinue()Z", cancellable = true, remap = false)
	private void epicparcool$canContinue(CallbackInfoReturnable<Boolean> callback) {
		if (ParCoolUtils.isPlayingClingAction(this.parkourability.player())) {
			callback.setReturnValue(true);
		}
	}
}
