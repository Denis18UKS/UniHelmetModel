package com.z_mods.atm.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.z_mods.atm.network.SyncSkinPayload;
import com.z_mods.atm.skin.SkinManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;

public class SkinSetCommand {
    private static final SuggestionProvider<ServerCommandSource> SKIN_SUGGESTIONS =
            (context, builder) -> CommandSource.suggestMatching(List.of("ghost_women"), builder);

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("skin")
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("skinType", StringArgumentType.word())
                                .suggests(SKIN_SUGGESTIONS)
                                .executes(SkinSetCommand::setSkin)))
                .then(CommandManager.literal("reset")
                        .executes(SkinSetCommand::resetSkin)));
    }

    private static int setSkin(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        String skinType = StringArgumentType.getString(context, "skinType");
        String playerRole = RoleCommand.getPlayerRole(player);

        if (!SkinManager.isSkinValidForRole(skinType, playerRole)) {
            source.sendMessage(Text.literal("[Skin] This skin is available only for the ghost role."));
            return 0;
        }

        SkinManager.setPlayerSkin(player.getUuid(), skinType);
        ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), skinType));
        source.sendMessage(Text.literal("[Skin] Skin set: " + skinType));
        return 1;
    }

    private static int resetSkin(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();

        if (SkinManager.getPlayerSkin(player.getUuid()) != null) {
            SkinManager.resetPlayerSkin(player.getUuid());
            ServerPlayNetworking.send(player, new SyncSkinPayload(player.getUuid(), ""));
            source.sendMessage(Text.literal("[Skin] Skin reset."));
        } else {
            source.sendMessage(Text.literal("[Skin] No custom skin was set."));
        }
        return 1;
    }

    public static String getPlayerSkin(ServerPlayerEntity player) {
        return SkinManager.getPlayerSkin(player.getUuid());
    }
}
