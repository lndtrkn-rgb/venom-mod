package com.venommod.power;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.venommod.api.VenomPlayer;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * All server side logic of the Venom symbiote.
 */
public final class VenomPower {
	private static final Map<UUID, Long> VENOM_EXPOSURE = new HashMap<>();
	private static final Map<UUID, Long> SWIPE_COOLDOWN = new HashMap<>();

	private VenomPower() {
	}

	public static boolean isVenom(PlayerEntity player) {
		return player instanceof VenomPlayer venomPlayer && venomPlayer.venommod$isVenom();
	}

	public static void transform(PlayerEntity player) {
		if (!(player instanceof VenomPlayer venomPlayer) || venomPlayer.venommod$isVenom()) {
			return;
		}
		venomPlayer.venommod$setVenom(true);
		player.setCustomName(Text.literal("Venom").formatted(Formatting.DARK_GRAY));
		player.setCustomNameVisible(true);
		message(player, Text.literal("The symbiote bonds with you. You are Venom now.").formatted(Formatting.DARK_GRAY));
	}

	public static void revert(PlayerEntity player) {
		if (!(player instanceof VenomPlayer venomPlayer) || !venomPlayer.venommod$isVenom()) {
			return;
		}
		venomPlayer.venommod$setVenom(false);
		player.setCustomName(null);
		player.setCustomNameVisible(false);
		player.removeStatusEffect(StatusEffects.STRENGTH);
		player.removeStatusEffect(StatusEffects.SPEED);
		player.removeStatusEffect(StatusEffects.JUMP_BOOST);
		player.removeStatusEffect(StatusEffects.REGENERATION);
		player.removeStatusEffect(StatusEffects.NIGHT_VISION);
		player.removeStatusEffect(StatusEffects.FIRE_RESISTANCE);
		player.removeStatusEffect(StatusEffects.WATER_BREATHING);
		message(player, Text.literal("The symbiote releases you.").formatted(Formatting.GRAY));
	}

	public static void tickWorld(ServerWorld world) {
		for (PlayerEntity player : world.getPlayers()) {
			if (isVenom(player)) {
				applyEffects(player);
			}
		}
		tickVenomDamage(world);
	}

	private static void applyEffects(PlayerEntity player) {
		effect(player, StatusEffects.STRENGTH, 1);
		effect(player, StatusEffects.SPEED, 1);
		effect(player, StatusEffects.JUMP_BOOST, 1);
		effect(player, StatusEffects.REGENERATION, 1);
		effect(player, StatusEffects.NIGHT_VISION, 0);
		effect(player, StatusEffects.FIRE_RESISTANCE, 0);
		effect(player, StatusEffects.WATER_BREATHING, 0);
	}

	private static void effect(PlayerEntity player, StatusEffect effect, int amplifier) {
		player.addStatusEffect(new StatusEffectInstance(effect, 100, amplifier, true, false, false));
	}

	public static void applyVenom(LivingEntity target, int ticks) {
		if (target.getWorld() instanceof ServerWorld world) {
			VENOM_EXPOSURE.put(target.getUuid(), world.getTime() + ticks);
		}
	}

	private static void tickVenomDamage(ServerWorld world) {
		long time = world.getTime();
		if (time % 20L != 0L) {
			return;
		}
		Iterator<Map.Entry<UUID, Long>> iterator = VENOM_EXPOSURE.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, Long> entry = iterator.next();
			if (entry.getValue() <= time) {
				iterator.remove();
				continue;
			}
			Entity entity = world.getEntity(entry.getKey());
			if (entity instanceof LivingEntity living && living.isAlive()) {
				living.damage(world.getDamageSources().generic(), 1.0F);
			}
		}
	}

	public static boolean tendrilSwipe(ServerPlayerEntity player) {
		ServerWorld world = player.getServerWorld();
		long now = world.getTime();
		Long ready = SWIPE_COOLDOWN.get(player.getUuid());
		if (ready != null && ready > now) {
			return false;
		}
		SWIPE_COOLDOWN.put(player.getUuid(), now + 60L);
		Vec3d look = player.getRotationVec(1.0F);
		Vec3d center = player.getPos().add(look.multiply(2.5));
		Box area = new Box(center.x - 4.0, center.y - 2.5, center.z - 4.0, center.x + 4.0, center.y + 2.5, center.z + 4.0);
		List<LivingEntity> targets = world.getEntitiesByType(TypeFilter.instanceOf(LivingEntity.class), area,
				entity -> entity != player && entity.isAlive());
		for (LivingEntity target : targets) {
			target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1, true, false, false));
			target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0, true, false, false));
			Vec3d push = target.getPos().subtract(player.getPos()).normalize().multiply(0.6);
			target.addVelocity(push.x, 0.3, push.z);
			target.velocityModified = true;
			applyVenom(target, 80);
		}
		world.spawnParticles(ParticleTypes.SMOKE, center.x, center.y, center.z, 24, 0.4, 0.4, 0.4, 0.02);
		world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SPIDER_AMBIENT,
				SoundCategory.HOSTILE, 1.0F, 0.6F);
		return true;
	}

	private static void message(PlayerEntity player, Text text) {
		player.sendMessage(text, false);
	}
}
