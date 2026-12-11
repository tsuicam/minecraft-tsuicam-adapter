package io.github.tsuicam.minecraft.client;

import io.github.tsuicam.kit.TsuicamKit;
import io.github.tsuicam.minecraft.TsuicamMinecraftMod;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.vmstudio.visor.api.VisorAPI;
import org.vmstudio.visor.api.common.addon.VisorAddon;

public class TsuicamAddon implements VisorAddon {
    private static TsuicamConfig config;
    private static TsuicamKit kit;

    @Override
    public void onAddonLoad() {
        config = TsuicamConfig.load();
        try {
            TsuicamKit k = TsuicamKit.load("/natives/TsuicamKit.dll",
                    FabricLoader.getInstance().getGameDir().resolve(".tsuicam"));
            if (k.tak_init("Minecraft", config.port, TsuicamKit.SPACE_OPENVR) == 1) {
                kit = k;
                // Calibration from the config becomes TsuicamKit's defaults (the tsuicam app may override them)
                k.tak_set("offsetX", config.offsetX);
                k.tak_set("offsetY", config.offsetY);
                k.tak_set("offsetZ", config.offsetZ);
                k.tak_set("yawOffset", config.yawOffsetDeg);
                System.out.println("[tsuicam] TsuicamKit ready, listening on 127.0.0.1:" + config.port);
            } else {
                System.err.println("[tsuicam] TsuicamKit could not listen on UDP " + config.port + " (port in use?)");
            }
        } catch (Throwable t) {
            System.err.println("[tsuicam] Could not load TsuicamKit.dll: " + t);
        }
        if (kit != null) {
            VisorAPI.eventBus().registerListener(this, new FrameSender());
        }
    }

    public static TsuicamConfig config() {
        return config;
    }

    /** Null if the DLL failed to load. */
    public static TsuicamKit kit() {
        return kit;
    }

    @Override
    public @Nullable String getAddonPackagePath() {
        // Visor scans this package for @RegisterVisorTask classes.
        return "io.github.tsuicam.minecraft.client";
    }

    @Override
    public @NotNull String getAddonId() {
        return TsuicamMinecraftMod.MOD_ID;
    }

    @Override
    public @NotNull Component getAddonName() {
        return Component.literal(TsuicamMinecraftMod.MOD_NAME);
    }

    @Override
    public String getModId() {
        return TsuicamMinecraftMod.MOD_ID;
    }
}
