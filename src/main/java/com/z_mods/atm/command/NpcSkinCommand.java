package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class NpcSkinCommand {
    private static final List<String> SKIN_OPTIONS = new ArrayList<>();

    static {
        SKIN_OPTIONS.add("frontman_steve");
        SKIN_OPTIONS.add("fred_yizli");
        SKIN_OPTIONS.add("fred_bruki_akuma");
        SKIN_OPTIONS.add("reklamzhik_steve");
        for (int i = 1; i <= 10; i++) {
            SKIN_OPTIONS.add("igrok" + i + "_alex");
            SKIN_OPTIONS.add("igrok" + i + "_steve");
        }
    }

    private static final SuggestionProvider<ServerCommandSource> SKIN_SUGGESTIONS =
            (context, builder) -> CommandSource.suggestMatching(SKIN_OPTIONS, builder);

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

    private NpcSkinCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        var root = CommandManager.literal("npcskin")
                .requires(source -> source.hasPermissionLevel(2));
        addSubcommands(root, ctx -> getLookedAtNpc(ctx.getSource()), true);
        var withId = CommandManager.argument("id", StringArgumentType.word())
                .suggests(LOOK_ID_SUGGESTIONS);
        addSubcommands(withId, NpcSkinCommand::getNpcById, false);
        root.then(withId);
        dispatcher.register(root);
    }

    private static <T extends com.mojang.brigadier.builder.ArgumentBuilder<ServerCommandSource, T>> T addSubcommands(
            T builder, NpcResolver resolver, boolean allowTarget) {
        var setNode = CommandManager.literal("set")
                .then(CommandManager.argument("skin", StringArgumentType.word())
                        .suggests(SKIN_SUGGESTIONS)
                        .executes(ctx -> {
                            StorySteveNpcEntity npc = resolver.resolve(ctx);
                            String skin = normalizeSkin(StringArgumentType.getString(ctx, "skin"));
                            npc.setSkinOverride(skin);
                            ctx.getSource().sendMessage(Text.literal("[NPC Skin] "
                                    + npc.getName().getString() + " -> " + skin));
                            return 1;
                        }));
        if (allowTarget) {
            setNode.then(CommandManager.argument("target", EntityArgumentType.entity())
                    .then(CommandManager.argument("skin", StringArgumentType.word())
                            .suggests(SKIN_SUGGESTIONS)
                            .executes(ctx -> {
                                Entity entity = EntityArgumentType.getEntity(ctx, "target");
                                String skin = normalizeSkin(StringArgumentType.getString(ctx, "skin"));
                                StorySteveNpcEntity npc = requireNpc(entity);
                                npc.setSkinOverride(skin);
                                ctx.getSource().sendMessage(Text.literal("[NPC Skin] "
                                        + entity.getName().getString() + " -> " + skin));
                                return 1;
                            })));
        }
        builder.then(setNode);

        var clearNode = CommandManager.literal("clear")
                .executes(ctx -> {
                    StorySteveNpcEntity npc = resolver.resolve(ctx);
                    npc.setSkinOverride("");
                    ctx.getSource().sendMessage(Text.literal("[NPC Skin] Cleared for "
                            + npc.getName().getString()));
                    return 1;
                });
        if (allowTarget) {
            clearNode.then(CommandManager.argument("target", EntityArgumentType.entity())
                    .executes(ctx -> {
                        Entity entity = EntityArgumentType.getEntity(ctx, "target");
                        StorySteveNpcEntity npc = requireNpc(entity);
                        npc.setSkinOverride("");
                        ctx.getSource().sendMessage(Text.literal("[NPC Skin] Cleared for "
                                + entity.getName().getString()));
                        return 1;
                    }));
        }
        builder.then(clearNode);
        return builder;
    }

    private static StorySteveNpcEntity requireNpc(Entity entity) throws CommandSyntaxException {
        if (entity instanceof StorySteveNpcEntity npc) {
            return npc;
        }
        throw EntityArgumentType.ENTITY_NOT_FOUND_EXCEPTION.create();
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

    private static String normalizeSkin(String skin) {
        return skin == null ? "" : skin.trim().toLowerCase(Locale.ROOT);
    }
}
