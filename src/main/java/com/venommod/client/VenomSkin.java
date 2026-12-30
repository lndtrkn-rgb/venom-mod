package com.venommod.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * Builds the black Venom skin at runtime (no binary assets needed) and registers it
 * as a dynamic texture that the player renderer can use.
 */
public final class VenomSkin {
	private static final Logger LOGGER = LoggerFactory.getLogger("VenomMod/Skin");
	private static final int BASE = 0xFF08080F;
	private static final int SHADE = 0xFF12121C;
	private static final int RIM = 0xFF1C1C29;
	private static final int BONE = 0xFFE8E8F0;
	private static final int TEETH = 0xFFFFFFFF;
	private static Identifier texture;

	private VenomSkin() {
	}

	public static void register() {
		try {
			NativeImage image = new NativeImage(64, 64, false);
			paint(image);
			NativeImageBackedTexture dynamic = new NativeImageBackedTexture(image);
			texture = MinecraftClient.getInstance().getTextureManager()
					.registerDynamicTexture("venommod:venom_skin", dynamic);
		} catch (Exception e) {
			LOGGER.error("Could not build the Venom skin", e);
		}
	}

	public static Identifier getTexture() {
		return texture;
	}

	private static void paint(NativeImage image) {
		for (int y = 0; y < 64; y++) {
			for (int x = 0; x < 64; x++) {
				image.setColor(x, y, BASE);
			}
		}
		// head
		fill(image, 0, 8, 8, 16, RIM);
		fill(image, 8, 8, 16, 16, SHADE);
		fill(image, 16, 8, 24, 16, RIM);
		// eyes
		fill(image, 9, 9, 11, 11, TEETH);
		fill(image, 13, 9, 15, 11, TEETH);
		// mouth with fangs
		fill(image, 9, 13, 15, 14, TEETH);
		fill(image, 9, 14, 10, 16, TEETH);
		fill(image, 14, 14, 15, 16, TEETH);
		// body
		fill(image, 20, 20, 28, 32, SHADE);
		spider(image, 24, 26);
		// arms
		fill(image, 44, 20, 48, 32, SHADE);
		fill(image, 52, 52, 56, 64, SHADE);
		// legs
		fill(image, 4, 20, 8, 32, SHADE);
		fill(image, 20, 52, 24, 64, SHADE);
	}

	private static void spider(NativeImage image, int cx, int cy) {
		fill(image, cx - 1, cy - 2, cx + 1, cy + 1, BONE);
		for (int i = 0; i < 4; i++) {
			int top = cy - 2 + i;
			fill(image, cx - 4, top, cx - 2, top + 1, BONE);
			fill(image, cx - 4, top + 1, cx - 3, top + 2, BONE);
			fill(image, cx + 2, top, cx + 4, top + 1, BONE);
			fill(image, cx + 3, top + 1, cx + 4, top + 2, BONE);
		}
	}

	private static void fill(NativeImage image, int x0, int y0, int x1, int y1, int color) {
		for (int y = Math.max(0, y0); y < Math.min(64, y1); y++) {
			for (int x = Math.max(0, x0); x < Math.min(64, x1); x++) {
				image.setColor(x, y, color);
			}
		}
	}
}
