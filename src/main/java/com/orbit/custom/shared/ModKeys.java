package com.orbit.custom.shared;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.input.Keyboard;

public final class ModKeys {
    private static final Map<String, Boolean> MENU = new HashMap<String, Boolean>();
    private static final Map<String, Boolean> TOGGLE = new HashMap<String, Boolean>();
    private ModKeys() { }

    public static void tick(MinecraftClient mc, ModConfig config, String title, String subtitle, boolean colorFeature) {
        openOnly(mc, config, title, subtitle, colorFeature);
        if (mc == null || mc.player == null || mc.currentScreen != null) return;
        boolean toggleDown = config.toggleKey > 0 && Keyboard.isKeyDown(config.toggleKey);
        boolean wasToggleDown = Boolean.TRUE.equals(TOGGLE.get(config.id));
        if (toggleDown && !wasToggleDown) {
            config.enabled = !config.enabled;
            config.save();
        }
        TOGGLE.put(config.id, toggleDown);
    }

    public static void openOnly(MinecraftClient mc, ModConfig config, String title, String subtitle, boolean colorFeature) {
        if (mc == null || mc.player == null) return;
        boolean menuDown = config.menuKey > 0 && Keyboard.isKeyDown(config.menuKey);
        boolean wasMenuDown = Boolean.TRUE.equals(MENU.get(config.id));
        if (mc.currentScreen == null && menuDown && !wasMenuDown)
            mc.setScreen(new ModSettingsScreen(config, title, subtitle, colorFeature));
        MENU.put(config.id, menuDown);
    }
}
