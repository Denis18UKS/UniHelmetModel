package com.dvsh_mods.uni_workwear_models.command;

import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.ItemStackArgumentType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class NpcHeadCommand {
    private NpcHeadCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        var root = CommandManager.literal("npchead")
                .requires(source -> source.hasPermissionLevel(2));

        root.then(CommandManager.literal("set")
                .then(CommandManager.argument("item", ItemStackArgumentType.itemStack(registryAccess))
                        .executes(ctx -> setHead(ctx, getLookedAtNpc(ctx.getSource()))))
                .then(CommandManager.argument("entity", EntityArgumentType.entity())
                        .then(CommandManager.argument("item", ItemStackArgumentType.itemStack(registryAccess))
                                .executes(ctx -> setHead(ctx, requireNpc(
                                        EntityArgumentType.getEntity(ctx, "entity")))))));

        root.then(CommandManager.literal("clear")
                .executes(ctx -> clearHead(ctx, getLookedAtNpc(ctx.getSource())))
                .then(CommandManager.argument("entity", EntityArgumentType.entity())
                        .executes(ctx -> clearHead(ctx, requireNpc(
                                EntityArgumentType.getEntity(ctx, "entity"))))));

        dispatcher.register(root);
    }

    private static int setHead(CommandContext<ServerCommandSource> ctx, StorySteveNpcEntity npc) throws CommandSyntaxException {
        ItemStack stack = ItemStackArgumentType.getItemStackArgument(ctx, "item").createStack(1, false);
        npc.equipStack(EquipmentSlot.HEAD, stack);
        ctx.getSource().sendMessage(Text.literal("[NPC Head] " + npc.getName().getString() + " -> "
                + stack.getItem().getName().getString()));
        return 1;
    }

    private static int clearHead(CommandContext<ServerCommandSource> ctx, StorySteveNpcEntity npc) {
        npc.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
        ctx.getSource().sendMessage(Text.literal("[NPC Head] " + npc.getName().getString() + " cleared"));
        return 1;
    }

    private static StorySteveNpcEntity requireNpc(net.minecraft.entity.Entity entity) throws CommandSyntaxException {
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
}
