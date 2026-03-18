package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.story.StoryAppliedAnimationState;
import com.dvsh_mods.uni_workwear_models.story.StoryAnimationBinding;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import java.util.List;

public final class NpcAnimAllCommand {
    private NpcAnimAllCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("npcanim")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("all")
                        .then(CommandManager.literal("set")
                                .then(CommandManager.argument("animation", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String animation = StringArgumentType.getString(ctx, "animation");
                                            StoryAppliedAnimationState state = StoryAppliedAnimationState.get(ctx.getSource().getWorld());
                                            StoryAnimationBinding binding = new StoryAnimationBinding(
                                                    "all_npc",
                                                    "all_npc",
                                                    "-",
                                                    "all_npc",
                                                    animation,
                                                    true,
                                                    0,
                                                    ""
                                            );
                                            state.replaceForEntity("all_npc", List.of(binding));
                                            ctx.getSource().sendMessage(Text.literal("[NPC Anim] all -> " + animation));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("clear")
                                .executes(ctx -> {
                                    StoryAppliedAnimationState state = StoryAppliedAnimationState.get(ctx.getSource().getWorld());
                                    state.replaceForEntity("all_npc", List.of());
                                    ctx.getSource().sendMessage(Text.literal("[NPC Anim] all cleared"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("get")
                                .executes(ctx -> {
                                    StoryAppliedAnimationState state = StoryAppliedAnimationState.get(ctx.getSource().getWorld());
                                    var existing = state.byEntity("all_npc");
                                    String value = existing.isEmpty() ? "-" : existing.iterator().next().animationName();
                                    ctx.getSource().sendMessage(Text.literal("[NPC Anim] all = " + value));
                                    return 1;
                                }))));
    }
}
