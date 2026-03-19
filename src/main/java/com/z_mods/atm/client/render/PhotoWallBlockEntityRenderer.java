package com.z_mods.atm.client.render;

import com.z_mods.atm.block.PhotoWallBlock;
import com.z_mods.atm.block.entity.PhotoWallBlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

public class PhotoWallBlockEntityRenderer implements BlockEntityRenderer<PhotoWallBlockEntity> {
    private static final float[] X_OFFSETS = {-0.23F, 0.23F, -0.23F};
    private static final float[] Y_OFFSETS = {0.23F, 0.0F, -0.23F};

    public PhotoWallBlockEntityRenderer(BlockEntityRendererFactory.Context ignoredContext) {
    }

    @Override
    public void render(PhotoWallBlockEntity entity,
                       float tickDelta,
                       MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers,
                       int light,
                       int overlay) {
        Direction facing = entity.getCachedState().get(PhotoWallBlock.FACING);

        matrices.push();
        matrices.translate(0.5F, 0.5F, 0.5F);
        rotateToFacing(matrices, facing);
        matrices.translate(0.0F, 0.0F, 0.492F);

        for (int i = 0; i < entity.getPhotos().size(); i++) {
            ItemStack stack = entity.getPhotos().get(i);
            if (stack.isEmpty()) {
                continue;
            }
            matrices.push();
            matrices.translate(X_OFFSETS[i], Y_OFFSETS[i], 0.001F * i);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
            matrices.scale(0.34F, 0.34F, 0.05F);
            PrintedPhotoRenderer.INSTANCE.render(stack, matrices, vertexConsumers, light, overlay);
            matrices.pop();
        }

        matrices.pop();
    }

    @Override
    public boolean rendersOutsideBoundingBox(PhotoWallBlockEntity blockEntity) {
        return true;
    }

    private static void rotateToFacing(MatrixStack matrices, Direction facing) {
        switch (facing) {
            case NORTH -> {
            }
            case SOUTH -> matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
            case WEST -> matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
            case EAST -> matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F));
            default -> {
            }
        }
    }
}
