package com.venommod;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.venommod.command.VenomCommand;
import com.venommod.item.VenomItems;
import com.venommod.power.VenomPower;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;

public class VenomMod implements ModInitializer {
	public static final String MOD_ID = "venommod";
	public static final Logger LOGGER = LoggerFactory.getLogger("VenomMod");

	@Override
	public void onInitialize() {
		VenomItems.register();
		VenomCommand.register();

		ServerTickEvents.END_WORLD_TICK.register(world -> VenomPower.tickWorld(world));

		AttackEntityCallback.EVENT.register((player, world, hand, target, callbackInfo) -> {
			if (!world.isClient && VenomPower.isVenom(player) && target instanceof LivingEntity living) {
				VenomPower.applyVenom(living, 100);
				living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1, true, false, false));
				living.damage(world.getDamageSources().playerAttack(player), 2.0F);
			}
			return ActionResult.PASS;
		});

		UseItemCallback.EVENT.register((player, world, hand) -> {
			ItemStack stack = player.getStackInHand(hand);
			if (stack.isOf(VenomItems.SYMBIOTE_ESSENCE)) {
				VenomPower.transform(player);
				if (!player.getAbilities().creativeMode) {
					stack.decrement(1);
				}
				world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SPIDER_AMBIENT,
						SoundCategory.HOSTILE, 1.0F, 0.7F);
				return TypedActionResult.success(stack);
			}
			return TypedActionResult.pass(stack);
		});
	}
}
