package com.dvsh_mods.uni_workwear_models.story;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.joml.Vector3f;

import java.util.List;

public final class StoryTriggerRenderer {
    private static boolean initialized = false;

    private StoryTriggerRenderer() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ServerTickEvents.END_SERVER_TICK.register(StoryTriggerRenderer::tick);
    }

    private static void tick(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        if (world == null || world.getTime() % 10L != 0L) {
            return;
        }

        StoryTriggerState state = StoryTriggerState.get(world);
        if (!state.visualizationEnabled()) {
            return;
        }

        for (StoryTrigger trigger : state.all()) {
            if (!trigger.visible()) {
                continue;
            }
            render(world, trigger);
        }
    }

    private static void render(ServerWorld world, StoryTrigger trigger) {
        switch (trigger.mode()) {
            case POINT -> renderPoint(world, trigger.min());
            case AREA -> renderArea(world, trigger.min(), trigger.max());
            case ROUTE -> renderRoute(world, trigger.routePoints());
        }
    }

    private static void renderPoint(ServerWorld world, BlockPos pos) {
        world.spawnParticles(new DustParticleEffect(new Vector3f(0.2F, 0.9F, 1.0F), 1.0F),
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.18, 0.18, 0.18, 0.0);
    }

    private static void renderArea(ServerWorld world, BlockPos min, BlockPos max) {
        for (double x = min.getX(); x <= max.getX() + 1.0; x += 0.5) {
            spawnEdge(world, x, min.getY(), min.getZ());
            spawnEdge(world, x, min.getY(), max.getZ() + 1.0);
            spawnEdge(world, x, max.getY() + 1.0, min.getZ());
            spawnEdge(world, x, max.getY() + 1.0, max.getZ() + 1.0);
        }
        for (double y = min.getY(); y <= max.getY() + 1.0; y += 0.5) {
            spawnEdge(world, min.getX(), y, min.getZ());
            spawnEdge(world, min.getX(), y, max.getZ() + 1.0);
            spawnEdge(world, max.getX() + 1.0, y, min.getZ());
            spawnEdge(world, max.getX() + 1.0, y, max.getZ() + 1.0);
        }
        for (double z = min.getZ(); z <= max.getZ() + 1.0; z += 0.5) {
            spawnEdge(world, min.getX(), min.getY(), z);
            spawnEdge(world, max.getX() + 1.0, min.getY(), z);
            spawnEdge(world, min.getX(), max.getY() + 1.0, z);
            spawnEdge(world, max.getX() + 1.0, max.getY() + 1.0, z);
        }
    }

    private static void renderRoute(ServerWorld world, List<BlockPos> points) {
        for (BlockPos point : points) {
            renderPoint(world, point);
        }
        for (int i = 0; i < points.size() - 1; i++) {
            BlockPos start = points.get(i);
            BlockPos end = points.get(i + 1);
            int steps = Math.max(4, (int) Math.ceil(Math.sqrt(start.getSquaredDistance(end))));
            for (int step = 0; step <= steps; step++) {
                double t = step / (double) steps;
                double x = start.getX() + 0.5 + (end.getX() - start.getX()) * t;
                double y = start.getY() + 0.5 + (end.getY() - start.getY()) * t;
                double z = start.getZ() + 0.5 + (end.getZ() - start.getZ()) * t;
                world.spawnParticles(ParticleTypes.END_ROD, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }

    private static void spawnEdge(ServerWorld world, double x, double y, double z) {
        world.spawnParticles(ParticleTypes.WAX_ON, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
    }
}
