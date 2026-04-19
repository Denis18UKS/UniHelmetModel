package com.z_mods.atm.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.z_mods.atm.network.SyncRolePayload;
import com.z_mods.atm.network.SyncSkinPayload;
import com.z_mods.atm.skin.SkinManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RoleCommand {
    private static final Map<UUID, String> PLAYER_ROLES = new HashMap<>();

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("role")
                .then(CommandManager.literal("ghost").executes(context -> setRole(context, "ghost")))
                .then(CommandManager.literal("hunter").executes(context -> setRole(context, "hunter")))
                .then(CommandManager.literal("status").executes(RoleCommand::getStatus))
                .then(CommandManager.literal("reset").executes(RoleCommand::resetRole)));

        registerJoinHandler();
    }

    private static void registerJoinHandler() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            for (ServerPlayerEntity online : server.getPlayerManager().getPlayerList()) {
                String role = getPlayerRole(online);
                if (role != null) {
                    ServerPlayNetworking.send(player, new SyncRolePayload(online.getUuid(), role));
                }
                String skin = SkinManager.getPlayerSkin(online.getUuid());
                if (skin != null) {
                    ServerPlayNetworking.send(player, new SyncSkinPayload(online.getUuid(), skin));
                }
            }
        });
    }

    private static void setPlayerRole(ServerPlayerEntity player, String role) {
        PLAYER_ROLES.put(player.getUuid(), role);
        syncRoleToAll(player.getServer(), player.getUuid(), role);

        if ("ghost".equalsIgnoreCase(role)) {
            SkinManager.setPlayerSkin(player.getUuid(), "ghost_women");
            syncSkinToAll(player.getServer(), player.getUuid(), "ghost_women");
        } else if ("ghost_women".equals(SkinManager.getPlayerSkin(player.getUuid()))) {
            SkinManager.resetPlayerSkin(player.getUuid());
            syncSkinToAll(player.getServer(), player.getUuid(), "");
        }
    }

    private static void syncRoleToAll(MinecraftServer server, UUID playerUuid, String role) {
        for (ServerPlayerEntity online : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(online, new SyncRolePayload(playerUuid, role));
        }
    }

    private static void syncSkinToAll(MinecraftServer server, UUID playerUuid, String skinName) {
        for (ServerPlayerEntity online : server.getPlayerManager().getPlayerList()) {
            ServerPlayNetworking.send(online, new SyncSkinPayload(playerUuid, skinName));
        }
    }

    private static int setRole(CommandContext<ServerCommandSource> context, String role) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        setPlayerRole(player, role);
        context.getSource().sendMessage(Text.literal("[Role] Your role is now: " + role));
        return 1;
    }

    private static int getStatus(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        String currentRole = getPlayerRole(player);
        if (currentRole != null) {
            context.getSource().sendMessage(Text.literal("[Role] Current role: " + currentRole));
        } else {
            context.getSource().sendMessage(Text.literal("[Role] You have no role."));
        }
        return 1;
    }

    private static int resetRole(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        String removedRole = PLAYER_ROLES.remove(player.getUuid());
        syncRoleToAll(player.getServer(), player.getUuid(), "");

        if ("ghost_women".equals(SkinManager.getPlayerSkin(player.getUuid()))) {
            SkinManager.resetPlayerSkin(player.getUuid());
            syncSkinToAll(player.getServer(), player.getUuid(), "");
        }

        if (removedRole != null) {
            context.getSource().sendMessage(Text.literal("[Role] Role reset: " + removedRole));
        } else {
            context.getSource().sendMessage(Text.literal("[Role] You had no role."));
        }
        return 1;
    }

    public static String getPlayerRole(ServerPlayerEntity player) {
        return player == null ? null : getPlayerRole(player.getUuid());
    }

    public static String getPlayerRole(UUID playerUuid) {
        return playerUuid == null ? null : PLAYER_ROLES.get(playerUuid);
    }

    public static void forceSetRoleForUUID(UUID playerUuid, String role) {
        if (playerUuid == null) {
            return;
        }
        if (role == null || role.isBlank()) {
            PLAYER_ROLES.remove(playerUuid);
        } else {
            PLAYER_ROLES.put(playerUuid, role);
        }
    }
}
