package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.entities.EgyptNpcEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class EgyptGuardConeRenderMixin {

    private static final DustParticleEffect RED_CONE_PARTICLE = new DustParticleEffect(new Vector3f(1.0F, 0.08F, 0.08F), 1.15F);

    @Inject(method = "render", at = @At("TAIL"))
    private void uni_workwear_models$renderEgyptCones(RenderTickCounter tickCounter,
                                                       boolean renderBlockOutline,
                                                       Camera camera,
                                                       GameRenderer gameRenderer,
                                                       LightmapTextureManager lightmapTextureManager,
                                                       Matrix4f positionMatrix,
                                                       Matrix4f projectionMatrix,
                                                       CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        if (world == null || camera == null) {
            return;
        }

        Vec3d camPos = camera.getPos();
        Box search = new Box(
                camPos.x - 48.0D, camPos.y - 24.0D, camPos.z - 48.0D,
                camPos.x + 48.0D, camPos.y + 24.0D, camPos.z + 48.0D
        );

        float tickDelta = tickCounter.getTickDelta(false);
        for (EgyptNpcEntity guard : world.getEntitiesByClass(EgyptNpcEntity.class, search, e -> e.isAlive() && e.shouldRenderVisionCone())) {
            spawnConeParticles(world, guard, tickDelta);
        }
    }

    private static void spawnConeParticles(ClientWorld world, EgyptNpcEntity guard, float tickDelta) {
        Vec3d pos = guard.getLerpedPos(tickDelta);
        float yaw = MathHelper.lerpAngleDegrees(tickDelta, guard.prevYaw, guard.getYaw());
        double yawRad = Math.toRadians(yaw);
        double y = pos.y + 0.08D;
        double range = EgyptNpcEntity.VIEW_RANGE;
        double half = EgyptNpcEntity.VIEW_HALF_ANGLE_DEG;

        // Slightly shift the cone origin forward so the border sticks to the guard orientation.
        double baseX = pos.x + (-Math.sin(yawRad)) * 0.35D;
        double baseZ = pos.z + (Math.cos(yawRad)) * 0.35D;

        for (double dist = 0.5D; dist <= range; dist += 0.5D) {
            spawnPoint(world, baseX, baseZ, yawRad - Math.toRadians(half), dist, y);
            spawnPoint(world, baseX, baseZ, yawRad + Math.toRadians(half), dist, y);
        }

        for (double deg = -half; deg <= half; deg += 4.0D) {
            spawnPoint(world, baseX, baseZ, yawRad + Math.toRadians(deg), range, y);
        }

        for (double dist = 1.0D; dist < range; dist += 1.0D) {
            for (double deg = -half + 10.0D; deg <= half - 10.0D; deg += 16.0D) {
                spawnPoint(world, baseX, baseZ, yawRad + Math.toRadians(deg), dist, y);
            }
        }
    }

    private static void spawnPoint(ClientWorld world, double baseX, double baseZ, double angle, double dist, double y) {
        double px = baseX + (-Math.sin(angle)) * dist;
        double pz = baseZ + (Math.cos(angle)) * dist;
        world.addImportantParticle(RED_CONE_PARTICLE, px, y, pz, 0.0D, 0.0D, 0.0D);
    }
}
