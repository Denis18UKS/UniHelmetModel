package com.z_mods.atm.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.z_mods.atm.network.SyncRolePayload;
import com.z_mods.atm.network.SyncSkinPayload;
import com.z_mods.atm.skin.SkinManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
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

    private static final UUID FIXPLAY_UUID = UUID.fromString("6ba61c24-4205-4e04-a211-df3710bc26de");
    private static final UUID UNIKROL_UUID = UUID.fromString("6c507332-efe6-4d74-a099-21f3f1143550");

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("role")
                .then(CommandManager.literal("F1xPlay").executes(context -> setRole(context, "F1xPlay")))
                .then(CommandManager.literal("Unikrol").executes(context -> setRole(context, "Unikrol")))
                .then(CommandManager.literal("ghost").executes(context -> setRole(context, "ghost")))
                .then(CommandManager.literal("hunter").executes(context -> setRole(context, "hunter")))
                .then(CommandManager.literal("status").executes(RoleCommand::getStatus))
                .then(CommandManager.literal("reset").executes(RoleCommand::resetRole)));

        registerJoinHandler();
    }

    private static void registerJoinHandler() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            String autoRole = getAutoRoleForUUID(player.getUuid());
            if (autoRole != null && !PLAYER_ROLES.containsKey(player.getUuid())) {
                setPlayerRole(player, autoRole);
                player.sendMessage(Text.literal("§a[Роль] §fАвтоматически установлена роль: §e" + autoRole), false);
            }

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

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            System.out.println("RoleCommand: сервер запущен, автоматические роли готовы:");
            System.out.println("  F1xPlay UUID: " + FIXPLAY_UUID);
            System.out.println("  Unikrol UUID: " + UNIKROL_UUID);
        });
    }

    private static String getAutoRoleForUUID(UUID playerUuid) {
        if (FIXPLAY_UUID.equals(playerUuid)) {
            return "F1xPlay";
        }
        if (UNIKROL_UUID.equals(playerUuid)) {
            return "Unikrol";
        }
        return null;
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
        context.getSource().sendMessage(Text.literal("§a[Роль] §fВаша роль установлена: §e" + role));
        return 1;
    }

    private static int getStatus(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        String currentRole = getPlayerRole(player);
        if (currentRole != null) {
            context.getSource().sendMessage(Text.literal("§a[Роль] §fТекущая роль: §e" + currentRole));
        } else {
            context.getSource().sendMessage(Text.literal("§a[Роль] §fУ вас нет установленной роли."));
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
            context.getSource().sendMessage(Text.literal("§a[Роль] §fРоль §e" + removedRole + " §fсброшена."));
        } else {
            context.getSource().sendMessage(Text.literal("§a[Роль] §fУ вас и так не было роли."));
        }
        return 1;
    }

    public static String getPlayerRole(ServerPlayerEntity player) {
        return player == null ? null : getPlayerRole(player.getUuid());
    }

    public static String getPlayerRole(UUID playerUuid) {
        String role = PLAYER_ROLES.get(playerUuid);
        if (role != null) {
            return role;
        }
        role = getAutoRoleForUUID(playerUuid);
        if (role != null) {
            PLAYER_ROLES.put(playerUuid, role);
        }
        return role;
    }

    public static void forceSetRoleForUUID(UUID playerUuid, String role) {
        PLAYER_ROLES.put(playerUuid, role);
    }
}
