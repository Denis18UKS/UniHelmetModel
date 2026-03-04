package com.dvsh_mods.uni_workwear_models.sonic;

import com.dvsh_mods.uni_workwear_models.armor.item.SonicHairItem;
import com.dvsh_mods.uni_workwear_models.block.SonicGravityPlateBlock;
import com.dvsh_mods.uni_workwear_models.init.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Quaternionf;

public final class SonicGravityLogic {
    private SonicGravityLogic() {
    }

    public static boolean hasSonicHair(PlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof SonicHairItem;
    }

    public static Direction resolveGravityDirection(PlayerEntity player) {
        if (!hasSonicHair(player)) return Direction.DOWN;

        World world = player.getWorld();

        Direction plateDirection = findGravityDirectionFromPlates(world, player);
        if (plateDirection != null) {
            return plateDirection;
        }

        return Direction.DOWN;
    }

    private static Direction findGravityDirectionFromPlates(World world, PlayerEntity player) {
        Box box = player.getBoundingBox().expand(0.05);

        BlockPos min = BlockPos.ofFloored(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.ofFloored(box.maxX, box.maxY, box.maxZ);

        for (BlockPos pos : BlockPos.iterate(min, max)) {
            BlockState state = world.getBlockState(pos);
            if (state.isOf(ModBlocks.SONIC_GRAVITY_PLATE)) {
                return state.get(SonicGravityPlateBlock.FACING).getOpposite();
            }
        }
        return null;
    }


    public static Vec3d vecWorldToPlayer(double x, double y, double z, Direction gravityDirection) {
        return switch (gravityDirection) {
            case DOWN -> new Vec3d(x, y, z);
            case UP -> new Vec3d(-x, -y, z);
            case NORTH -> new Vec3d(x, z, -y);
            case SOUTH -> new Vec3d(-x, -z, -y);
            case WEST -> new Vec3d(-z, x, -y);
            case EAST -> new Vec3d(z, -x, -y);
        };
    }

    public static Vec3d vecWorldToPlayer(Vec3d vec, Direction gravityDirection) {
        return vecWorldToPlayer(vec.x, vec.y, vec.z, gravityDirection);
    }

    public static Vec3d vecPlayerToWorld(double x, double y, double z, Direction gravityDirection) {
        return switch (gravityDirection) {
            case DOWN -> new Vec3d(x, y, z);
            case UP -> new Vec3d(-x, -y, z);
            case NORTH -> new Vec3d(x, -z, y);
            case SOUTH -> new Vec3d(-x, -z, -y);
            case WEST -> new Vec3d(y, -z, -x);
            case EAST -> new Vec3d(-y, -z, x);
        };
    }

    public static Vec3d vecPlayerToWorld(Vec3d vec, Direction gravityDirection) {
        return vecPlayerToWorld(vec.x, vec.y, vec.z, gravityDirection);
    }

    public static Quaternionf getCameraRotationQuaternion(Direction gravityDirection) {
        return switch (gravityDirection) {
            case DOWN -> new Quaternionf();
            case UP -> new Quaternionf().rotateZ((float) Math.toRadians(-180.0F));
            case NORTH -> new Quaternionf().rotateX((float) Math.toRadians(90.0F));
            case SOUTH -> new Quaternionf().rotateX((float) Math.toRadians(-90.0F));
            case WEST ->
                new Quaternionf().rotateX((float) Math.toRadians(90.0F)).rotateY((float) Math.toRadians(90.0F));
            case EAST ->
                new Quaternionf().rotateX((float) Math.toRadians(90.0F)).rotateY((float) Math.toRadians(-90.0F));
        };
    }

    public static float directionToRoll(Direction direction) {
        return switch (direction) {
            case UP -> 180.0F;
            case EAST, SOUTH -> -90.0F;
            case WEST, NORTH -> 90.0F;
            default -> 0.0F;
        };
    }
}
