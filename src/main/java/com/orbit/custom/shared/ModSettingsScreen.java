package com.orbit.custom.shared;

import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;

/** Shared rounded-card settings screen included in each individual feature jar. */
public final class ModSettingsScreen extends Screen {
    private static final int PAGE = 0xFF0D0E0F;
    private static final int CARD = 0xFF151719;
    private static final int BORDER = 0xFF2A2C30;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int MUTED = 0xFF9EA1AD;
    private static final int BLUE = 0xFF1967FF;
    private final ModConfig config;
    private final String title;
    private final String subtitle;
    private final boolean colorFeature;
    private float hue, saturation, brightness;
    private boolean draggingColor;
    private boolean draggingHue;
    private boolean draggingOpacity;
    private boolean draggingOverlayOpacity;
    private boolean bindingMenu;
    private boolean bindingToggle;
    private int px, py, pw = 352, ph = 420;

    public ModSettingsScreen(ModConfig config, String title, String subtitle, boolean colorFeature) {
        super();
        this.config = config;
        this.title = title;
        this.subtitle = subtitle;
        this.colorFeature = colorFeature;
        float[] hsb = Color.RGBtoHSB((config.color >> 16) & 255, (config.color >> 8) & 255, config.color & 255, null);
        hue = hsb[0]; saturation = hsb[1]; brightness = hsb[2];
    }

    @Override public void init() {
        px = (width - pw) / 2; py = (height - ph) / 2;
        Keyboard.enableRepeatEvents(true);
    }

    @Override public void removed() {
        Keyboard.enableRepeatEvents(false);
        config.save();
    }

    @Override public boolean shouldPauseGame() { return false; }

    @Override public void render(int mx, int my, float partialTicks) {
        renderBackground();
        RoundedUi.rect(px, py, pw, ph, 13, PAGE);
        RoundedUi.rect(px + 1, py + 1, pw - 2, 48, 12, CARD);
        drawHorizontalLine(px + 15, px + pw - 15, py + 48, BORDER);
        textRenderer.draw("ORBIT  /  " + title, px + 17, py + 13, TEXT);
        textRenderer.draw(subtitle, px + 17, py + 29, MUTED);

        card(px + 14, py + 59, pw - 28, 43);
            textRenderer.draw("Module", px + 26, py + 74, TEXT);
        pill(px + pw - 83, py + 68, 54, config.enabled ? "ON" : "OFF", config.enabled, mx, my);

        int y = py + 111;
        if (colorFeature) {
            card(px + 14, y, pw - 28, 130);
            textRenderer.draw("Color", px + 26, y + 10, TEXT);
            RoundedUi.rect(px + pw - 59, y + 8, 27, 15, 5, config.color);
            int sx = px + 27, sy = y + 29, sw = 218, sh = 72;
            drawSv(sx, sy, sw, sh);
            int hx = sx + sw + 10, hw = 14;
            for (int i = 0; i < sh; i++) {
                int c = RoundedUi.color(i / (float) sh, 1f, 1f);
                RoundedUi.rect(hx, sy + i, hw, 1, 0, c);
            }
            RoundedUi.rect(sx + Math.round(saturation * (sw - 1)) - 3,
                    sy + Math.round((1 - brightness) * (sh - 1)) - 3, 7, 7, 3, TEXT);
            RoundedUi.rect(hx - 2, sy + Math.round(hue * (sh - 1)) - 2, hw + 4, 5, 2, TEXT);
            textRenderer.draw("Hue", hx - 1, sy + sh + 7, MUTED);
            slider(px + 27, y + 111, pw - 54, config.opacity, "Opacity", mx, my);
            y += 138;
        }

        if (config.id.equals("block-outline")) {
            card(px + 14, y, pw - 28, 108);
            textRenderer.draw("Outline width", px + 26, y + 9, TEXT);
            slider(px + 27, y + 30, pw - 54, (config.width - 0.5f) / 7.5f, "", mx, my);
            textRenderer.draw(String.format("%.2f px", config.width), px + pw - 69, y + 9, MUTED);
            option(px + 27, y + 57, "Block fill", config.overlay, mx, my);
            textRenderer.draw("Fill opacity", px + 27, y + 82, MUTED);
            RoundedUi.rect(px + 27, y + 96, pw - 54, 5, 3, 0xFF313338);
            RoundedUi.rect(px + 27, y + 96, Math.max(4, (int) ((pw - 54) * config.overlayOpacity)), 5, 3, BLUE);
            RoundedUi.rect(px + 27 + Math.round((pw - 61) * config.overlayOpacity) - 2, y + 94, 9, 9, 5, TEXT);
            textRenderer.draw(Math.round(config.overlayOpacity * 100) + "%", px + pw - 57, y + 80, MUTED);
            y += 116;
        }
        if (config.id.equals("hitcolor") || config.id.equals("hitboxes")) {
            card(px + 14, y, pw - 28, 43);
            textRenderer.draw("Players only", px + 26, y + 15, TEXT);
            pill(px + pw - 83, y + 9, 54, config.playersOnly ? "ON" : "OFF", config.playersOnly, mx, my);
            y += 51;
        }
        if (config.id.equals("hitcolor")) {
            card(px + 14, y, pw - 28, 43);
            textRenderer.draw("Armor overlay", px + 26, y + 15, TEXT);
            pill(px + pw - 83, y + 9, 54, config.armorOverlay ? "ON" : "OFF", config.armorOverlay, mx, my);
            y += 51;
        }
        if (config.id.equals("freelook")) {
            card(px + 14, y, pw - 28, 82);
            option(px + 27, y + 8, "Toggle mode (off = hold)", config.toggleMode, mx, my);
            option(px + 27, y + 31, "Invert horizontal", config.invertYaw, mx, my);
            option(px + 27, y + 54, "Invert vertical", config.invertPitch, mx, my);
            y += 90;
        }

        RoundedUi.rect(px + 14, py + ph - 49, pw - 28, 36, 8, CARD);
        keyButton(px + 24, py + ph - 42, 142, "Open settings", config.menuKey, bindingMenu, mx, my);
        keyButton(px + 181, py + ph - 42, 142, config.id.equals("freelook") ? "Look key" : "Toggle feature", config.toggleKey, bindingToggle, mx, my);
        textRenderer.draw("Escape to return", px + 17, py + ph - 10, MUTED);
        super.render(mx, my, partialTicks);
    }

