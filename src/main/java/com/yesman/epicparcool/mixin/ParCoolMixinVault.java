package com.yesman.epicparcool.mixin;

import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.alrex.parcool.api.action.ContinuableAction;
import com.alrex.parcool.common.action.impl.Vault;
import com.yesman.epicparcool.ParCoolUtils;

import net.minecraft.world.phys.Vec3;

@Mixin(value = Vault.class)
public abstract class ParCoolMixinVault extends ContinuableAction {
	private ParCoolMixinVault() {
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
