package io.github.tsuicam.minecraft.client;

import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.client.render.VRRenderPass;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.client.settings.enums.MirrorMode;

import java.lang.reflect.Method;

/** The camera view is always 1920x1080, 16:9, whatever the window size. */
public final class FixedCamera {
    public static final int WIDTH = 1920, HEIGHT = 1080;
    public static final float ASPECT = (float) WIDTH / HEIGHT;

    private static Method sameSizedBuffers;
    private static boolean reflectionFailed;

    private FixedCamera() {
    }

    /** In the third-person pass of the Third Person mirror mode (Mixed Reality keeps Visor's own aspect). */
    public static boolean isThirdPersonPass() {
        return VisorAPI.clientState().renderPass() == VRRenderPass.THIRD_PERSON
                && VRClientSettings.getMirrorMode() == MirrorMode.THIRD_PERSON;
    }

    /**
     * Fixed size unless a shader pack is on: then Visor needs all its buffers the same size (eye size),
     * and tsuicam only fixes the aspect.
     */
    public static boolean useFixedSize() {
        if (VRClientSettings.getMirrorMode() != MirrorMode.THIRD_PERSON) return false;
        if (reflectionFailed) return true;
        try {
            if (sameSizedBuffers == null) {
                sameSizedBuffers = Class.forName("org.vmstudio.visor.compatibility.ShaderCompatHelper")
                        .getMethod("sameSizedBuffers");
            }
            return !(boolean) sameSizedBuffers.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            reflectionFailed = true;
            return true;
        }
    }
}
