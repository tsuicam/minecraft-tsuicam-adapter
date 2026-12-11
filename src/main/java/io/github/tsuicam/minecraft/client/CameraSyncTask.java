package io.github.tsuicam.minecraft.client;

import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.vmstudio.visor.api.client.settings.VRClientSettings;
import org.vmstudio.visor.api.client.tasks.RegisterVisorTask;
import org.vmstudio.visor.api.client.tasks.TaskType;
import org.vmstudio.visor.api.client.tasks.VisorTask;
import org.vmstudio.visor.api.common.addon.VisorAddon;

import java.lang.reflect.Field;

/**
 * Every VR frame: put Visor's third-person camera at the tsuicam camera pose.
 * TsuicamKit already returns it in SteamVR/OpenXR room space (= Visor room space), with the
 * calibration applied. The camera stays fixed in the room.
 */
@RegisterVisorTask
public class CameraSyncTask extends VisorTask {
    private final float[] cam = new float[8];
    private static Field mixedRealityFov;
    private static Field thirdPersonFov;
    private static boolean fovReflectionFailed;

    public CameraSyncTask(@NotNull VisorAddon owner) {
        super(owner);
    }

    @Override
    public @NotNull String getId() {
        return "camera_sync";
    }

    @Override
    public @NotNull TaskType getType() {
        return TaskType.VR_PRE_RENDER;
    }

    @Override
    public boolean isActive(@Nullable LocalPlayer player) {
        var kit = TsuicamAddon.kit();
        return kit != null && kit.tak_get_camera(cam) == 1;
    }

    @Override
    protected void onRun(@Nullable LocalPlayer player) {
        Vector3f pos = new Vector3f(cam[0], cam[1], cam[2]);
        Quaternionf rot = new Quaternionf(cam[3], cam[4], cam[5], cam[6]).normalize();
        VRClientSettings.updateThirdPersonCamera(pos, rot);
        setFov(cam[7]);
    }

    @Override
    protected void onClear(@Nullable LocalPlayer player) {
        // Keep the last pose.
    }

    /** Visor has no public FOV setter yet, so write its option fields directly. */
    private static void setFov(float fov) {
        if (fovReflectionFailed) return;
        try {
            if (mixedRealityFov == null) {
                mixedRealityFov = VRClientSettings.class.getDeclaredField("mixedRealityFov");
                mixedRealityFov.setAccessible(true);
                thirdPersonFov = VRClientSettings.class.getDeclaredField("thirdPersonFov");
                thirdPersonFov.setAccessible(true);
            }
            mixedRealityFov.setFloat(null, fov);
            thirdPersonFov.setFloat(null, fov);
        } catch (ReflectiveOperationException | RuntimeException e) {
            fovReflectionFailed = true;
            System.err.println("[tsuicam] Cannot set FOV, set Visor's third-person FOV by hand: " + e);
        }
    }
}
