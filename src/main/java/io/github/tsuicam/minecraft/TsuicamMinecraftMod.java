package io.github.tsuicam.minecraft;

import io.github.tsuicam.minecraft.client.TsuicamAddon;
import net.fabricmc.api.ModInitializer;
import org.vmstudio.visor.api.ModLoader;
import org.vmstudio.visor.api.VisorAPI;

public class TsuicamMinecraftMod implements ModInitializer {
    public static final String MOD_ID = "tsuicam_minecraft";
    public static final String MOD_NAME = "tsuicam Minecraft Adapter";

    @Override
    public void onInitialize() {
        // Client-only feature: nothing to do on a dedicated server.
        if (!ModLoader.get().isDedicatedServer()) {
            VisorAPI.registerAddon(new TsuicamAddon());
        }
    }
}
