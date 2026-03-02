package com.dvsh_mods.uni_workwear_models.client.sonic;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import com.dvsh_mods.uni_workwear_models.sonic.curve.LoopCurve;
import com.dvsh_mods.uni_workwear_models.client.sonic.LoopCurveDebugRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public final class SonicSurfaceClientState {
    private static float targetRollDeg = 0.0F;
    private static float currentRollDeg = 0.0F;
    private static float prevRollDeg = 0.0F;

    private static float targetPitchDeg = 0.0F;
    private static float currentPitchDeg = 0.0F;
    private static float prevPitchDeg = 0.0F;

    private static float targetYawDeg = 0.0F;
    private static float currentYawDeg = 0.0F;
    private static float prevYawDeg = 0.0F;

    private static String activeCurveName = "";
    private static float curveProgress = 0.0F;
    private static float prevCurveProgress = 0.0F;
    private static boolean onCurve = false;

    private SonicSurfaceClientState() {
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            reset();
            return;
        }

        if (!(player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof SonicHairItem)) {
            reset();
            return;
        }

        prevRollDeg = currentRollDeg;
        prevPitchDeg = currentPitchDeg;
        prevYawDeg = currentYawDeg;
        prevCurveProgress = curveProgress;

        if (onCurve) {
            LoopCurve curve = LoopCurveDebugRenderer.getCurve(activeCurveName);
            if (curve != null) {
                calculateCameraForCurve(curve, curveProgress);

                float speed = (float) curve.getSpeed();
                float length = (float) curve.getLength();
                if (length > 0) {
                    curveProgress += speed / length;
                }
            }
        } else {
            targetRollDeg = 0;
            targetPitchDeg = 0;
        }

        update();
    }

    public static void update() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null)
            return;

        if (!onCurve) {
            currentRollDeg = lerpDegrees(currentRollDeg, 0, 0.2F);
            currentPitchDeg = lerpDegrees(currentPitchDeg, 0, 0.2F);
            return;
        }

        currentRollDeg = lerpDegrees(currentRollDeg, targetRollDeg, 0.3F);
        currentPitchDeg = lerpDegrees(currentPitchDeg, targetPitchDeg, 0.3F);
        currentYawDeg = lerpDegrees(currentYawDeg, targetYawDeg, 0.3F);

        client.player.setYaw(currentYawDeg);
        client.player.setPitch(currentPitchDeg);
        client.player.setHeadYaw(currentYawDeg);
        client.player.setBodyYaw(currentYawDeg);
        client.player.prevBodyYaw = client.player.prevYaw;
    }

    public static void updateCurve(java.util.UUID playerId, String curveName, float progress) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null || !playerId.equals(player.getUuid()))
            return;

        if (curveName == null || curveName.isEmpty()) {
            onCurve = false;
            activeCurveName = "";
        } else {
            if (!onCurve || !activeCurveName.equals(curveName)) {
                prevCurveProgress = progress;
            }
            onCurve = true;
            activeCurveName = curveName;
            curveProgress = progress;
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

    private static float lerpDegrees(float start, float end, float pct) {
        return start + MathHelper.wrapDegrees(end - start) * pct;
    }

    public static boolean isOnCurve() {
        return onCurve;
    }

    public static String getActiveCurveName() {
        return activeCurveName;
    }

    private static void reset() {
        onCurve = false;
        activeCurveName = "";
        targetRollDeg = 0.0F;
        targetPitchDeg = 0.0F;
        targetYawDeg = 0.0F;
        currentRollDeg = 0.0F;
        prevRollDeg = 0.0F;
        currentPitchDeg = 0.0F;
        prevPitchDeg = 0.0F;
        currentYawDeg = 0.0F;
        prevYawDeg = 0.0F;
        curveProgress = 0.0F;
        prevCurveProgress = 0.0F;
    }
}
