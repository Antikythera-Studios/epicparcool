package com.yesman.epicparcool.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.alrex.parcool.api.action.SynchronizedProperty;
import com.alrex.parcool.common.action.impl.TrickJump;

@Mixin(value = TrickJump.class)
public interface ParCoolMixinTrickJumpAccessor {
	@Accessor(value = "propertyTrickType", remap = false)
	SynchronizedProperty<TrickJump.Type> getTrickType();
}
