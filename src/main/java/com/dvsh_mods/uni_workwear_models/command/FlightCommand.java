package com.dvsh_mods.uni_workwear_models.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Collection;

public class FlightCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("flight")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("on")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> setFlight(ctx, EntityArgumentType.getPlayers(ctx, "targets"), true)))
                        .executes(ctx -> setFlight(ctx, null, true)))
                .then(CommandManager.literal("off")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> setFlight(ctx, EntityArgumentType.getPlayers(ctx, "targets"), false)))
                        .executes(ctx -> setFlight(ctx, null, false)))
                .then(CommandManager.literal("status")
                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                .executes(ctx -> status(ctx, EntityArgumentType.getPlayers(ctx, "targets"))))
                        .executes(ctx -> status(ctx, null))));
    }

    private static int setFlight(CommandContext<ServerCommandSource> ctx,
                                 Collection<ServerPlayerEntity> targets,
                                 boolean enabled) {
        Collection<ServerPlayerEntity> resolved = resolveTargets(ctx, targets);
        int changed = 0;
        for (ServerPlayerEntity player : resolved) {
            if (applyFlight(player, enabled)) {
                changed++;
            }
        }
        ctx.getSource().sendMessage(Text.literal("[Flight] " + (enabled ? "Enabled" : "Disabled")
                + " for " + changed + " player(s)."));
        return changed;
    }

    private static int status(CommandContext<ServerCommandSource> ctx, Collection<ServerPlayerEntity> targets) {
        Collection<ServerPlayerEntity> resolved = resolveTargets(ctx, targets);
        for (ServerPlayerEntity player : resolved) {
            boolean allow = player.getAbilities().allowFlying;
            boolean fly = player.getAbilities().flying;
            ctx.getSource().sendMessage(Text.literal("[Flight] " + player.getName().getString()
                    + " allow=" + allow + " flying=" + fly));
        }
        return resolved.size();
    }

    private static Collection<ServerPlayerEntity> resolveTargets(CommandContext<ServerCommandSource> ctx,
                                                                 Collection<ServerPlayerEntity> targets) {
        if (targets != null) {
            return targets;
        }
        try {
            return java.util.List.of(ctx.getSource().getPlayerOrThrow());
        } catch (Exception ignored) {
            return ctx.getSource().getServer().getPlayerManager().getPlayerList();
        }
    }

    private static boolean applyFlight(ServerPlayerEntity player, boolean enabled) {
        boolean changed = false;
        if (enabled) {
            player.addCommandTag("uni_force_flight");
            if (!player.getAbilities().allowFlying) {
                player.getAbilities().allowFlying = true;
                changed = true;
            }
            if (!player.getAbilities().flying) {
                player.getAbilities().flying = true;
                changed = true;
            }
        } else {
            player.removeCommandTag("uni_force_flight");
            if (!player.isCreative() && !player.isSpectator()) {
                if (player.getAbilities().allowFlying) {
                    player.getAbilities().allowFlying = false;
                    changed = true;
                }
            }
            if (player.getAbilities().flying) {
                player.getAbilities().flying = false;
                changed = true;
            }
        }
        if (changed) {
            player.sendAbilitiesUpdate();
        }
        return changed;
    }
}
