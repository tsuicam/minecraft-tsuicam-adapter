package io.github.tsuicam.minecraft.mixin;

import io.github.tsuicam.minecraft.client.FixedCamera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Visor projects the third-person pass with the window's aspect ratio. tsuicam always uses 16:9.
 * visor$passProjection is added to GameRenderer by Visor's own mixin, so this one must apply after it
 * (priority above the default 1000).
 */
@Mixin(value = GameRenderer.class, priority = 1500)
public class ThirdPersonProjectionMixin {
    @Inject(method = "visor$passProjection", at = @At("RETURN"), remap = false, require = 0)
    private void tsuicam$fixAspect(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (!FixedCamera.isThirdPersonPass()) return;
        Matrix4f m = cir.getReturnValue();
        // Symmetric perspective: m00 = m11 / aspect. Keep fov, near and far, swap the aspect.
        m.m00(m.m11() / FixedCamera.ASPECT);
    }
}
