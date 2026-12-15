package com.orbit.custom.shared;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Small Java 8 properties-backed config shared by the standalone mod jars. */
public final class ModConfig {
    public final String id;
    public boolean enabled = false;
    public int color = 0xFF35A7FF;
    public float opacity = 0.55f;
    public boolean playersOnly = false;
    public boolean armorOverlay = false;
    public float width = 1.5f;
    public boolean overlay = false;
    public float overlayOpacity = 0.20f;
    public boolean toggleMode = false;
    public boolean invertYaw = false;
    public boolean invertPitch = false;
    public int menuKey;
    public int toggleKey;
    private final Path file;

    public ModConfig(String id, int defaultMenuKey) {
        this.id = id;
        this.menuKey = defaultMenuKey;
        this.toggleKey = 0;
        this.file = Paths.get("config", "orbit-" + id + ".properties");
        load();
    }

    private void load() {
        Properties p = new Properties();
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) { p.load(in); }
            catch (IOException ignored) { return; }
        }
        enabled = Boolean.parseBoolean(p.getProperty("enabled", Boolean.toString(enabled)));
        color = parseInt(p.getProperty("color"), color);
        opacity = clamp(parseFloat(p.getProperty("opacity"), opacity), 0f, 1f);
        playersOnly = Boolean.parseBoolean(p.getProperty("playersOnly", "false"));
        armorOverlay = Boolean.parseBoolean(p.getProperty("armorOverlay", "false"));
        width = clamp(parseFloat(p.getProperty("width"), width), 0.5f, 8f);
        overlay = Boolean.parseBoolean(p.getProperty("overlay", "false"));
        overlayOpacity = clamp(parseFloat(p.getProperty("overlayOpacity"), overlayOpacity), 0f, 1f);
        toggleMode = Boolean.parseBoolean(p.getProperty("toggleMode", "false"));
        invertYaw = Boolean.parseBoolean(p.getProperty("invertYaw", "false"));
        invertPitch = Boolean.parseBoolean(p.getProperty("invertPitch", "false"));
        menuKey = parseInt(p.getProperty("menuKey"), menuKey);
        toggleKey = parseInt(p.getProperty("toggleKey"), toggleKey);
    }

    public void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("color", Integer.toString(color));
        p.setProperty("opacity", Float.toString(opacity));
        p.setProperty("playersOnly", Boolean.toString(playersOnly));
        p.setProperty("armorOverlay", Boolean.toString(armorOverlay));
        p.setProperty("width", Float.toString(width));
        p.setProperty("overlay", Boolean.toString(overlay));
        p.setProperty("overlayOpacity", Float.toString(overlayOpacity));
        p.setProperty("toggleMode", Boolean.toString(toggleMode));
        p.setProperty("invertYaw", Boolean.toString(invertYaw));
        p.setProperty("invertPitch", Boolean.toString(invertPitch));
        p.setProperty("menuKey", Integer.toString(menuKey));
        p.setProperty("toggleKey", Integer.toString(toggleKey));
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream out = Files.newOutputStream(file)) {
                p.store(out, "Orbit " + id + " settings");
            }
        } catch (IOException ignored) { }
    }

    public static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    private static float parseFloat(String s, float fallback) {
        try { return Float.parseFloat(s); } catch (Exception ignored) { return fallback; }
    }

    private static int parseInt(String s, int fallback) {
        try { return Integer.parseInt(s); } catch (Exception ignored) { return fallback; }
    }
}
