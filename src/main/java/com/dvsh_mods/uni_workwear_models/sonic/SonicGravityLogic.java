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
    private static final double MIN_SPEED_FOR_SURFACE_GRAVITY = 0.28D;

    private SonicGravityLogic() {
    }

    public static boolean hasSonicHair(PlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.HEAD).getItem() instanceof SonicHairItem;
    }

    public static Direction resolveGravityDirection(PlayerEntity player) {
        if (!hasSonicHair(player)) {
            return Direction.DOWN;
        }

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

    private static boolean hasSolidCeiling(World world, PlayerEntity player) {
        BlockPos base = BlockPos.ofFloored(player.getX(), player.getBoundingBox().maxY + 0.12D, player.getZ());
        int[][] offsets = new int[][] { { 0, 0 }, { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        for (int[] offset : offsets) {
            BlockPos pos = base.add(offset[0], 0, offset[1]);
            if (world.getBlockState(pos).isSolidBlock(world, pos)) {
                return true;
            }
        }
        return false;
    }

    private static Direction findClosestSolidWall(World world, PlayerEntity player) {
        Vec3d look = player.getRotationVec(1.0F);
        Vec3d lookFlat = new Vec3d(look.x, 0.0D, look.z);
        if (lookFlat.lengthSquared() > 0.0001D)
            lookFlat = lookFlat.normalize();

        BlockPos center = BlockPos.ofFloored(player.getX(), player.getY() + 0.6D, player.getZ());
        Direction best = null;
        double bestScore = 0.0D;

        for (Direction direction : new Direction[] { Direction.NORTH, Direction.SOUTH, Direction.WEST,
                Direction.EAST }) {
            int contacts = 0;
            for (int y = 0; y <= 1; y++) {
                BlockPos check = center.up(y).offset(direction);
                if (world.getBlockState(check).isSolidBlock(world, check))
                    contacts++;
            }
            if (contacts == 0)
                continue;

            Vec3d dirVec = new Vec3d(direction.getOffsetX(), 0.0D, direction.getOffsetZ());
            double facing = lookFlat.lengthSquared() < 0.0001D ? 0.0D : Math.max(0.0D, lookFlat.dotProduct(dirVec));
            double score = contacts * 2.0D + facing;
            if (score > bestScore) {
                bestScore = score;
                best = direction;
            }
        }
        return best;
    }
}