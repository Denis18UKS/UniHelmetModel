package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class NpcScaleCommand {
    private NpcScaleCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("npcscale")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("set")
                                .then(CommandManager.argument("scale", FloatArgumentType.floatArg(0.1F, 5.0F))
                                        .executes(ctx -> {
                                            StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                            float scale = FloatArgumentType.getFloat(ctx, "scale");
                                            EntityAttributeInstance attr = npc.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
                                            if (attr == null) {
                                                ctx.getSource().sendMessage(Text.literal("[NPC Scale] attribute missing"));
                                                return 0;
                                            }
                                            attr.setBaseValue(scale);
                                            ctx.getSource().sendMessage(Text.literal("[NPC Scale] "
                                                    + npc.getName().getString() + " -> " + scale));
                                            return 1;
                                        })))
                        .then(CommandManager.literal("get")
                                .executes(ctx -> {
                                    StorySteveNpcEntity npc = getLookedAtNpc(ctx.getSource());
                                    EntityAttributeInstance attr = npc.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
                                    double scale = attr == null ? 1.0 : attr.getBaseValue();
                                    ctx.getSource().sendMessage(Text.literal("[NPC Scale] "
                                            + npc.getName().getString() + " = " + scale));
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
