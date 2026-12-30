package com.venommod.command;

import com.venommod.power.VenomPower;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class VenomCommand {

	private VenomCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			LiteralArgumentBuilder<ServerCommandSource> venom = CommandManager.literal("venom");
			venom.then(CommandManager.literal("toggle").executes(ctx -> toggle(ctx.getSource())));
			venom.then(CommandManager.literal("transform")
					.executes(ctx -> transformSelf(ctx.getSource()))
					.then(CommandManager.argument("target", EntityArgumentType.player())
							.executes(ctx -> transformOther(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target")))));
			venom.then(CommandManager.literal("revert")
					.executes(ctx -> revertSelf(ctx.getSource()))
					.then(CommandManager.argument("target", EntityArgumentType.player())
							.executes(ctx -> revertOther(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target")))));
			venom.then(CommandManager.literal("swipe").executes(ctx -> swipe(ctx.getSource())));
			venom.then(CommandManager.literal("status")
					.executes(ctx -> statusSelf(ctx.getSource()))
					.then(CommandManager.argument("target", EntityArgumentType.player())
							.executes(ctx -> statusOther(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target")))));
			venom.executes(ctx -> usage(ctx.getSource()));
			dispatcher.register(venom);
		});
	}

	private static int usage(ServerCommandSource source) {
		source.sendFeedback(() -> Text.literal("/venom <toggle|transform|revert|swipe|status> [player]").formatted(Formatting.GRAY), false);
		return 1;
	}

	private static int toggle(ServerCommandSource source) {
		ServerPlayerEntity player = source.getPlayer();
		if (player == null) {
			source.sendError(Text.literal("This command can only be used by a player."));
			return 0;
		}
		if (VenomPower.isVenom(player)) {
			VenomPower.revert(player);
		} else {
			VenomPower.transform(player);
		}
		return 1;
	}

	private static int transformSelf(ServerCommandSource source) {
		ServerPlayerEntity player = source.getPlayer();
		if (player == null) {
			source.sendError(Text.literal("This command can only be used by a player."));
			return 0;
		}
		VenomPower.transform(player);
		return 1;
	}

	private static int transformOther(ServerCommandSource source, ServerPlayerEntity target) {
		if (!source.hasPermissionLevel(2)) {
			source.sendError(Text.literal("You do not have permission to do that."));
			return 0;
		}
		VenomPower.transform(target);
		source.sendFeedback(() -> Text.literal(target.getName().getString() + " is now Venom.").formatted(Formatting.DARK_GRAY), true);
		return 1;
	}

	private static int revertSelf(ServerCommandSource source) {
		ServerPlayerEntity player = source.getPlayer();
		if (player == null) {
			source.sendError(Text.literal("This command can only be used by a player."));
			return 0;
		}
		VenomPower.revert(player);
		return 1;
	}

	private static int revertOther(ServerCommandSource source, ServerPlayerEntity target) {
		if (!source.hasPermissionLevel(2)) {
			source.sendError(Text.literal("You do not have permission to do that."));
			return 0;
		}
		VenomPower.revert(target);
		source.sendFeedback(() -> Text.literal(target.getName().getString() + " is no longer Venom.").formatted(Formatting.GRAY), true);
		return 1;
	}

	private static int swipe(ServerCommandSource source) {
		ServerPlayerEntity player = source.getPlayer();
		if (player == null) {
			source.sendError(Text.literal("This command can only be used by a player."));
			return 0;
		}
		if (!VenomPower.isVenom(player)) {
			source.sendError(Text.literal("You must be Venom to use your tendrils."));
			return 0;
		}
		if (!VenomPower.tendrilSwipe(player)) {
			source.sendError(Text.literal("Your tendrils are not ready yet."));
			return 0;
		}
		return 1;
	}

	private static int statusSelf(ServerCommandSource source) {
		ServerPlayerEntity player = source.getPlayer();
		if (player == null) {
			source.sendError(Text.literal("This command can only be used by a player."));
			return 0;
		}
		source.sendFeedback(() -> Text.literal(VenomPower.isVenom(player) ? "You are Venom." : "You are not Venom.").formatted(Formatting.DARK_GRAY), false);
		return 1;
	}

	private static int statusOther(ServerCommandSource source, ServerPlayerEntity target) {
		if (!source.hasPermissionLevel(2)) {
			source.sendError(Text.literal("You do not have permission to do that."));
			return 0;
		}
		source.sendFeedback(() -> Text.literal(target.getName().getString() + (VenomPower.isVenom(target) ? " is Venom." : " is not Venom.")).formatted(Formatting.DARK_GRAY), false);
		return 1;
	}
}