    private void drawSv(int x, int y, int w, int h) {
        for (int ix = 0; ix < w; ix++) {
            float sat = ix / (float) Math.max(1, w - 1);
            for (int iy = 0; iy < h; iy++) {
                float bri = 1f - iy / (float) Math.max(1, h - 1);
                RoundedUi.rect(x + ix, y + iy, 1, 1, 0, RoundedUi.color(hue, sat, bri));
            }
        }
        RoundedUi.rect(x - 1, y - 1, w + 2, 1, 0, BORDER);
        RoundedUi.rect(x - 1, y + h, w + 2, 1, 0, BORDER);
    }

    private void card(int x, int y, int w, int h) {
        RoundedUi.rect(x, y, w, h, 9, BORDER);
        RoundedUi.rect(x + 1, y + 1, w - 2, h - 2, 8, CARD);
    }

    private void pill(int x, int y, int w, String text, boolean on, int mx, int my) {
        RoundedUi.rect(x, y, w, 23, 11, on ? BLUE : 0xFF313338);
        textRenderer.draw(text, x + w / 2 - textRenderer.getStringWidth(text) / 2, y + 7, TEXT);
    }

    private void option(int x, int y, String label, boolean value, int mx, int my) {
        textRenderer.draw(label, x, y + 5, TEXT);
        pill(px + pw - 83, y, 54, value ? "ON" : "OFF", value, mx, my);
    }

    private void slider(int x, int y, int w, float value, String label, int mx, int my) {
        if (draggingOpacity) setOpacity(mx, x, w);
        if (!label.isEmpty()) textRenderer.draw(label, x, y - 9, MUTED);
        RoundedUi.rect(x, y, w, 5, 3, 0xFF313338);
        RoundedUi.rect(x, y, Math.max(4, (int) (w * value)), 5, 3, BLUE);
        RoundedUi.rect(x + Math.round((w - 7) * value) - 2, y - 2, 9, 9, 5, TEXT);
        if (label.equals("Opacity")) textRenderer.draw(Math.round(value * 100) + "%", x + w - 28, y - 11, MUTED);
    }

    private void setOpacity(int mx, int x, int w) {
        config.opacity = ModConfig.clamp((mx - x) / (float) w, 0, 1);
        config.save();
    }

    private void setOverlayOpacity(int mx, int x, int w) {
        config.overlayOpacity = ModConfig.clamp((mx - x) / (float) w, 0, 1);
        config.save();
    }

    private void keyButton(int x, int y, int w, String label, int key, boolean binding, int mx, int my) {
        RoundedUi.rect(x, y, w, 22, 6, binding ? BLUE : 0xFF24262A);
        String name = binding ? "Press a key…" : key == 0 ? "Unbound" : Keyboard.getKeyName(key);
        textRenderer.draw(label, x + 7, y + 7, MUTED);
        textRenderer.draw(name, x + w - 7 - textRenderer.getStringWidth(name), y + 7, TEXT);
    }

