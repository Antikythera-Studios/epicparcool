package com.yesman.epicparcool.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.alrex.parcool.api.action.SynchronizedProperty;
import com.alrex.parcool.common.action.impl.HangDown;

import net.minecraft.core.BlockPos;

@Mixin(value = HangDown.class)
public interface ParCoolMixinHangDownAccessor {
	@Accessor(value = "propertyHangingBarAxis", remap = false)
	SynchronizedProperty<?> getHangingBarAxis();

	@Accessor(value = "hangingPos", remap = false)
	BlockPos getHangingPos();
}
