package com.dvsh_mods.uni_workwear_models.mixin;

import com.dvsh_mods.uni_workwear_models.client.musicworld.MusicWorldController;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ServerWorld.class)
public class ServerWorldMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void musicWorld$tickBlocks(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        MusicWorldController.tickServerWorld((ServerWorld) (Object) this);
    }
}
