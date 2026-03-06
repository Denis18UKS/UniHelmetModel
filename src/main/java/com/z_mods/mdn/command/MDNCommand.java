package com.z_mods.mdn.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.z_mods.mdn.NightDangerSystem;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class MDNCommand {
    private MDNCommand() {
    }

    public static void register(
            CommandDispatcher<ServerCommandSource> dispatcher,
            CommandRegistryAccess registryAccess,
            CommandManager.RegistrationEnvironment environment
    ) {
        dispatcher.register(CommandManager.literal("mdn")
                .then(CommandManager.literal("status")
                        .executes(ctx -> showStatus(ctx.getSource(), ctx.getSource().getPlayerOrThrow()))
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(ctx -> showStatus(
                                        ctx.getSource(),
                                        EntityArgumentType.getPlayer(ctx, "player")
                                ))))
                .then(CommandManager.literal("set_nights")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .then(CommandManager.argument("nights", IntegerArgumentType.integer(0, 1000))
                                        .executes(ctx -> {
                                            ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "player");
                                            int nights = IntegerArgumentType.getInteger(ctx, "nights");
                                            NightDangerSystem.setForcedNights(target, nights);
                                            ctx.getSource().sendFeedback(
                                                    () -> Text.literal("[MDN] Forced nights for " + target.getName().getString() + ": " + nights),
                                                    true
                                            );
                                            return 1;
                                        }))))
                .then(CommandManager.literal("clear_nights")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(ctx -> {
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "player");
                                    NightDangerSystem.clearForcedNights(target);
                                    ctx.getSource().sendFeedback(
                                            () -> Text.literal("[MDN] Forced nights cleared for " + target.getName().getString()),
                                            true
                                    );
                                    return 1;
                                })))
                .then(CommandManager.literal("debug_footstep")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(ctx -> {
                            ServerPlayerEntity self = ctx.getSource().getPlayerOrThrow();
                            NightDangerSystem.playFootstepBehind(self);
                            ctx.getSource().sendFeedback(() -> Text.literal("[MDN] Footstep played behind you."), false);
                            return 1;
                        })
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(ctx -> {
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "player");
                                    NightDangerSystem.playFootstepBehind(target);
                                    ctx.getSource().sendFeedback(
                                            () -> Text.literal("[MDN] Footstep played behind " + target.getName().getString()),
                                            false
                                    );
                                    return 1;
                                })))
                .then(CommandManager.literal("debug_spawn")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("type", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayerEntity self = ctx.getSource().getPlayerOrThrow();
                                    return spawnDebug(ctx.getSource(), self, StringArgumentType.getString(ctx, "type"));
                                })
                                .then(CommandManager.argument("player", EntityArgumentType.player())
                                        .executes(ctx -> {
                                            ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "player");
                                            return spawnDebug(ctx.getSource(), target, StringArgumentType.getString(ctx, "type"));
                                        }))))
                .then(CommandManager.literal("debug_refresh")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(ctx -> refreshDebug(ctx.getSource(), ctx.getSource().getPlayerOrThrow()))
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(ctx -> refreshDebug(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "player")))))
                .then(CommandManager.literal("debug_probe")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(ctx -> probeDebug(ctx.getSource(), ctx.getSource().getPlayerOrThrow()))
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(ctx -> probeDebug(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "player"))))));
    }

    private static int showStatus(ServerCommandSource source, ServerPlayerEntity player) {
        int nights = NightDangerSystem.getSleepDebtNights(player);
        boolean forced = NightDangerSystem.hasForcedNights(player);
        int moonPhase = player.getServerWorld().getMoonPhase();
        float moonSize = player.getServerWorld().getMoonSize();
        source.sendFeedback(
                () -> Text.literal(
                        "[MDN] " + player.getName().getString()
                                + " | nightsWithoutSleep=" + nights
                                + (forced ? " (forced)" : "")
                                + " | moonPhase=" + moonPhase
                                + " | moonSize=" + String.format(java.util.Locale.ROOT, "%.2f", moonSize)
                ),
                false
        );
        return 1;
    }

    private static int spawnDebug(ServerCommandSource source, ServerPlayerEntity target, String type) {
        MobEntity mob = NightDangerSystem.debugSpawn(target, type);
        if (mob == null) {
            source.sendError(Text.literal("[MDN] Unknown type. Use: stalker | hunter | brute"));
            return 0;
        }
        source.sendFeedback(
                () -> Text.literal("[MDN] Spawned " + mob.getType().getName().getString() + " near " + target.getName().getString()),
                true
        );
        return 1;
    }

    private static int refreshDebug(ServerCommandSource source, ServerPlayerEntity target) {
        int updated = NightDangerSystem.debugRefreshAround(target);
        source.sendFeedback(() -> Text.literal("[MDN] Refreshed hostiles around " + target.getName().getString() + ": " + updated), false);
        return 1;
    }

    private static int probeDebug(ServerCommandSource source, ServerPlayerEntity target) {
        var nearby = target.getServerWorld().getEntitiesByClass(
                HostileEntity.class,
                target.getBoundingBox().expand(24.0D, 12.0D, 24.0D),
                HostileEntity::isAlive
        );
        if (nearby.isEmpty()) {
            source.sendError(Text.literal("[MDN] No nearby hostile mobs to probe."));
            return 0;
        }
        HostileEntity hostile = nearby.get(0);
        source.sendFeedback(() -> Text.literal(
                "[MDN] Probe " + hostile.getType().getName().getString()
                        + " | HP=" + String.format(java.util.Locale.ROOT, "%.1f/%.1f", hostile.getHealth(), hostile.getMaxHealth())
                        + " | DMG=" + String.format(java.util.Locale.ROOT, "%.2f", hostile.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE))
                        + " | SPD=" + String.format(java.util.Locale.ROOT, "%.3f", hostile.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED))
                        + " | RNG=" + String.format(java.util.Locale.ROOT, "%.2f", hostile.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE))
        ), false);
        return 1;
    }
}
