package com.dvsh_mods.uni_workwear_models.client.sonic;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class SonicSurfaceClientState {
    private static float currentRollDeg = 0.0F;
    private static float targetRollDeg = 0.0F;

    private SonicSurfaceClientState() {
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            reset();
            return;
        }

        if (!(player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof SonicHairItem) || !player.isSprinting()) {
            targetRollDeg = 0.0F;
            smooth();
            return;
        }

        World world = player.getWorld();
        Vec3d velocity = player.getVelocity();
        double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);

        if (horizontalSpeed < 0.25D) {
            targetRollDeg = 0.0F;
            smooth();
            return;
        }

        if (!player.isOnGround() && hasSolidCeiling(world, player)) {
            targetRollDeg = 180.0F;
        } else if (!player.isOnGround() && player.horizontalCollision) {
            float side = player.input != null ? player.input.movementSideways : 0.0F;
            targetRollDeg = side < 0.0F ? -90.0F : 90.0F;
        } else {
            targetRollDeg = 0.0F;
        }

        smooth();
    }

    public static float getCurrentRollDeg() {
        return currentRollDeg;
    }

    private static void smooth() {
        currentRollDeg += (targetRollDeg - currentRollDeg) * 0.25F;
        if (Math.abs(targetRollDeg - currentRollDeg) < 0.5F) {
            currentRollDeg = targetRollDeg;
        }
    }

    private static boolean hasSolidCeiling(World world, ClientPlayerEntity player) {
        BlockPos base = BlockPos.ofFloored(player.getX(), player.getBoundingBox().maxY + 0.12D, player.getZ());
        int[][] offsets = new int[][]{
                {0, 0},
                {1, 0},
                {-1, 0},
                {0, 1},
                {0, -1}
        };

        for (int[] offset : offsets) {
            BlockPos pos = base.add(offset[0], 0, offset[1]);
            BlockState state = world.getBlockState(pos);
            if (state.isSolidBlock(world, pos)) {
                return true;
            }
        }
        return false;
    }

    private static void reset() {
        currentRollDeg = 0.0F;
        targetRollDeg = 0.0F;
    }
}
