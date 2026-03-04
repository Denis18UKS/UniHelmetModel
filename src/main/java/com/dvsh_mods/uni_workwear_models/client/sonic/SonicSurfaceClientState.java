package com.dvsh_mods.uni_workwear_models.client.sonic;

import com.dvsh_mods.uni_workwear_models.sonic.SonicGravityLogic;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurve;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class SonicSurfaceClientState {
    private static final int CURVE_SYNC_TIMEOUT_TICKS = 8;

    private static float targetRollDeg = 0.0F;
    private static float currentRollDeg = 0.0F;
    private static float prevRollDeg = 0.0F;

    private static float targetPitchDeg = 0.0F;
    private static float currentPitchDeg = 0.0F;
    private static float prevPitchDeg = 0.0F;

    private static float targetYawDeg = 0.0F;
    private static float currentYawDeg = 0.0F;
    private static float prevYawDeg = 0.0F;

    private static Direction currentGravityDirection = Direction.DOWN;

    private static String activeCurveName = "";
    private static float curveProgress = 0.0F;
    private static float prevCurveProgress = 0.0F;
    private static boolean onCurve = false;
    private static int ticksSinceCurveSync = 0;

    private SonicSurfaceClientState() {
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            reset();
            return;
        }

        prevRollDeg = currentRollDeg;
        prevPitchDeg = currentPitchDeg;
        prevYawDeg = currentYawDeg;
        prevCurveProgress = curveProgress;

        if (onCurve) {
            ticksSinceCurveSync++;
            if (ticksSinceCurveSync > CURVE_SYNC_TIMEOUT_TICKS) {
                forceExitCurveMode();
            }
        }

        if (onCurve) {
            LoopCurve curve = LoopCurveDebugRenderer.getCurve(activeCurveName);
            if (curve != null) {
                calculateCameraForCurve(curve, curveProgress);

                float speed = (float) curve.getSpeed();
                float length = (float) curve.getLength();
                if (length > 0) {
                    curveProgress += speed / length;
                }
            } else {
                forceExitCurveMode();
            }
        }

        if (!onCurve) {
            currentGravityDirection = SonicGravityLogic.resolveGravityDirection(player);
            targetRollDeg = SonicGravityLogic.directionToRoll(currentGravityDirection);
            targetPitchDeg = directionToPitch(currentGravityDirection);
            targetYawDeg = player.getYaw();
        }

        update();
    }

    public static void update() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        float smoothing = onCurve ? 0.30F : 0.22F;
        currentRollDeg = lerpDegrees(currentRollDeg, targetRollDeg, smoothing);
        currentPitchDeg = lerpDegrees(currentPitchDeg, targetPitchDeg, smoothing);
        currentYawDeg = lerpDegrees(currentYawDeg, targetYawDeg, smoothing);

        if (onCurve) {
            client.player.setYaw(currentYawDeg);
            client.player.setPitch(currentPitchDeg);
            client.player.setHeadYaw(currentYawDeg);
            client.player.setBodyYaw(currentYawDeg);
            client.player.prevBodyYaw = client.player.prevYaw;
        }
    }

    public static void updateCurve(java.util.UUID playerId, String curveName, float progress) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null || !playerId.equals(player.getUuid())) return;

        if (curveName == null || curveName.isEmpty()) {
            forceExitCurveMode();
        } else {
            if (!onCurve || !activeCurveName.equals(curveName)) {
                prevCurveProgress = progress;
            }
            onCurve = true;
            activeCurveName = curveName;
            curveProgress = progress;
            ticksSinceCurveSync = 0;
        }
    }

    public static void calculateCameraForCurve(LoopCurve curve, float progress) {
        Vec3d tangent = curve.tangent(progress);
        Vec3d up = curve.up(progress);

        targetYawDeg = curve.yaw(progress);
        targetPitchDeg = curve.pitch(progress);

        Vec3d forward = tangent.normalize();
        Vec3d right = forward.crossProduct(new Vec3d(0, 1, 0)).normalize();
        if (right.lengthSquared() < 0.001) {
            right = new Vec3d(1, 0, 0);
        }
        Vec3d trueUp = right.crossProduct(forward).normalize();
        double projectedX = up.dotProduct(right);
        double projectedY = up.dotProduct(trueUp);
        targetRollDeg = (float) Math.toDegrees(Math.atan2(projectedX, projectedY));
    }

    public static float getLerpedRoll(float tickDelta) {
        return MathHelper.lerp(tickDelta, prevRollDeg, currentRollDeg);
    }

    public static float getLerpedPitch(float tickDelta) {
        return MathHelper.lerp(tickDelta, prevPitchDeg, currentPitchDeg);
    }

    public static float getLerpedYaw(float tickDelta) {
        return MathHelper.lerpAngleDegrees(tickDelta, prevYawDeg, currentYawDeg);
    }

    public static Direction getCurrentGravityDirection() {
        return currentGravityDirection;
    }

    private static float directionToPitch(Direction direction) {
        return switch (direction) {
            case NORTH -> 90.0F;
            case SOUTH -> -90.0F;
            default -> 0.0F;
        };
    }

    private static float lerpDegrees(float start, float end, float pct) {
        return start + MathHelper.wrapDegrees(end - start) * pct;
    }

    public static boolean isOnCurve() {
        return onCurve;
    }

    public static String getActiveCurveName() {
        return activeCurveName;
    }

    public static void forceExitCurveMode() {
        onCurve = false;
        activeCurveName = "";
        curveProgress = 0.0F;
        prevCurveProgress = 0.0F;
        ticksSinceCurveSync = 0;
    }

    private static void reset() {
        forceExitCurveMode();
        currentGravityDirection = Direction.DOWN;
        targetRollDeg = 0.0F;
        targetPitchDeg = 0.0F;
        targetYawDeg = 0.0F;
        currentRollDeg = 0.0F;
        prevRollDeg = 0.0F;
        currentPitchDeg = 0.0F;
        prevPitchDeg = 0.0F;
        currentYawDeg = 0.0F;
        prevYawDeg = 0.0F;
    }
}
