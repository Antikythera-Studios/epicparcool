package com.yesman.epicparcool.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.alrex.parcool.api.action.ContinuableAction;
import com.alrex.parcool.common.action.impl.ClimbUp;
import com.alrex.parcool.common.action.impl.HangOn;
import com.yesman.epicparcool.ParCoolUtils;

@Mixin(value = ClimbUp.class)
public abstract class ParCoolMixinClimbUp extends ContinuableAction {
	private ParCoolMixinClimbUp() {
		super(null, null);
	}

	/// ParCool climbs to the height of the hands, which are above the ledge in battle mode.
	@ModifyVariable(at = @At(value = "HEAD"), method = "canStart(Lcom/alrex/parcool/common/action/impl/ClimbUp$RequestContext;)Z", argsOnly = true, remap = false)
	private ClimbUp.RequestContext epicparcool$climbToLedge(ClimbUp.RequestContext context) {
		if (!ParCoolUtils.isEpicFightMode(this.parkourability.player())) {
			return context;
		}

		HangOn.HangState hang = context.hangState();
		return new ClimbUp.RequestContext(new HangOn.HangState(hang.direction(), hang.handBoundingBox().move(0.0D, hang.yCollisionDistance(), 0.0D), 0.0D, hang.fullWall()));
	}
}
