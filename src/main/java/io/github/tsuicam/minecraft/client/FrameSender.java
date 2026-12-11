package io.github.tsuicam.minecraft.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import org.vmstudio.visor.api.client.events.render.RenderPhaseStartedVREvent;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.client.settings.enums.MirrorMode;
import org.vmstudio.visor.api.common.eventbus.listener.VREventHandler;
import org.vmstudio.visor.api.common.eventbus.listener.VREventListener;
import org.vmstudio.visor.api.compatibility.mcversion.render.McRenderTarget;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * After Visor has rendered all VR passes of a frame (= the mirror phase starts), hand the
 * third-person pass's offscreen texture to TsuicamKit, which sends it to OBS via Spout2.
 * The third-person pass is rendered from the tsuicam camera pose (see CameraSyncTask).
 */
public class FrameSender implements VREventListener {
    private Field rendererField, thirdPersonField;
    private Method getTarget;
    private boolean warnedMode, failed;
    private int lastW, lastH;
    private int lastError;

    @VREventHandler
    public void onPhase(RenderPhaseStartedVREvent event) {
        if (failed || !event.enteredVRMirror()) return;
        var kit = TsuicamAddon.kit();
        if (kit == null || !TsuicamAddon.config().spoutEnabled) return;

        MirrorMode mode = VRClientSettings.getMirrorMode();
        if (mode != MirrorMode.THIRD_PERSON && mode != MirrorMode.MIXED_REALITY) {
            if (!warnedMode) {
                System.err.println("[tsuicam] Set Visor's mirror mode to Third Person, otherwise no camera view is rendered (now: " + mode + ")");
                warnedMode = true;
            }
            return;
        }
        warnedMode = false;

        RenderTarget target = thirdPersonTarget();
        if (target == null) return;
        // The picture is always projected at 16:9 (ThirdPersonProjectionMixin). The texture is 1920x1080,
        // or eye-sized while a shader pack is on, so tell TAK the real picture aspect.
        if (target.width != lastW || target.height != lastH) {
            System.out.println("[tsuicam] third-person texture " + target.width + "x" + target.height);
            lastW = target.width;
            lastH = target.height;
        }
        int r = kit.tak_send_frame_gl_aspect(McRenderTarget.colorTextureId(target), target.width, target.height,
                FixedCamera.ASPECT);
        if (r < 0 && r != lastError) {
            System.err.println("[tsuicam] tak_send_frame_gl failed: " + r);
        }
        lastError = r;
    }

    /** Visor has no public API for it yet: ClientContext.renderer.thirdPersonTarget.getTarget() */
    private RenderTarget thirdPersonTarget() {
        try {
            if (rendererField == null) {
                rendererField = Class.forName("org.vmstudio.visor.core.client.ClientContext").getField("renderer");
            }
            Object renderer = rendererField.get(null);
            if (renderer == null) return null;
            if (thirdPersonField == null) thirdPersonField = renderer.getClass().getField("thirdPersonTarget");
            Object holder = thirdPersonField.get(renderer);
            if (holder == null) return null;
            if (getTarget == null) getTarget = holder.getClass().getMethod("getTarget");
            return (RenderTarget) getTarget.invoke(holder);
        } catch (ReflectiveOperationException | RuntimeException e) {
            failed = true;
            System.err.println("[tsuicam] Cannot reach Visor's third-person render target: " + e);
            return null;
        }
    }
}
