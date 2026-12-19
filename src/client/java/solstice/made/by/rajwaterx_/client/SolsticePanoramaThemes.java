package solstice.made.by.rajwaterx_.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.File;
import java.util.Random;

public class SolsticePanoramaThemes {
    public static final String[] BIOME_NAMES = {
        "Mangrove Swamp (3D Panorama)",
        "Cherry Grove (3D Panorama)",
        "Lush Caves (3D Panorama)",
        "Coral Reef (3D Panorama)",
        "Crimson Bastion (3D Panorama)",
        "End Highlands (3D Panorama)",
        "Deep Dark City (3D Panorama)",
        "Alpine Peaks (3D Panorama)"
    };

    private static final PanoramaRenderer[] RENDERERS = new PanoramaRenderer[8];
    private static boolean initialized = false;

    public static void ensurePanoramas() {
        if (initialized) return;
        initialized = true;
        Minecraft mc = Minecraft.getInstance();
        File baseDir = new File(mc.gameDirectory, "solstice/panoramas");
        baseDir.mkdirs();

        for (int b = 0; b < 8; b++) {
            Identifier baseId = Identifier.fromNamespaceAndPath("solstice-client", "pano_" + b);
            for (int face = 0; face < 6; face++) {
                Identifier faceId = Identifier.fromNamespaceAndPath("solstice-client", "pano_" + b + "_" + face);
                NativeImage img = generateBiomeFace(b, face, 256);
                final int fb = b, ff = face;
                DynamicTexture dt = new DynamicTexture(() -> "solstice_pano_" + fb + "_" + ff, img);
                mc.getTextureManager().register(faceId, dt);
            }
            RENDERERS[b] = new PanoramaRenderer(new CubeMap(baseId));
        }
    }

    public static void render(GuiGraphics g, int biomeIdx, int w, int h, float delta) {
        int idx = Math.floorMod(biomeIdx, 8);
        if (initialized && RENDERERS[idx] != null) {
            try {
                RENDERERS[idx].render(g, w, h, true);
                return;
            } catch (Throwable ignored) {}
        }
        int[][] fallback = {
            {0xFF3E5C42, 0xFF7CA36B}, {0xFF6BA6FF, 0xFFFFD1E8}, {0xFF1A2920, 0xFF2D4A36}, {0xFF0077B6, 0xFF48CAE4},
            {0xFF2B090C, 0xFF6B141A}, {0xFF0B0614, 0xFF24133D}, {0xFF03080D, 0xFF0A1D26}, {0xFF1E3C72, 0xFFA1C4FD}
        };
        g.fillGradient(0, 0, w, h, fallback[idx][0], fallback[idx][1]);
    }

