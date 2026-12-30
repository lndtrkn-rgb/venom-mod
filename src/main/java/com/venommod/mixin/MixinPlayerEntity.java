package com.venommod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.venommod.api.VenomPlayer;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;

/**
 * Keeps the Venom state inside the player NBT so it survives relog and server restarts.
 */
@Mixin(PlayerEntity.class)
public abstract class MixinPlayerEntity implements VenomPlayer {
	@Unique
	private boolean venommod$venom = false;

	@Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
	private void venommod$readVenomState(NbtCompound nbt, CallbackInfo ci) {
		this.venommod$venom = nbt.getBoolean("VenomMod.Venom");
	}

	@Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
	private void venommod$writeVenomState(NbtCompound nbt, CallbackInfo ci) {
		nbt.putBoolean("VenomMod.Venom", this.venommod$venom);
	}

	@Override
	public boolean venommod$isVenom() {
		return this.venommod$venom;
	}

	@Override
	public void venommod$setVenom(boolean venom) {
		this.venommod$venom = venom;
	}
}
