package com.z_mods.atm.mixin;

import com.z_mods.atm.client.sonic.SonicSurfaceClientState;
import com.z_mods.atm.client.CameraHudClientState;
import com.z_mods.atm.client.GhostMaterializationClientState;
import com.z_mods.atm.client.PlayerVisibilityClientState;
import com.z_mods.atm.sonic.SonicGravityLogic;
import com.z_mods.atm.util.RoleStorage;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.render.VertexConsumerProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void atm$hideLocalPlayerInCamera(AbstractClientPlayerEntity player,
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

        String role = RoleStorage.getPlayerRole(player.getUuid());
        if ("ghost".equalsIgnoreCase(role) && (client.player == null || player != client.player)
                && !GhostMaterializationClientState.isMaterialized(player.getUuid())) {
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

    @Inject(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V", at = @At("TAIL"))
    private void atm$applySonicBodyRoll(AbstractClientPlayerEntity player,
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
