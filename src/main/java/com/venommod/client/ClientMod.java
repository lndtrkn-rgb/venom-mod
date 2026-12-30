package com.venommod.client;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public class ClientMod implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		VenomSkin.register();

		KeyBinding transform = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.venommod.transform", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.venommod"));
		KeyBinding swipe = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.venommod.swipe", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.venommod"));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (transform.wasPressed()) {
				if (client.player != null) {
					client.player.networkHandler.sendChatCommand("venom toggle");
				}
			}
			while (swipe.wasPressed()) {
				if (client.player != null) {
					client.player.networkHandler.sendChatCommand("venom swipe");
				}
			}
		});
	}
}
