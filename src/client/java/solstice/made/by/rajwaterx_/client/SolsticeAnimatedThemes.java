package solstice.made.by.rajwaterx_.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class SolsticeAnimatedThemes {
    public static final String[] ANIM_NAMES = {
        "Aurora Borealis (Live)", "End Portal Void (Live)", "Cherry Blossom Wind (Live)", "Deep Dark Sculk (Live)",
        "Nether Ember Storm (Live)", "Ocean Caustics (Live)", "Cyber Synthwave (Live)", "Solstice Eclipse (Live)"
    };

    public static void render(GuiGraphics g, int idx, int w, int h) {
        double t = (System.currentTimeMillis() % 600000L) / 1000.0;
        switch (idx) {
            case 0 -> renderAurora(g, w, h, t);
            case 1 -> renderEndVoid(g, w, h, t);
            case 2 -> renderCherryBlossom(g, w, h, t);
            case 3 -> renderDeepDark(g, w, h, t);
            case 4 -> renderNetherEmbers(g, w, h, t);
            case 5 -> renderOceanCaustics(g, w, h, t);
            case 6 -> renderSynthwave(g, w, h, t);
            default -> renderSolsticeEclipse(g, w, h, t);
        }
    }

    private static void renderAurora(GuiGraphics g, int w, int h, double t) {
        g.fillGradient(0, 0, w, h, 0xFF040B14, 0xFF0A1D2E);
        drawStars(g, w, h, t, 36, 0xAAFFFFFF);
        int slices = 48, sw = Math.max(1, w / slices + 1);
        for (int i = 0; i < slices; i++) {
            double nx = (double) i / slices;
            int y1 = (int) (h * 0.25 + Math.sin(nx * 5.0 + t * 0.9) * 28.0);
            int y2 = (int) (h * 0.42 + Math.cos(nx * 6.0 + t * 1.2) * 22.0);
            int a1 = Mth.clamp((int) (35 + 25 * Math.sin(nx * 4.0 + t)), 10, 75);
            int a2 = Mth.clamp((int) (28 + 20 * Math.cos(nx * 5.0 - t * 0.8)), 10, 65);
            g.fill(i * sw, y1, (i + 1) * sw, y1 + 48, (a1 << 24) | 0x00E676);
            g.fill(i * sw, y2, (i + 1) * sw, y2 + 40, (a2 << 24) | 0x00B0FF);
        }
    }

    private static void renderEndVoid(GuiGraphics g, int w, int h, double t) {
        g.fillGradient(0, 0, w, h, 0xFF07030F, 0xFF1A0933);
        for (int i = 0; i < 55; i++) {
            double speed = (i % 3 == 0) ? 18.0 : ((i % 3 == 1) ? 10.0 : 5.0);
            int x = (int) (((i * 73 + t * speed) % (w + 20)) - 10);
            int y = (int) (((i * 137 + Math.sin(t * 0.5 + i) * 8.0) % h + h) % h);
            g.fill(x, y, x + (i % 3 == 0 ? 2 : 1), y + (i % 3 == 0 ? 2 : 1), (i % 4 == 0) ? 0xCCCE93D8 : 0xAAFFFFFF);
        }
        int pulse = (int) (25 + 15 * Math.sin(t * 1.4));
        g.fillGradient(0, h / 2, w, h, 0x00000000, (pulse << 24) | 0x7C4DFF);
    }

    private static void renderCherryBlossom(GuiGraphics g, int w, int h, double t) {
        g.fillGradient(0, 0, w, h, 0xFF241026, 0xFF4A2040);
        g.fillGradient(0, h / 2, w, h, 0x00000000, 0x44FF80AB);
        for (int i = 0; i < 42; i++) {
            int x = (int) (((i * 97 + t * (24.0 + (i % 5) * 6.0) + Math.sin(t * 1.5 + i) * 14.0) % (w + 20)) - 10);
            int y = (int) (((i * 61 + t * (16.0 + (i % 4) * 5.0)) % (h + 20)) - 10);
            g.fill(x, y, x + 3, y + 2, (i % 2 == 0) ? 0xDDFF80AB : 0xDDFFC1E3);
        }
    }

    private static void renderDeepDark(GuiGraphics g, int w, int h, double t) {
        g.fillGradient(0, 0, w, h, 0xFF02060A, 0xFF06161E);
        int alpha = (int) (18 + ((Math.sin(t * 1.8) + 1.0) * 0.5) * 38);
        g.fillGradient(0, 0, w, h, (alpha << 24) | 0x00BFA5, 0x00000000);
        for (int i = 0; i < 35; i++) {
            int x = (int) ((i * 89 + Math.cos(t * 0.7 + i) * 16.0) % w + w) % w;
            int y = (int) (((h - ((i * 53 + t * 14.0) % h)) + h) % h);
            int pa = Mth.clamp((int) (60 + 120 * Math.sin(t * 2.2 + i)), 20, 200);
            g.fill(x, y, x + 2, y + 2, (pa << 24) | 0x1DE9B6);
        }
    }

    private static void renderNetherEmbers(GuiGraphics g, int w, int h, double t) {
        g.fillGradient(0, 0, w, h, 0xFF140404, 0xFF3B0C08);
        int glow = (int) (35 + 20 * Math.sin(t * 2.0));
        g.fillGradient(0, h - 70, w, h, 0x00000000, (glow << 24) | 0xFF5722);
        for (int i = 0; i < 48; i++) {
            int x = (int) (((i * 67 + Math.sin(t * 1.6 + i) * 18.0) % w + w) % w);
            int y = (int) (((h - ((i * 41 + t * (22.0 + (i % 6) * 7.0)) % (h + 20))) + h + 20) % (h + 20));
            g.fill(x, y, x + 2, y + 2, (i % 3 == 0) ? 0xEEFFD54F : 0xEEFF6E40);
        }
    }

    private static void renderOceanCaustics(GuiGraphics g, int w, int h, double t) {
        g.fillGradient(0, 0, w, h, 0xFF031926, 0xFF0A3D5C);
        for (int i = 0; i < 14; i++) {
            int rx = (int) (((i * (w / 14.0)) + Math.sin(t * 0.6 + i) * 24.0 + w) % w);
            int a = (int) (14 + 10 * Math.sin(t * 1.1 + i));
            g.fill(rx, 0, rx + 18, h, (a << 24) | 0x40C4FF);
        }
        for (int i = 0; i < 30; i++) {
            int x = (int) (((i * 83 + Math.sin(t * 1.3 + i) * 10.0) % w + w) % w);
            int y = (int) (((h - ((i * 47 + t * 18.0) % h)) + h) % h);
            g.fill(x, y, x + 2, y + 2, 0x88B3E5FC);
        }
    }

    private static void renderSynthwave(GuiGraphics g, int w, int h, double t) {
        g.fillGradient(0, 0, w, h, 0xFF0D0420, 0xFF280B45);
        int hor = (int) (h * 0.56), sunR = 34, cx = w / 2, cy = hor - 8;
        g.fill(cx - sunR, cy - sunR, cx + sunR, cy + 6, 0x88FF4081);
        g.fill(cx - sunR + 4, cy - sunR + 4, cx + sunR - 4, cy + 6, 0xAAFFD740);
        g.fillGradient(0, hor, w, h, 0xFF120626, 0xFF070212);
        double scroll = (t * 24.0) % 20.0;
        for (int row = 0; row < 8; row++) {
            int gy = (int) (hor + Math.pow((row + scroll / 20.0) / 8.0, 1.6) * (h - hor));
            g.fill(0, gy, w, gy + 1, 0x55E040FB);
        }
        for (int col = -8; col <= 8; col++) {
            int topX = cx + col * 18, botX = cx + col * 62;
            for (int s = 0; s < 12; s++) {
                int x1 = topX + ((botX - topX) * s) / 12;
                int y1 = hor + ((h - hor) * s) / 12, y2 = hor + ((h - hor) * (s + 1)) / 12;
                g.fill(x1, y1, x1 + 1, y2, 0x4400E5FF);
            }
        }
    }

    private static void renderSolsticeEclipse(GuiGraphics g, int w, int h, double t) {
        g.fillGradient(0, 0, w, h, 0xFF06070C, 0xFF141824);
        drawStars(g, w, h, t, 40, 0x88FFFFFF);
        int cx = w / 2, cy = h / 2 - 42;
        double pulse = Math.sin(t * 1.5) * 4.0;
        int r1 = (int) (46 + pulse), r2 = (int) (36 + pulse * 0.5);
        g.fill(cx - r1, cy - r1, cx + r1, cy + r1, 0x22FFD54F);
        g.fill(cx - r2, cy - r2, cx + r2, cy + r2, 0x44FFA000);
        g.fill(cx - 28, cy - 28, cx + 28, cy + 28, 0xFF090B10);
    }

    private static void drawStars(GuiGraphics g, int w, int h, double t, int count, int col) {
        for (int i = 0; i < count; i++) {
            int x = (i * 97 + 13) % Math.max(1, w);
            int y = (i * 53 + 7) % Math.max(1, (int) (h * 0.65));
            int a = Mth.clamp((int) (90 + 110 * Math.sin(t * 1.7 + i)), 20, 220);
            g.fill(x, y, x + 1, y + 1, (a << 24) | (col & 0x00FFFFFF));
        }
    }
}
