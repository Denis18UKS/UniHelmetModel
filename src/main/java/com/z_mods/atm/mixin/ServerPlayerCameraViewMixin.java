package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.network.CameraViewModePayload;
import com.dvsh_mods.uni_workwear_models.story.CameraViewState;
import com.dvsh_mods.uni_workwear_models.story.RecordedCutsceneRuntime;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerCameraViewMixin {
    private static final String CAMERA_TAG = "uni_cutscene_camera";

    @Inject(method = "tick", at = @At("TAIL"))
    private void uni_workwear_models$syncCameraViewState(CallbackInfo ci) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        Entity camera = player.getCameraEntity();
        boolean cameraActive = camera instanceof ArmorStandEntity stand
                && stand.getCommandTags().contains(CAMERA_TAG);

        if (cameraActive) {
            CameraViewState.ensureEnter(player);
            ServerPlayNetworking.send(player, new CameraViewModePayload(true, true));
            if (player.isSneaking() && !RecordedCutsceneRuntime.isPlaying()) {
                player.setCameraEntity(player);
                CameraViewState.exit(player);
                ServerPlayNetworking.send(player, new CameraViewModePayload(false, true));
            }
            return;
        }

        if (CameraViewState.hasSnapshot(player.getUuid())) {
            CameraViewState.exit(player);
            ServerPlayNetworking.send(player, new CameraViewModePayload(false, true));
        }
    }
}
