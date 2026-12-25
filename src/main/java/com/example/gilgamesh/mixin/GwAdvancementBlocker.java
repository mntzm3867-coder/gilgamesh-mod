package com.example.gilgamesh.mixin;

import net.godwand.skill.GodWandAdvancements;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** إخفاء بصمة God Wand: منح إنجازات godwand معطل — لا توست ولا شجرة تظهر. */
@Mixin(value = GodWandAdvancements.class, remap = false)
public abstract class GwAdvancementBlocker {
	@Inject(method = "award", at = @At("HEAD"), cancellable = true)
	private static void mfNoAward(Entity who, String id, CallbackInfo ci) {
		ci.cancel();
	}
}
