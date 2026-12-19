package solstice.made.by.rajwaterx_.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class SolsticeCurtainRenderer {
    private static boolean usePurpleNext = false;
    private static boolean activePurple = false;

    public static void onTrigger() {
        activePurple = usePurpleNext;
        usePurpleNext = !usePurpleNext;
    }

    public static void render(GuiGraphics g, int w, int h, float closeProgress) {
        if (closeProgress <= 0.001f) return;

        // Smooth cubic-in-out ease for silky non-laggy motion
        float ease = closeProgress < 0.5f
            ? 4.0f * closeProgress * closeProgress * closeProgress
            : 1.0f - (float) Math.pow(-2.0f * closeProgress + 2.0f, 3.0) / 2.0f;

        int halfW = (int) ((w * 0.5f + 2.0f) * ease);
        if (halfW <= 2) return;

        // Palette: Either Crimson Red or Royal Purple (never black!)
        int baseDark  = activePurple ? 0xFF28084A : 0xFF540812;
        int baseMid   = activePurple ? 0xFF561494 : 0xFF9E1424;
        int baseLight = activePurple ? 0xFF8338EC : 0xFFD92638;
        int borderCol = 0xFFFFFFFF; // Crisp white inner boundary on both red & purple!

        int folds = 12;
        float sway = (1.0f - ease) * 6.0f;

        // Render Left 3D Pleated Curtain
        drawCurtainHalf(g, 0, halfW, h, folds, -sway, baseDark, baseMid, baseLight, borderCol, true);

        // Render Right 3D Pleated Curtain
        drawCurtainHalf(g, w - halfW, w, h, folds, sway, baseDark, baseMid, baseLight, borderCol, false);

        // Subtle Center Seam Shadow when curtains meet
        if (ease > 0.94f) {
            int seamA = (int) ((ease - 0.94f) / 0.06f * 140);
            g.fill(w / 2 - 2, 0, w / 2 + 2, h, (seamA << 24));
        }
    }

    private static void drawCurtainHalf(GuiGraphics g, int xStart, int xEnd, int h, int folds, float sway,
                                        int dark, int mid, int light, int borderCol, boolean isLeft) {
        int span = Math.max(1, xEnd - xStart);
        float foldW = (float) span / folds;

        for (int i = 0; i < folds; i++) {
            int fx1 = xStart + Math.round(i * foldW);
            int fx2 = (i == folds - 1) ? xEnd : (xStart + Math.round((i + 1) * foldW));
            if (fx2 <= fx1) continue;

            // 3D Cylindrical Fabric Shading per Pleat (Shadow -> Mid -> Specular Highlight -> Shadow)
            int fw = fx2 - fx1;
            int q1 = fx1 + fw / 4;
            int q2 = fx1 + (fw * 2) / 4;
            int q3 = fx1 + (fw * 3) / 4;

            // Slight vertical 3D drape curve at bottom hem
            int hemDrop = (int) (Math.sin(((double) i / folds) * Math.PI) * 5.0);
            int curH = h - Math.max(0, 3 - hemDrop);

            g.fillGradient(fx1, 0, Math.max(fx1 + 1, q1), curH, shade(dark, 1.1f), dark);
            g.fillGradient(q1, 0, Math.max(q1 + 1, q2), curH, light, mid);
            g.fillGradient(q2, 0, Math.max(q2 + 1, q3), curH, mid, dark);
            g.fillGradient(q3, 0, fx2, curH, dark, shade(dark, 0.8f));
        }

        // Top Valance Pelmet Bar (3D Depth Shadow)
        g.fillGradient(xStart, 0, xEnd, 14, shade(light, 0.85f), dark);
        g.fill(xStart, 14, xEnd, 16, 0x66000000);

        // Crisp White Inner Boundary Edge
        if (isLeft) {
            g.fill(xEnd - 2, 0, xEnd, h, borderCol);
            g.fill(xEnd - 4, 0, xEnd - 2, h, 0x55FFFFFF);
        } else {
            g.fill(xStart, 0, xStart + 2, h, borderCol);
            g.fill(xStart + 2, 0, xStart + 4, h, 0x55FFFFFF);
        }
    }

    private static int shade(int col, float f) {
        int r = Mth.clamp((int) (((col >> 16) & 0xFF) * f), 0, 255);
        int g = Mth.clamp((int) (((col >> 8) & 0xFF) * f), 0, 255);
        int b = Mth.clamp((int) ((col & 0xFF) * f), 0, 255);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
