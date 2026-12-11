package io.github.tsuicam.minecraft.client;

import io.github.tsuicam.kit.TsuicamKit;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/tsuicam_minecraft.properties. Edit while the game is closed. */
public final class TsuicamConfig {
    /** UDP port TsuicamKit listens on (127.0.0.1 only). Must match the tsuicam app. */
    public int port = TsuicamKit.DEFAULT_PORT;
    /** Calibration between SteamVR room space and Visor's room space (normally all 0). */
    public float offsetX = 0f, offsetY = 0f, offsetZ = 0f;
    public float yawOffsetDeg = 0f;
    /** Show your own Minecraft player model in the camera view. false = hide it (held items stay). */
    public boolean showAvatar = true;
    /** Send the camera view to OBS via Spout2. false = use the Minecraft window (Visor mirror) with OBS window capture instead. */
    public boolean spoutEnabled = true;

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("tsuicam_minecraft.properties");
    }

    public static TsuicamConfig load() {
        TsuicamConfig c = new TsuicamConfig();
        Path p = path();
        if (Files.exists(p)) {
            Properties props = new Properties();
            try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                props.load(r);
                c.port = Integer.parseInt(props.getProperty("port", String.valueOf(c.port)).trim());
                c.offsetX = Float.parseFloat(props.getProperty("offsetX", "0").trim());
                c.offsetY = Float.parseFloat(props.getProperty("offsetY", "0").trim());
                c.offsetZ = Float.parseFloat(props.getProperty("offsetZ", "0").trim());
                c.yawOffsetDeg = Float.parseFloat(props.getProperty("yawOffsetDeg", "0").trim());
                c.showAvatar = Boolean.parseBoolean(props.getProperty("showAvatar", "true").trim());
                c.spoutEnabled = Boolean.parseBoolean(props.getProperty("spoutEnabled", "true").trim());
            } catch (IOException | NumberFormatException e) {
                System.err.println("[tsuicam] Could not read config, using defaults: " + e);
            }
        }
        c.save();
        return c;
    }

    public void save() {
        Properties props = new Properties();
        props.setProperty("port", String.valueOf(port));
        props.setProperty("offsetX", String.valueOf(offsetX));
        props.setProperty("offsetY", String.valueOf(offsetY));
        props.setProperty("offsetZ", String.valueOf(offsetZ));
        props.setProperty("yawOffsetDeg", String.valueOf(yawOffsetDeg));
        props.setProperty("showAvatar", String.valueOf(showAvatar));
        props.setProperty("spoutEnabled", String.valueOf(spoutEnabled));
        try (Writer w = Files.newBufferedWriter(path(), StandardCharsets.UTF_8)) {
            props.store(w, "tsuicam Minecraft Adapter");
        } catch (IOException e) {
            System.err.println("[tsuicam] Could not write config: " + e);
        }
    }
}
