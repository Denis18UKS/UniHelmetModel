package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

public final class NpcDoorCommand {
    private NpcDoorCommand() {}

    private static final SuggestionProvider<ServerCommandSource> LOOK_ID_SUGGESTIONS = (ctx, builder) -> {
        try {
            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
            if (!npc.customId().isBlank()) {
                builder.suggest(npc.customId());
            }
            builder.suggest(npc.getUuidAsString());
        } catch (CommandSyntaxException ignored) {
        }
        return builder.buildFuture();
    };

    @FunctionalInterface
    private interface NpcResolver {
        StorySteveNpcEntity resolve(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException;
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        var root = CommandManager.literal("npcdoor")
                .requires(source -> source.hasPermissionLevel(2));
        addSubcommands(root, ctx -> getLookedAtNpc(ctx.getSource()));
        var withId = CommandManager.argument("id", StringArgumentType.word())
                .suggests(LOOK_ID_SUGGESTIONS);
        addSubcommands(withId, NpcDoorCommand::getNpcById);
        root.then(withId);
        dispatcher.register(root);
    }

    private static <T extends com.mojang.brigadier.builder.ArgumentBuilder<ServerCommandSource, T>> T addSubcommands(
            T builder, NpcResolver resolver) {
        builder.then(CommandManager.literal("on")
                .executes(ctx -> {
                    StorySteveNpcEntity npc = resolver.resolve(ctx);
                    npc.setDoorEnabled(true);
                    ctx.getSource().sendMessage(Text.literal("[NPC Door] "
                            + npcId(npc) + " enabled = true"));
                    return 1;
                }));
        builder.then(CommandManager.literal("off")
                .executes(ctx -> {
                    StorySteveNpcEntity npc = resolver.resolve(ctx);
                    npc.setDoorEnabled(false);
                    ctx.getSource().sendMessage(Text.literal("[NPC Door] "
                            + npcId(npc) + " enabled = false"));
                    return 1;
                }));
        builder.then(CommandManager.literal("status")
                .executes(ctx -> {
                    StorySteveNpcEntity npc = resolver.resolve(ctx);
                    ctx.getSource().sendMessage(Text.literal("[NPC Door] " + npcId(npc)
                            + " enabled=" + npc.isDoorEnabled()));
                    return 1;
                }));
        return builder;
    }

    private static StorySteveNpcEntity getLookedAtNpc(ServerCommandSource source) throws CommandSyntaxException {
        var player = source.getPlayerOrThrow();
        Vec3d eyePos = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F);
        double maxDistance = 32.0D;
        Vec3d end = eyePos.add(look.multiply(maxDistance));
        Box searchBox = player.getBoundingBox().stretch(look.multiply(maxDistance)).expand(1.0D);

        EntityHitResult hit = ProjectileUtil.raycast(
                player,
                eyePos,
                end,
                searchBox,
                candidate -> candidate instanceof StorySteveNpcEntity && candidate.isAlive(),
                maxDistance * maxDistance
        );

        if (hit == null || !(hit.getEntity() instanceof StorySteveNpcEntity npc)) {
            throw EntityArgumentType.ENTITY_NOT_FOUND_EXCEPTION.create();
        }
        return npc;
    }

    private static StorySteveNpcEntity getNpcById(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        String raw = StringArgumentType.getString(ctx, "id");
        UUID id;
        try {
            id = UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            id = null;
        }
        var world = ctx.getSource().getWorld();
        for (Entity entity : world.iterateEntities()) {
            if (entity instanceof StorySteveNpcEntity npc) {
                if (id != null && entity.getUuid().equals(id)) {
                    return npc;
                }
                if (id == null && !npc.customId().isBlank()
                        && npc.customId().equalsIgnoreCase(raw)) {
                    return npc;
                }
            }
        }
        throw EntityArgumentType.ENTITY_NOT_FOUND_EXCEPTION.create();
    }

    private static String npcId(StorySteveNpcEntity npc) {
        String typePath = Registries.ENTITY_TYPE.getId(npc.getType()).getPath();
        return npc.getName().getString() + " (" + typePath + " " + npc.getUuidAsString() + ")";
    }
}
