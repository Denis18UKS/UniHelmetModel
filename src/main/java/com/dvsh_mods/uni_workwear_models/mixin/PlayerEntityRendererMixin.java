package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.client.sonic.SonicSurfaceClientState;
import com.dvsh_mods.uni_workwear_models.client.CameraHudClientState;
import com.dvsh_mods.uni_workwear_models.client.PlayerVisibilityClientState;
import com.dvsh_mods.uni_workwear_models.skin.SkinManager;
import com.dvsh_mods.uni_workwear_models.sonic.SonicGravityLogic;
import com.dvsh_mods.uni_workwear_models.util.RoleStorage;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.VertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void uni_workwear_models$hideLocalPlayerInCamera(AbstractClientPlayerEntity player,
                                                             float entityYaw,
                                                             float tickDelta,
                                                             MatrixStack matrices,
                                                             VertexConsumerProvider vertexConsumers,
                                                             int light,
                                                             CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!PlayerVisibilityClientState.isVisible(player.getUuid())) {
            ci.cancel();
            return;
        }
        if (client.player == null || player != client.player) {
            return;
        }
        if (CameraHudClientState.isCameraViewActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "getTexture(Lnet/minecraft/client/network/AbstractClientPlayerEntity;)Lnet/minecraft/util/Identifier;", at = @At("HEAD"), cancellable = true)
    private void onGetTexture(AbstractClientPlayerEntity player, CallbackInfoReturnable<Identifier> cir) {
        String playerRole = RoleStorage.getPlayerRole(player.getUuid());
        if (playerRole == null) return;

        Identifier customTexture = SkinManager.getSkinTexture(player.getUuid(), playerRole);
        if (customTexture != null) {
            cir.setReturnValue(customTexture);
        }
    }

    @Inject(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V", at = @At("TAIL"))
    private void uni_workwear_models$applySonicBodyRoll(AbstractClientPlayerEntity player,
                                                         MatrixStack matrices,
                                                         float animationProgress,
                                                         float bodyYaw,
                                                         float tickDelta,
                                                         float scale,
                                                         CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || player != client.player) return;

        if (!SonicSurfaceClientState.isOnCurve()) {
            Direction gravityDirection = SonicSurfaceClientState.getCurrentGravityDirection();
            if (gravityDirection != Direction.DOWN) {
                matrices.multiply(SonicGravityLogic.getCameraRotationQuaternion(gravityDirection));
            }
            return;
        }

        float roll = SonicSurfaceClientState.getLerpedRoll(tickDelta);
        if (Math.abs(roll) > 0.01F) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(roll));
        }

        float pitch = SonicSurfaceClientState.getLerpedPitch(tickDelta);
        if (Math.abs(pitch) > 0.01F) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
        }
    }
}