    // Procedurally paints rich 3D-shaded Minecraft voxel biome faces (0=front,1=right,2=back,3=left,4=top,5=bottom)
    private static NativeImage generateBiomeFace(int biome, int face, int size) {
        NativeImage img = new NativeImage(size, size, true);
        Random rng = new Random(biome * 997L + face * 31L);

        // Biome Color Palettes: [skyTop, skyHor, groundMain, groundAlt, foliage/accent, water/glow]
        int[][] pal = {
            {0xFF3E5C42, 0xFF7CA36B, 0xFF3B4D2B, 0xFF4D4A3E, 0xFF2E5A27, 0xFF28463E}, // 0: Mangrove Swamp
            {0xFF6BA6FF, 0xFFFFD1E8, 0xFF5DA148, 0xFF73B858, 0xFFFF8EC7, 0xFFFFB7DC}, // 1: Cherry Grove
            {0xFF1A2920, 0xFF2D4A36, 0xFF4A6B32, 0xFF5C4738, 0xFF689F38, 0xFFFFB300}, // 2: Lush Caves
            {0xFF0077B6, 0xFF48CAE4, 0xFFD9C589, 0xFF0096C7, 0xFFFF5A8A, 0xFF90E0EF}, // 3: Coral Reef
            {0xFF2B090C, 0xFF6B141A, 0xFF4A1218, 0xFF221C24, 0xFF9E1B24, 0xFFFF6D00}, // 4: Crimson Bastion
            {0xFF0B0614, 0xFF24133D, 0xFFD6CF98, 0xFFB8B07B, 0xFF6A2C91, 0xFFE0AAFF}, // 5: End Highlands
            {0xFF03080D, 0xFF0A1D26, 0xFF161A20, 0xFF0B2E36, 0xFF00BFA5, 0xFF1DE9B6}, // 6: Deep Dark
            {0xFF1E3C72, 0xFFA1C4FD, 0xFFEAF4FC, 0xFF6E7F91, 0xFF234D36, 0xFF72EFDD}  // 7: Alpine Peaks
        };
        int[] c = pal[biome];

        if (face == 4) { // TOP SKY FACE
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    int col = blend(c[0], c[1], (float) Math.hypot(x - size / 2f, y - size / 2f) / (size * 0.7f));
                    if (biome == 5 && rng.nextInt(90) == 0) col = 0xFFFFFFFF; // End stars
                    img.setPixelABGR(x, y, toAbgr(col));
                }
            }
            return img;
        }
        if (face == 5) { // BOTTOM GROUND/WATER FACE
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    int bx = (x / 16), by = (y / 16);
                    int col = ((bx + by) % 2 == 0) ? c[5] : c[2];
                    if (biome == 0 && (bx * 7 + by * 13) % 9 == 0) col = 0xFF3E7A2C; // Lily pads!
                    img.setPixelABGR(x, y, toAbgr(col));
                }
            }
            return img;
        }

        // HORIZON FACES (0..3) — Seamless 360° wrapping terrain, trees, vines & water!
        double faceOffset = face * (Math.PI / 2.0);
        for (int x = 0; x < size; x++) {
            double angle = faceOffset + ((double) x / size) * (Math.PI / 2.0);
            int hillY = (int) (size * 0.48 + Math.sin(angle * 3.0 + biome) * 22 + Math.cos(angle * 7.0) * 10);
            int waterY = (int) (size * 0.64);

            for (int y = 0; y < size; y++) {
                int col;
                if (y < hillY) {
                    // Sky gradient + distant canopy
                    float t = (float) y / Math.max(1, hillY);
                    col = blend(c[0], c[1], t);
                    if (biome == 5 && rng.nextInt(140) == 0) col = 0xFFFFFFFF;
                } else if (y < waterY) {
                    // Voxel Terrain Blocks (16px grid shading)
                    boolean edge = (y - hillY) < 6;
                    col = edge ? c[4] : (((x / 12 + y / 12) % 2 == 0) ? c[2] : c[3]);
                    if ((x / 12) % 5 == 0 && (y % 12 == 0)) col = shade(col, 0.85f);
                } else {
                    // Foreground Water / Lava / End Stone Floor
                    float wt = (float) (y - waterY) / (size - waterY);
                    col = blend(c[5], shade(c[5], 0.65f), wt);
                    if (biome == 0 && ((x / 14 + y / 10) % 11 == 0)) col = 0xFF3D7A2A; // Swamp lily pads
                    if (biome == 3 && ((x / 10 + y / 10) % 7 == 0)) col = c[4]; // Coral clusters
                }
                img.setPixelABGR(x, y, toAbgr(col));
            }

            // Hanging Vines / Leaves / Glow Berries from Top Canopy (like Mangrove Swamp & Lush Caves!)
            if (biome == 0 || biome == 1 || biome == 2) {
                int vineLen = (int) (18 + 38 * Math.abs(Math.sin(angle * 9.0 + (x / 8))));
                if ((x / 6) % 2 == 0) {
                    for (int vy = 0; vy < Math.min(size - 1, vineLen); vy++) {
                        int vCol = (biome == 2 && vy > vineLen - 5) ? 0xFFFFB300 : c[4];
                        img.setPixelABGR(x, vy, toAbgr(vCol));
                    }
                }
            }

            // Tree Trunks / Pillars / Chorus Stalks
            if ((x % 32) >= 13 && (x % 32) <= 17) {
                int trunkTop = hillY - 34;
                for (int ty = Math.max(0, trunkTop); ty < Math.min(size, waterY + 4); ty++) {
                    img.setPixelABGR(x, ty, toAbgr(c[3]));
                }
                // Foliage Crown
                for (int fy = Math.max(0, trunkTop - 16); fy < Math.min(size, trunkTop + 6); fy++) {
                    for (int fx = Math.max(0, x - 10); fx <= Math.min(size - 1, x + 10); fx++) {
                        if (Math.hypot(fx - x, fy - (trunkTop - 5)) <= 11) {
                            img.setPixelABGR(fx, fy, toAbgr(c[4]));
                        }
                    }
                }
            }
        }
        return img;
    }

    private static int blend(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int r = (int) (r1 + (r2 - r1) * t), g = (int) (g1 + (g2 - g1) * t), b = (int) (b1 + (b2 - b1) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int shade(int col, float f) {
        int r = (int) (((col >> 16) & 0xFF) * f);
        int g = (int) (((col >> 8) & 0xFF) * f);
        int b = (int) ((col & 0xFF) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int toAbgr(int argb) {
        int a = (argb >>> 24) & 0xFF, r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }
}
