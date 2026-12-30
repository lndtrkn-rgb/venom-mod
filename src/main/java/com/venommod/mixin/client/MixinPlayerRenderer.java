package com.venommod.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.venommod.api.VenomPlayer;
import com.venommod.client.VenomSkin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Swaps the skin of a player that is bonded with the symbiote for the black Venom skin.
 */
@Mixin(PlayerEntityRenderer.class)
public abstract class MixinPlayerRenderer {
	@Inject(method = "getTexture(Lnet/minecraft/client/network/AbstractClientPlayerEntity;)Lnet/minecraft/util/Identifier;", at = @At("RETURN"), cancellable = true)
	private void venommod$venomSkin(AbstractClientPlayerEntity entity, CallbackInfoReturnable<Identifier> cir) {
		if (isVenom(entity)) {
			Identifier skin = VenomSkin.getTexture();
			if (skin != null) {
				cir.setReturnValue(skin);
			}
		}
	}

	private static boolean isVenom(AbstractClientPlayerEntity entity) {
		if (entity instanceof VenomPlayer venomPlayer && venomPlayer.venommod$isVenom()) {
			return true;
		}
		Text name = entity.getCustomName();
		return name != null && name.getString().equalsIgnoreCase("Venom");
	}
}
