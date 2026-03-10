package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class NpcItemTransformCommand {
    private NpcItemTransformCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("npcitem")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("pos")
                                .then(CommandManager.argument("x", FloatArgumentType.floatArg(-2.0F, 2.0F))
                                        .then(CommandManager.argument("y", FloatArgumentType.floatArg(-2.0F, 2.0F))
                                                .then(CommandManager.argument("z", FloatArgumentType.floatArg(-2.0F, 2.0F))
                                                        .executes(ctx -> {
                                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                                            float x = FloatArgumentType.getFloat(ctx, "x");
                                                            float y = FloatArgumentType.getFloat(ctx, "y");
                                                            float z = FloatArgumentType.getFloat(ctx, "z");
                                                            npc.setItemPos(x, y, z);
                                                            ctx.getSource().sendMessage(Text.literal("[NPC Item] pos = "
                                                                    + x + " " + y + " " + z));
                                                            return 1;
                                                        })))))
                        .then(CommandManager.literal("rot")
                                .then(CommandManager.argument("x", FloatArgumentType.floatArg(-180.0F, 180.0F))
                                        .then(CommandManager.argument("y", FloatArgumentType.floatArg(-180.0F, 180.0F))
                                                .then(CommandManager.argument("z", FloatArgumentType.floatArg(-180.0F, 180.0F))
                                                        .executes(ctx -> {
                                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                                            float x = FloatArgumentType.getFloat(ctx, "x");
                                                            float y = FloatArgumentType.getFloat(ctx, "y");
                                                            float z = FloatArgumentType.getFloat(ctx, "z");
                                                            npc.setItemRot(x, y, z);
                                                            ctx.getSource().sendMessage(Text.literal("[NPC Item] rot = "
                                                                    + x + " " + y + " " + z));
                                                            return 1;
                                                        })))))
                        .then(CommandManager.literal("scale")
                                .then(CommandManager.argument("x", FloatArgumentType.floatArg(0.1F, 5.0F))
                                        .then(CommandManager.argument("y", FloatArgumentType.floatArg(0.1F, 5.0F))
                                                .then(CommandManager.argument("z", FloatArgumentType.floatArg(0.1F, 5.0F))
                                                        .executes(ctx -> {
                                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                                            float x = FloatArgumentType.getFloat(ctx, "x");
                                                            float y = FloatArgumentType.getFloat(ctx, "y");
                                                            float z = FloatArgumentType.getFloat(ctx, "z");
                                                            npc.setItemScale(x, y, z);
                                                            ctx.getSource().sendMessage(Text.literal("[NPC Item] scale = "
                                                                    + x + " " + y + " " + z));
                                                            return 1;
                                                        })))))
                        .then(CommandManager.literal("mirror")
                                .then(CommandManager.argument("x", BoolArgumentType.bool())
                                        .then(CommandManager.argument("y", BoolArgumentType.bool())
                                                .then(CommandManager.argument("z", BoolArgumentType.bool())
                                                        .executes(ctx -> {
                                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                                            boolean x = BoolArgumentType.getBool(ctx, "x");
                                                            boolean y = BoolArgumentType.getBool(ctx, "y");
                                                            boolean z = BoolArgumentType.getBool(ctx, "z");
                                                            npc.setItemMirror(x, y, z);
                                                            ctx.getSource().sendMessage(Text.literal("[NPC Item] mirror = "
                                                                    + x + " " + y + " " + z));
                                                            return 1;
                                                        })))))
                        .then(CommandManager.literal("reset")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    npc.resetItemTransform();
                                    ctx.getSource().sendMessage(Text.literal("[NPC Item] transform reset"));
                                    return 1;
                                }))
                        .then(CommandManager.literal("show")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    ctx.getSource().sendMessage(Text.literal("[NPC Item] pos="
                                            + npc.itemPosX() + " " + npc.itemPosY() + " " + npc.itemPosZ()
                                            + " rot=" + npc.itemRotX() + " " + npc.itemRotY() + " " + npc.itemRotZ()
                                            + " scale=" + npc.itemScaleX() + " " + npc.itemScaleY() + " " + npc.itemScaleZ()
                                            + " mirror=" + npc.itemMirrorX() + " " + npc.itemMirrorY() + " " + npc.itemMirrorZ()));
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

