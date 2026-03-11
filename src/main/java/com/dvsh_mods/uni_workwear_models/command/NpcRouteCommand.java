package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import com.dvsh_mods.uni_workwear_models.story.StoryTrigger;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerMode;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.UUID;

public final class NpcRouteCommand {
    private NpcRouteCommand() {}

    private static final SuggestionProvider<ServerCommandSource> ROUTE_SUGGESTIONS = (ctx, builder) -> {
        var world = ctx.getSource().getWorld();
        for (StoryTrigger trigger : StoryTriggerState.get(world).all()) {
            if (trigger.mode() == StoryTriggerMode.ROUTE) {
                builder.suggest(trigger.name());
            }
        }
        return builder.buildFuture();
    };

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
        var root = CommandManager.literal("npcroute")
                .requires(source -> source.hasPermissionLevel(2));
        addRouteSubcommands(root, ctx -> getLookedAtNpc(ctx.getSource()));
        var withId = CommandManager.argument("id", StringArgumentType.word())
                .suggests(LOOK_ID_SUGGESTIONS);
        addRouteSubcommands(withId, NpcRouteCommand::getNpcById);
        root.then(withId);
        dispatcher.register(root);
    }

    private static <T extends com.mojang.brigadier.builder.ArgumentBuilder<ServerCommandSource, T>> T addRouteSubcommands(
            T builder, NpcResolver resolver) {
        builder.then(CommandManager.literal("set")
                .then(CommandManager.argument("route", StringArgumentType.greedyString())
                        .suggests(ROUTE_SUGGESTIONS)
                        .executes(ctx -> {
                            StorySteveNpcEntity npc = resolver.resolve(ctx);
                            String routeName = StringArgumentType.getString(ctx, "route");
                            var trigger = StoryTriggerState.get(ctx.getSource().getWorld()).get(routeName);
                            if (trigger == null || trigger.mode() != StoryTriggerMode.ROUTE) {
                                ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                                        + npcId(npc) + " route not found: " + routeName));
                                return 0;
                            }
                            npc.setRouteName(routeName);
                            npc.setRouteEnabled(true);
                            ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                                    + npcId(npc) + " set = " + routeName));
                            return 1;
                        })));
        builder.then(CommandManager.literal("goto")
                .then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
                        .executes(ctx -> {
                            StorySteveNpcEntity npc = resolver.resolve(ctx);
                            BlockPos pos = BlockPosArgumentType.getBlockPos(ctx, "pos");
                            npc.setCustomRoute(List.of(pos));
                            npc.setRouteEnabled(true);
                            ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                                    + npcId(npc) + " goto = " + pos.toShortString()));
                            return 1;
                        })));
        builder.then(CommandManager.literal("mode")
                .then(CommandManager.argument("mode", StringArgumentType.word())
                        .suggests((ctx, builder2) -> {
                            builder2.suggest("loop");
                            builder2.suggest("pingpong");
                            return builder2.buildFuture();
                        })
                        .executes(ctx -> {
                            StorySteveNpcEntity npc = resolver.resolve(ctx);
                            String mode = StringArgumentType.getString(ctx, "mode");
                            npc.setRouteMode(mode);
                            ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                                    + npcId(npc) + " mode = " + npc.routeMode()));
                            return 1;
                        })));
        builder.then(CommandManager.literal("enable")
                .then(CommandManager.argument("value", BoolArgumentType.bool())
                        .executes(ctx -> {
                            StorySteveNpcEntity npc = resolver.resolve(ctx);
                            boolean enabled = BoolArgumentType.getBool(ctx, "value");
                            npc.setRouteEnabled(enabled);
                            ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                                    + npcId(npc) + " enabled = " + enabled));
                            return 1;
                        })));
        builder.then(CommandManager.literal("on")
                .executes(ctx -> {
                    StorySteveNpcEntity npc = resolver.resolve(ctx);
                    npc.setRouteEnabled(true);
                    ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                            + npcId(npc) + " enabled = true"));
                    return 1;
                }));
        builder.then(CommandManager.literal("off")
                .executes(ctx -> {
                    StorySteveNpcEntity npc = resolver.resolve(ctx);
                    npc.setRouteEnabled(false);
                    ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                            + npcId(npc) + " enabled = false"));
                    return 1;
                }));
        builder.then(CommandManager.literal("clear")
                .executes(ctx -> {
                    StorySteveNpcEntity npc = resolver.resolve(ctx);
                    npc.clearRoute();
                    ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                            + npcId(npc) + " cleared"));
                    return 1;
                }));
        builder.then(CommandManager.literal("status")
                .executes(ctx -> {
                    StorySteveNpcEntity npc = resolver.resolve(ctx);
                    ctx.getSource().sendMessage(Text.literal("[NPC Route] " + npcId(npc) + " name=" + npc.routeName()
                            + " mode=" + npc.routeMode()
                            + " enabled=" + npc.isRouteEnabled()));
                    return 1;
                }));
        builder.then(CommandManager.literal("stopanim")
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = resolver.resolve(ctx);
                                    BlockPos pos = BlockPosArgumentType.getBlockPos(ctx, "pos");
                                    npc.setStopAnimPoint(pos);
                                    ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                                            + npcId(npc) + " stopanim set = " + pos.toShortString()));
                                    return 1;
                                })))
                .then(CommandManager.literal("clear")
                        .executes(ctx -> {
                            StorySteveNpcEntity npc = resolver.resolve(ctx);
                            npc.clearStopAnimPoint();
                            ctx.getSource().sendMessage(Text.literal("[NPC Route] "
                                    + npcId(npc) + " stopanim cleared"));
                            return 1;
                        }))
                .then(CommandManager.literal("status")
                        .executes(ctx -> {
                            StorySteveNpcEntity npc = resolver.resolve(ctx);
                            String point = npc.stopAnimPoint() == null ? "-" : npc.stopAnimPoint().toShortString();
                            ctx.getSource().sendMessage(Text.literal("[NPC Route] " + npcId(npc)
                                    + " stopanim enabled=" + npc.isStopAnimEnabled()
                                    + " point=" + point));
                            return 1;
                        })));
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
