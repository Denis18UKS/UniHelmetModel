package com.dvsh_mods.uni_workwear_models.client.render;

import com.dvsh_mods.uni_workwear_models.client.model.StorySteveNpcModel;
import com.dvsh_mods.uni_workwear_models.entities.StorySteveNpcEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

public class StorySteveNpcRenderer extends GeoEntityRenderer<StorySteveNpcEntity> {
    public StorySteveNpcRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new StorySteveNpcModel());
        addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Override
            protected ItemStack getStackForBone(GeoBone bone, StorySteveNpcEntity animatable) {
                String name = bone.getName();
                if ("head".equals(name)) {
                    ItemStack head = animatable.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD);
                    return head.isEmpty() ? null : head;
                }
                if ("right_arm".equals(name) || "right_hand".equals(name)) {
                    return animatable.getMainHandStack().isEmpty() ? null : animatable.getMainHandStack();
                }
                if ("left_arm".equals(name) || "left_hand".equals(name)) {
                    return animatable.getOffHandStack().isEmpty() ? null : animatable.getOffHandStack();
                }
                return null;
            }

            @Override
            protected ModelTransformationMode getTransformTypeForStack(GeoBone bone, ItemStack stack, StorySteveNpcEntity animatable) {
                String name = bone.getName();
                if ("head".equals(name)) {
                    return ModelTransformationMode.HEAD;
                }
                if ("left_arm".equals(name) || "left_hand".equals(name)) {
                    return ModelTransformationMode.THIRD_PERSON_LEFT_HAND;
                }
                return ModelTransformationMode.THIRD_PERSON_RIGHT_HAND;
            }

            @Override
            protected void renderStackForBone(MatrixStack poseStack, GeoBone bone, ItemStack stack,
                                              StorySteveNpcEntity animatable, VertexConsumerProvider bufferSource,
                                              float partialTick, int packedLight, int packedOverlay) {
                String name = bone.getName();
                if (!"head".equals(name)) {
                    float mirrorX = animatable.itemMirrorX() ? -1.0F : 1.0F;
                    float mirrorY = animatable.itemMirrorY() ? -1.0F : 1.0F;
                    float mirrorZ = animatable.itemMirrorZ() ? -1.0F : 1.0F;
                    poseStack.translate(animatable.itemPosX(), animatable.itemPosY(), animatable.itemPosZ());
                    poseStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(animatable.itemRotX()));
                    poseStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(animatable.itemRotY()));
                    poseStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(animatable.itemRotZ()));
                    poseStack.scale(animatable.itemScaleX() * mirrorX,
                            animatable.itemScaleY() * mirrorY,
                            animatable.itemScaleZ() * mirrorZ);
                }

                LivingEntity living = animatable;
                ModelTransformationMode mode = getTransformTypeForStack(bone, stack, animatable);
                boolean leftHand = mode == ModelTransformationMode.THIRD_PERSON_LEFT_HAND;
                MinecraftClient.getInstance().getItemRenderer().renderItem(
                        living,
                        stack,
                        mode,
                        leftHand,
                        poseStack,
                        bufferSource,
                        living.getWorld(),
                        packedLight,
                        packedOverlay,
                        living.getId()
                );
            }
        });
    }
}
