package com.example.gilgamesh.mixin;

import net.godwand.client.SkillWheelScreen;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** إخفاء واجهة العصا: عجلة اختيار المهارة وشاشة إعداداتها لا تُفتح إطلاقاً. */
@Mixin(value = SkillWheelScreen.class, remap = false)
public abstract class GwWheelBlocker {
	@Inject(method = "handleKeyInput", at = @At("HEAD"), cancellable = true)
	private static void mfNoWheel(Minecraft client, CallbackInfo ci) {
		ci.cancel();
	}
}
