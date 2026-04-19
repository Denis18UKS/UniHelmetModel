package com.z_mods.atm.story;

import com.z_mods.atm.entities.ScarabeyEntity;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public final class ScarabKillSequenceController {
    private static final int LINE_DELAY_TICKS = 40;

    private static boolean initialized = false;
    private static final Set<RegistryKey<World>> triggeredWorlds = new HashSet<>();
    private static final List<PendingLine> pendingLines = new ArrayList<>();

    private ScarabKillSequenceController() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killedEntity) -> {
            if (!(world instanceof ServerWorld serverWorld)) {
                return;
            }
            if (!(killedEntity instanceof ScarabeyEntity)) {
                return;
            }
            if (!(entity instanceof ServerPlayerEntity player)) {
                return;
            }
            handleScarabKill(serverWorld, player);
        });

        ServerTickEvents.END_SERVER_TICK.register(ScarabKillSequenceController::tick);
    }

    private static void handleScarabKill(ServerWorld world, ServerPlayerEntity killer) {
        if (triggeredWorlds.add(world.getRegistryKey())) {
            queueDialog(world);
        }
    }

    private static void queueDialog(ServerWorld world) {
        long now = world.getTime();
        pendingLines.add(new PendingLine(world.getRegistryKey(), now, "System", "Scarab defeated."));
        pendingLines.add(new PendingLine(world.getRegistryKey(), now + LINE_DELAY_TICKS, "System", "Listen to the shell crack."));
        pendingLines.add(new PendingLine(world.getRegistryKey(), now + (LINE_DELAY_TICKS * 2L), "System", "A clean little victory."));
    }

    private static void tick(MinecraftServer server) {
        if (pendingLines.isEmpty()) {
            return;
        }
        Iterator<PendingLine> iterator = pendingLines.iterator();
        while (iterator.hasNext()) {
            PendingLine line = iterator.next();
            ServerWorld world = server.getWorld(line.worldKey());
            if (world == null) {
                iterator.remove();
                continue;
            }
            if (world.getTime() < line.fireTick()) {
                continue;
            }
            broadcastLine(world, line.speaker(), line.message());
            iterator.remove();
        }
    }

    private static void broadcastLine(ServerWorld world, String speaker, String message) {
        MutableText text = Text.literal("<" + speaker + "> ")
                .formatted(Formatting.GREEN)
                .append(Text.literal(message).formatted(Formatting.WHITE));
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.sendMessage(text, false);
        }
    }

    private record PendingLine(RegistryKey<World> worldKey, long fireTick, String speaker, String message) {
    }
}
