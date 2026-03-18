package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.client.PlayerVisibilityClientState;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void uni_workwear_models$hidePlayerShadow(MatrixStack matrices,
                                                             VertexConsumerProvider vertexConsumers,
                                                             Entity entity,
                                                             float opacity,
                                                             float tickDelta,
                                                             WorldView world,
                                                             float radius,
                                                             CallbackInfo ci) {
        if (entity instanceof PlayerEntity player && !PlayerVisibilityClientState.isVisible(player.getUuid())) {
            ci.cancel();
        }
    }
}
