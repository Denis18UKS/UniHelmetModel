package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.ring.GertyRingCourseManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class RingTrailCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("ringtrail")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("on").executes(ctx -> {
                    GertyRingCourseManager.setActive(ctx.getSource().getServer(), true);
                    ctx.getSource().sendMessage(Text.literal("[Rings] Trail ON"));
                    return 1;
                }))
                .then(CommandManager.literal("off").executes(ctx -> {
                    GertyRingCourseManager.setActive(ctx.getSource().getServer(), false);
                    ctx.getSource().sendMessage(Text.literal("[Rings] Trail OFF"));
                    return 1;
                }))
                .then(CommandManager.literal("status").executes(ctx -> {
                    ctx.getSource().sendMessage(Text.literal("[Rings] Trail: " + (GertyRingCourseManager.isActive() ? "ON" : "OFF")));
                    return 1;
                }))
                .executes(ctx -> {
                    boolean next = !GertyRingCourseManager.isActive();
                    GertyRingCourseManager.setActive(ctx.getSource().getServer(), next);
                    ctx.getSource().sendMessage(Text.literal("[Rings] Trail: " + (next ? "ON" : "OFF")));
                    return 1;
                }));
    }
}
