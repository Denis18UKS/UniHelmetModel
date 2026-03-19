package com.z_mods.atm.mixin;

import com.z_mods.atm.client.StoryDialogColorPickerScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenBlurMixin {
    @Shadow
    protected int width;
    @Shadow
    protected int height;

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void atm$disableBlurForColorPicker(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if ((Object) this instanceof StoryDialogColorPickerScreen) {
            context.fill(0, 0, width, height, 0xFF0F0F0F);
            ci.cancel();
        }
    }
}
