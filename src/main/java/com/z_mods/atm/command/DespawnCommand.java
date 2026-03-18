package com.dvsh_mods.uni_workwear_models.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class DespawnCommand {
    public static final String NO_DESPAWN_TAG = "uni_no_despawn";

    private DespawnCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        var root = CommandManager.literal("despawn")
                .requires(source -> source.hasPermissionLevel(2));

        root.then(CommandManager.literal("on")
                .executes(ctx -> setNoDespawn(ctx, true, getLookedAtEntity(ctx.getSource())))
                .then(CommandManager.argument("entity", EntityArgumentType.entity())
                        .executes(ctx -> setNoDespawn(ctx, true,
                                EntityArgumentType.getEntity(ctx, "entity")))));

        root.then(CommandManager.literal("off")
                .executes(ctx -> setNoDespawn(ctx, false, getLookedAtEntity(ctx.getSource())))
                .then(CommandManager.argument("entity", EntityArgumentType.entity())
                        .executes(ctx -> setNoDespawn(ctx, false,
                                EntityArgumentType.getEntity(ctx, "entity")))));

        root.then(CommandManager.literal("status")
                .executes(ctx -> status(ctx, getLookedAtEntity(ctx.getSource())))
                .then(CommandManager.argument("entity", EntityArgumentType.entity())
                        .executes(ctx -> status(ctx,
                                EntityArgumentType.getEntity(ctx, "entity")))));

        dispatcher.register(root);
    }

    private static int setNoDespawn(CommandContext<ServerCommandSource> ctx, boolean enabled, Entity entity) {
        if (enabled) {
            entity.addCommandTag(NO_DESPAWN_TAG);
        } else {
            entity.removeCommandTag(NO_DESPAWN_TAG);
        }
        ctx.getSource().sendMessage(Text.literal("[Despawn] " + entity.getName().getString()
                + " keep=" + enabled));
        return 1;
    }

    private static int status(CommandContext<ServerCommandSource> ctx, Entity entity) {
        boolean enabled = entity.getCommandTags().contains(NO_DESPAWN_TAG);
        ctx.getSource().sendMessage(Text.literal("[Despawn] " + entity.getName().getString()
                + " keep=" + enabled));
        return 1;
    }

    private static Entity getLookedAtEntity(ServerCommandSource source) throws CommandSyntaxException {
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
                candidate -> candidate.isAlive() && candidate != player,
                maxDistance * maxDistance
        );

        if (hit == null) {
            throw EntityArgumentType.ENTITY_NOT_FOUND_EXCEPTION.create();
        }
        return hit.getEntity();
    }
}
