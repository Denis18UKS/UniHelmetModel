package com.dvsh_mods.uni_workwear_models.sonic.curve;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class LoopCurveRider {
    private final LoopCurve curve;
    private double progress = 0.0;
    private boolean active = true;

    public LoopCurveRider(LoopCurve curve) {
        this.curve = curve;
    }

    public void tick(PlayerEntity player) {
        if (!active)
            return;

        double totalLen = curve.getTotalLength();
        if (totalLen <= 0) {
            stop();
            return;
        }

        progress += curve.getSpeed() / totalLen;

        if (progress >= 1.0) {
            Vec3d lastTangent = curve.tangent(1.0);
            player.setVelocity(lastTangent.multiply(curve.getSpeed()));
            player.velocityModified = true;
            stop();
            return;
        }

        Vec3d newPos = curve.interpolate(progress);
        Vec3d tangent = curve.tangent(progress);

        player.setPosition(newPos);
        player.setVelocity(tangent.multiply(curve.getSpeed()));

        player.setYaw(curve.yaw(progress));
        player.setPitch(curve.pitch(progress));
        player.setHeadYaw(curve.yaw(progress));

        player.velocityModified = true;
        player.setNoGravity(true);
        player.fallDistance = 0;

        if (player.age % 2 == 0 && player.getWorld() instanceof net.minecraft.server.world.ServerWorld sw) {
            sw.spawnParticles(net.minecraft.particle.ParticleTypes.ELECTRIC_SPARK,
                    player.getX(), player.getY() + 0.5, player.getZ(), 3, 0.2, 0.2, 0.2, 0.05);
            if (player.age % 10 == 0) {
                sw.playSound(null, player.getX(), player.getY(), player.getZ(),
                        net.minecraft.sound.SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.3f, 1.5f);
            }
        }
    }

    public void stop() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }

    public LoopCurve getCurve() {
        return curve;
    }

    public double getProgress() {
        return progress;
    }
}
