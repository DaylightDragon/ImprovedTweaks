package org.daylight.skinsaver.client.mixin;

import com.mojang.authlib.SignatureState;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.yggdrasil.YggdrasilMinecraftSessionService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// To stop logging spam in dev env (I hate it)
@Mixin(YggdrasilMinecraftSessionService.class)
public class YggdrasilMixin {
	@Inject(
			method = "getPropertySignatureState",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void skipSignatureCheck(Property property, CallbackInfoReturnable<SignatureState> cir) {
		// If signature is empty, don't even try to verify — just return UNSIGNED
		if (property.signature() == null || property.signature().isEmpty()) {
			cir.setReturnValue(SignatureState.UNSIGNED);
		}
	}
}