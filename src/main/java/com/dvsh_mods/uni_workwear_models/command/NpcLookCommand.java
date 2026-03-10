package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class NpcLookCommand {
    private NpcLookCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("npclook")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("on")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    npc.setLookEnabled(true);
                                    ctx.getSource().sendMessage(Text.literal("[NPC Look] "
                                            + npcId(npc) + " enabled = true range=" + npc.lookRange()));
                                    return 1;
                                })
                                .then(CommandManager.argument("range", FloatArgumentType.floatArg(1.0F, 64.0F))
                                        .executes(ctx -> {
                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                            float range = FloatArgumentType.getFloat(ctx, "range");
                                            npc.setLookRange(range);
                                            npc.setLookEnabled(true);
                                            ctx.getSource().sendMessage(Text.literal("[NPC Look] "
                                                    + npcId(npc) + " enabled = true range=" + npc.lookRange()));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("off")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    npc.setLookEnabled(false);
                                    ctx.getSource().sendMessage(Text.literal("[NPC Look] "
                                            + npcId(npc) + " enabled = false"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("range")
                                .then(CommandManager.argument("range", FloatArgumentType.floatArg(1.0F, 64.0F))
                                        .executes(ctx -> {
                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                            float range = FloatArgumentType.getFloat(ctx, "range");
                                            npc.setLookRange(range);
                                            ctx.getSource().sendMessage(Text.literal("[NPC Look] "
                                                    + npcId(npc) + " range = " + npc.lookRange()));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("status")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    ctx.getSource().sendMessage(Text.literal("[NPC Look] " + npcId(npc)
                                            + " enabled=" + npc.isLookEnabled()
                                            + " range=" + npc.lookRange()));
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

    private static String npcId(StorySteveNpcEntity npc) {
        String typePath = Registries.ENTITY_TYPE.getId(npc.getType()).getPath();
        return npc.getName().getString() + " (" + typePath + " " + npc.getUuidAsString() + ")";
    }
}
