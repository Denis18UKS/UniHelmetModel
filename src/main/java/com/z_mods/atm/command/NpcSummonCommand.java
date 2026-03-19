package com.z_mods.atm.command;

import com.z_mods.atm.entities.StorySteveNpcEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.Vec3ArgumentType;
import net.minecraft.command.argument.RegistryEntryReferenceArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;

public final class NpcSummonCommand {
    private NpcSummonCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
                CommandManager.literal("npcsummon")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("entity",
                                        RegistryEntryReferenceArgumentType.registryEntry(registryAccess, RegistryKeys.ENTITY_TYPE))
                                .then(CommandManager.argument("pos", Vec3ArgumentType.vec3())
                                        .executes(ctx -> summon(ctx, null))
                                        .then(CommandManager.argument("id", StringArgumentType.word())
                                                .executes(ctx -> summon(ctx, StringArgumentType.getString(ctx, "id"))))))
        );
    }

    private static int summon(CommandContext<ServerCommandSource> ctx, String customId) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerWorld world = source.getWorld();
        Vec3d pos = Vec3ArgumentType.getVec3(ctx, "pos");
        RegistryEntry.Reference<EntityType<?>> entry =
                RegistryEntryReferenceArgumentType.getRegistryEntry(ctx, "entity", RegistryKeys.ENTITY_TYPE);
        EntityType<?> type = entry.value();

        Entity entity = type.create(world);
        if (entity == null) {
            source.sendError(Text.literal("[NPC Summon] РЅРµ СѓРґР°Р»РѕСЃСЊ СЃРѕР·РґР°С‚СЊ СЃСѓС‰РЅРѕСЃС‚СЊ."));
            return 0;
        }

        entity.refreshPositionAndAngles(pos.x, pos.y, pos.z, entity.getYaw(), entity.getPitch());
        if (entity instanceof MobEntity mob) {
            mob.initialize(world, world.getLocalDifficulty(BlockPos.ofFloored(pos)), SpawnReason.COMMAND, null);
        }
        if (customId != null && !customId.isBlank() && entity instanceof StorySteveNpcEntity npc) {
            npc.setCustomId(customId);
        }

        if (!world.spawnEntity(entity)) {
            source.sendError(Text.literal("[NPC Summon] РЅРµ СѓРґР°Р»РѕСЃСЊ Р·Р°СЃРїР°РІРЅРёС‚СЊ СЃСѓС‰РЅРѕСЃС‚СЊ."));
            return 0;
        }

        source.sendMessage(Text.literal("[NPC Summon] " + type.getTranslationKey()
                + (customId == null || customId.isBlank() ? "" : (" id=" + customId))));
        return 1;
    }
}