    private boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void updateColor(int mx, int my) {
        int sx = px + 27, sy = py + 111 + 29, sw = 218, sh = 72;
        if (draggingColor) {
            saturation = ModConfig.clamp((mx - sx) / (float) (sw - 1), 0, 1);
            brightness = 1 - ModConfig.clamp((my - sy) / (float) (sh - 1), 0, 1);
        }
        if (draggingHue) hue = ModConfig.clamp((my - sy) / (float) (sh - 1), 0, 1);
        config.color = RoundedUi.color(hue, saturation, brightness);
        config.save();
    }

    @Override protected void mouseClicked(int mx, int my, int button) {
        if (button != 0) { super.mouseClicked(mx, my, button); return; }
        if (in(mx, my, px + pw - 83, py + 68, 54, 23)) { config.enabled = !config.enabled; config.save(); return; }
        if (colorFeature) {
            int y = py + 111;
            int sx = px + 27, sy = y + 29, sw = 218, sh = 72;
            if (in(mx, my, sx, sy, sw, sh)) { draggingColor = true; updateColor(mx, my); return; }
            if (in(mx, my, sx + sw + 10, sy, 14, sh)) { draggingHue = true; updateColor(mx, my); return; }
            if (in(mx, my, px + 27, y + 106, pw - 54, 16)) { draggingOpacity = true; setOpacity(mx, px + 27, pw - 54); return; }
            y += 138;
            if (config.id.equals("block-outline")) {
                if (in(mx, my, px + 27, y + 30, pw - 54, 15)) {
                    config.width = 0.5f + ModConfig.clamp((mx - (px + 27)) / (float) (pw - 54), 0, 1) * 7.5f; config.save(); return;
                }
                if (in(mx, my, px + 27, y + 57, pw - 54, 20)) { config.overlay = !config.overlay; config.save(); return; }
                if (in(mx, my, px + 27, y + 88, pw - 54, 16)) { draggingOverlayOpacity = true; setOverlayOpacity(mx, px + 27, pw - 54); return; }
                y += 116;
            }
            if (config.id.equals("hitcolor") || config.id.equals("hitboxes")) {
                if (in(mx, my, px + pw - 83, y + 9, 54, 23)) { config.playersOnly = !config.playersOnly; config.save(); return; }
                y += 51;
            }
            if (config.id.equals("hitcolor") && in(mx, my, px + pw - 83, y + 9, 54, 23)) { config.armorOverlay = !config.armorOverlay; config.save(); return; }
        } else if (config.id.equals("freelook")) {
            int y = py + 111;
            if (in(mx, my, px + 27, y + 8, pw - 54, 20)) { config.toggleMode = !config.toggleMode; config.save(); return; }
            if (in(mx, my, px + 27, y + 31, pw - 54, 20)) { config.invertYaw = !config.invertYaw; config.save(); return; }
            if (in(mx, my, px + 27, y + 54, pw - 54, 20)) { config.invertPitch = !config.invertPitch; config.save(); return; }
        }
        int ky = py + ph - 42;
        if (in(mx, my, px + 24, ky, 142, 22)) { bindingMenu = true; bindingToggle = false; return; }
        if (in(mx, my, px + 181, ky, 142, 22)) { bindingToggle = true; bindingMenu = false; return; }
        super.mouseClicked(mx, my, button);
    }

    @Override protected void mouseDragged(int mx, int my, int button, long elapsed) {
        if (draggingColor || draggingHue) updateColor(mx, my);
        if (draggingOpacity) setOpacity(mx, px + 27, pw - 54);
        if (draggingOverlayOpacity) setOverlayOpacity(mx, px + 27, pw - 54);
        super.mouseDragged(mx, my, button, elapsed);
    }

    @Override protected void mouseReleased(int mx, int my, int state) {
        draggingColor = draggingHue = draggingOpacity = draggingOverlayOpacity = false;
        super.mouseReleased(mx, my, state);
    }

    @Override protected void keyPressed(char ch, int key) {
        if (bindingMenu || bindingToggle) {
            int value = key == Keyboard.KEY_ESCAPE ? 0 : key;
            if (bindingMenu) config.menuKey = value; else config.toggleKey = value;
            bindingMenu = bindingToggle = false; config.save(); return;
        }
        if (key == Keyboard.KEY_ESCAPE) { MinecraftClient.getInstance().setScreen(null); return; }
        super.keyPressed(ch, key);
    }
}
