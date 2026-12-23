package dev.syvixor.leviathan;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

/**
 * Persistent settings for the Leviathan HUD.
 *
 * <p>Positions are stored as normalized values between 0 and 1 so the HUD
 * keeps its relative placement when the window size or GUI scale changes.
 * A {@code null} position means "use the default position".</p>
 */
public class LeviathanConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int CURRENT_CONFIG_VERSION = 1;
    private static File file;

    public boolean fpsEnabled = true;
    public boolean cpsEnabled = true;
    public boolean effectsEnabled = true;
    public boolean armorEnabled = true;

    /**
     * Whether each HUD element draws its 50% black background box.
     * By default only the effects viewer has a background.
     */
    public boolean pingEnabled = true;
    public boolean fpsBackgroundEnabled = false;
    public boolean cpsBackgroundEnabled = false;
    public boolean effectsBackgroundEnabled = true;
    public boolean armorBackgroundEnabled = false;
    public boolean pingBackgroundEnabled = false;

    /** Global HUD visibility, toggled with the Toggle HUD keybind. */
    public boolean hudVisible = true;

    /** Used to migrate older config files when defaults change. */
    public int configVersion = 0;

    public Double fpsX;
    public Double fpsY;
    public Double cpsX;
    public Double cpsY;
    /** Effects default to the top-right corner. */
    public Double effectsX = 1.0D;
    public Double effectsY = 0.0D;
    /** Armor defaults to the bottom-right corner. */
    public Double armorX = 1.0D;
    public Double armorY = 1.0D;
    /** Ping defaults below the CPS box (see HudBox#defaultPingY). */
    public Double pingX;
    public Double pingY;

    public static LeviathanConfig load(File configDirectory) {
        file = new File(configDirectory, "leviathan.json");
        LeviathanConfig config = new LeviathanConfig();

        if (file.exists()) {
            try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                LeviathanConfig loaded = GSON.fromJson(reader, LeviathanConfig.class);
                if (loaded != null) {
                    config = loaded;
                }
            } catch (Exception e) {
                System.err.println("[Leviathan] Failed to read config, using defaults: " + e.getMessage());
            }
        }

        config.fpsX = clamp01(config.fpsX);
        config.fpsY = clamp01(config.fpsY);
        config.cpsX = clamp01(config.cpsX);
        config.cpsY = clamp01(config.cpsY);
        config.effectsX = clamp01(config.effectsX);
        config.effectsY = clamp01(config.effectsY);
        config.armorX = clamp01(config.armorX);
        config.armorY = clamp01(config.armorY);
        config.pingX = clamp01(config.pingX);
        config.pingY = clamp01(config.pingY);
        if (config.configVersion < CURRENT_CONFIG_VERSION) {
            // Older configs predate background toggles (or used the old all-on
            // defaults); switch them to the new default of effects-only.
            config.fpsBackgroundEnabled = false;
            config.cpsBackgroundEnabled = false;
            config.effectsBackgroundEnabled = true;
            config.armorBackgroundEnabled = false;
            config.configVersion = CURRENT_CONFIG_VERSION;
        }
        config.save();
        return config;
    }

    public void save() {
        if (file == null) {
            return;
        }
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception e) {
            System.err.println("[Leviathan] Failed to save config: " + e.getMessage());
        }
    }

    public void resetPositions() {
        fpsX = null;
        fpsY = null;
        cpsX = null;
        cpsY = null;
        effectsX = 1.0D;
        effectsY = 0.0D;
        armorX = 1.0D;
        armorY = 1.0D;
        pingX = null;
        pingY = null;
        save();
    }

    private static Double clamp01(Double value) {
        if (value == null || value.isNaN()) {
            return null;
        }
        return Math.max(0.0D, Math.min(1.0D, value));
    }
}
