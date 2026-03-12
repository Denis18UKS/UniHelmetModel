package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.network.StartTransitionPayload;
import com.dvsh_mods.uni_workwear_models.story.StoryTeleportFadeState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerTeleportFadeMixin {
    private static final int FADE_TICKS = 40;

    @Inject(method = "teleport(Lnet/minecraft/server/world/ServerWorld;DDDLjava/util/Set;FF)Z", at = @At("HEAD"))
    private void uwm$fadeTeleport(ServerWorld world, double x, double y, double z,
                                  Set<PositionFlag> flags, float yaw, float pitch,
                                  CallbackInfoReturnable<Boolean> cir) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        if (!StoryTeleportFadeState.get(world).isEnabled()) {
            return;
        }
        ServerPlayNetworking.send(player, new StartTransitionPayload(FADE_TICKS, false, true));
    }

    @Inject(method = "teleport(Lnet/minecraft/server/world/ServerWorld;DDDFF)V", at = @At("HEAD"))
    private void uwm$fadeTeleportSimple(ServerWorld world, double x, double y, double z,
                                        float yaw, float pitch, CallbackInfo ci) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        if (!StoryTeleportFadeState.get(world).isEnabled()) {
            return;
        }
        ServerPlayNetworking.send(player, new StartTransitionPayload(FADE_TICKS, false, true));
    }
}
