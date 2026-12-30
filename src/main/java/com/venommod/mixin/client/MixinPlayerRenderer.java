package com.venommod.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.venommod.api.VenomPlayer;
import com.venommod.client.VenomSkin;

import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

/**
 * Swaps the skin of a player that is bonded with the symbiote for the black Venom skin.
 */
@Mixin(PlayerRenderer.class)
public abstract class MixinPlayerRenderer {
	@Inject(method = "getTexture(Lnet/minecraft/entity/player/PlayerEntity;)Lnet/minecraft/util/Identifier;", at = @At("RETURN"), cancellable = true)
	private void venommod$venomSkin(PlayerEntity entity, CallbackInfoReturnable<Identifier> cir) {
		if (entity instanceof VenomPlayer venomPlayer && venomPlayer.venommod$isVenom()) {
			Identifier skin = VenomSkin.getTexture();
			if (skin != null) {
				cir.setReturnValue(skin);
			}
		}
	}
}
