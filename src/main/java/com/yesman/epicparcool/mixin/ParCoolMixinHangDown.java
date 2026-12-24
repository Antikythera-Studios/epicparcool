package com.yesman.epicparcool.mixin;

import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.alrex.parcool.api.action.ContinuableAction;
import com.alrex.parcool.common.action.impl.HangDown;
import com.yesman.epicparcool.ParCoolUtils;

import net.minecraft.world.phys.Vec3;

@Mixin(value = HangDown.class)
public abstract class ParCoolMixinHangDown extends ContinuableAction {
	private ParCoolMixinHangDown() {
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
		return ParCoolUtils.yieldToActionAnimation(this.parkourability.player(), movePoint);
	}
}
