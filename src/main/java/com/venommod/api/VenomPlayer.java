package com.venommod.api;

/**
 * Access to the symbiote state of a player. Implemented through a mixin so that
 * the state is stored inside the player NBT and survives relog.
 */
public interface VenomPlayer {
	boolean venommod$isVenom();

	void venommod$setVenom(boolean venom);
}
