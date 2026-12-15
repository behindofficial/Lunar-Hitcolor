package com.orbit.custom.shared;

import org.lwjgl.opengl.GL11;

/** Rounded OneConfig-inspired surfaces and buttons, implemented without UI dependencies. */
public final class RoundedUi {
    private RoundedUi() { }

    public static void rect(int x, int y, int w, int h, float radius, int color) {
        float a = ((color >>> 24) & 255) / 255f;
        float r = ((color >>> 16) & 255) / 255f;
        float g = ((color >>> 8) & 255) / 255f;
        float b = (color & 255) / 255f;
        float rad = Math.max(0, Math.min(radius, Math.min(w, h) / 2f));
        if (rad < 1f) {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glColor4f(r, g, b, a);
            GL11.glBegin(GL11.GL_QUADS);
            GL11.glVertex2f(x, y); GL11.glVertex2f(x + w, y);
            GL11.glVertex2f(x + w, y + h); GL11.glVertex2f(x, y + h);
            GL11.glEnd();
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            return;
        }
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(r, g, b, a);
        GL11.glBegin(GL11.GL_POLYGON);
        arc(x + rad, y + rad, rad, 180, 270);
        arc(x + w - rad, y + rad, rad, 270, 360);
        arc(x + w - rad, y + h - rad, rad, 0, 90);
        arc(x + rad, y + h - rad, rad, 90, 180);
        GL11.glEnd();
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private static void arc(float cx, float cy, float r, int from, int to) {
        for (int i = 0; i <= 6; i++) {
            double a = Math.toRadians(from + (to - from) * i / 6.0);
            GL11.glVertex2d(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
        }
    }

    public static int color(float hue, float saturation, float brightness) {
        return 0xFF000000 | (java.awt.Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF);
    }
}
