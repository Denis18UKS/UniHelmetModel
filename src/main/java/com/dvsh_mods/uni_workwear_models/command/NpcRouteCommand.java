package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import com.dvsh_mods.uni_workwear_models.story.StoryTrigger;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerMode;
import com.dvsh_mods.uni_workwear_models.story.StoryTriggerState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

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

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("npcroute")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("set")
                                .then(CommandManager.argument("route", StringArgumentType.greedyString())
                                        .suggests(ROUTE_SUGGESTIONS)
                                        .executes(ctx -> {
                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                            String routeName = StringArgumentType.getString(ctx, "route");
                                            var trigger = StoryTriggerState.get(ctx.getSource().getWorld()).get(routeName);
                                            if (trigger == null || trigger.mode() != StoryTriggerMode.ROUTE) {
                                                ctx.getSource().sendMessage(Text.literal("[NPC Route] route not found: " + routeName));
                                                return 0;
                                            }
                                            npc.setRouteName(routeName);
                                            npc.setRouteEnabled(true);
                                            ctx.getSource().sendMessage(Text.literal("[NPC Route] set = " + routeName));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("goto")
                                .then(CommandManager.argument("pos", BlockPosArgumentType.blockPos())
                                        .executes(ctx -> {
                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                            BlockPos pos = BlockPosArgumentType.getBlockPos(ctx, "pos");
                                            npc.setCustomRoute(List.of(pos));
                                            npc.setRouteEnabled(true);
                                            ctx.getSource().sendMessage(Text.literal("[NPC Route] goto = " + pos.toShortString()));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("mode")
                                .then(CommandManager.argument("mode", StringArgumentType.word())
                                        .suggests((ctx, builder) -> {
                                            builder.suggest("loop");
                                            builder.suggest("pingpong");
                                            return builder.buildFuture();
                                        })
                                        .executes(ctx -> {
                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                            String mode = StringArgumentType.getString(ctx, "mode");
                                            npc.setRouteMode(mode);
                                            ctx.getSource().sendMessage(Text.literal("[NPC Route] mode = " + npc.routeMode()));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("enable")
                                .then(CommandManager.argument("value", BoolArgumentType.bool())
                                        .executes(ctx -> {
                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                            boolean enabled = BoolArgumentType.getBool(ctx, "value");
                                            npc.setRouteEnabled(enabled);
                                            ctx.getSource().sendMessage(Text.literal("[NPC Route] enabled = " + enabled));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("on")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    npc.setRouteEnabled(true);
                                    ctx.getSource().sendMessage(Text.literal("[NPC Route] enabled = true"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("off")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    npc.setRouteEnabled(false);
                                    ctx.getSource().sendMessage(Text.literal("[NPC Route] enabled = false"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("clear")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    npc.clearRoute();
                                    ctx.getSource().sendMessage(Text.literal("[NPC Route] cleared"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("status")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    ctx.getSource().sendMessage(Text.literal("[NPC Route] name=" + npc.routeName()
                                            + " mode=" + npc.routeMode()
                                            + " enabled=" + npc.isRouteEnabled()));
                                    return 1;
                                }))
        );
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
}
