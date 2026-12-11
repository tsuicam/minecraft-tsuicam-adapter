package io.github.tsuicam.minecraft.mixin;

import io.github.tsuicam.minecraft.client.FixedCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Visor sizes its third-person render target like the desktop window (or like the eyes when a shader pack is on).
 * tsuicam renders it at a fixed 1920x1080 instead, so window size and minimizing don't matter.
 */
@Mixin(targets = "org.vmstudio.visor.core.client.render.target.types.RenderTargetThird", remap = false)
public class ThirdPersonTargetMixin {
    @ModifyVariable(method = {"init", "resize"}, at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private int tsuicam$width(int width) {
        return FixedCamera.useFixedSize() ? FixedCamera.WIDTH : width;
    }

    @ModifyVariable(method = {"init", "resize"}, at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private int tsuicam$height(int height) {
        return FixedCamera.useFixedSize() ? FixedCamera.HEIGHT : height;
    }
}
