package solstice.made.by.rajwaterx_.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import java.io.File;

public class SolsticeWardrobe {
    public static void generateDefaults() {
        File mcDir = Minecraft.getInstance().gameDirectory;
        File skinsDir = new File(mcDir, "solstice/skins");
        File capesDir = new File(mcDir, "solstice/capes");
        skinsDir.mkdirs();
        capesDir.mkdirs();

        makeCape(new File(capesDir, "Solstice_Crown.png"), 0xFF141824, 0xFFFFFFFF, 0xFFFFD600);
        makeCape(new File(capesDir, "Crimson_Eclipse.png"), 0xFF2B080E, 0xFFFF3B5C, 0xFFFFFFFF);
        makeCape(new File(capesDir, "Ocean_Wave.png"), 0xFF061E36, 0xFF00A8FF, 0xFF88E5FF);
        makeCape(new File(capesDir, "Emerald_Dragon.png"), 0xFF072616, 0xFF00E676, 0xFFB9F6CA);
        makeCape(new File(capesDir, "Royal_Gold.png"), 0xFF2B1F05, 0xFFFFD600, 0xFFFFF59D);
        makeCape(new File(capesDir, "Amethyst_Star.png"), 0xFF1D0A30, 0xFFAA00FF, 0xFFE1BEE7);
        makeCape(new File(capesDir, "Obsidian_Shadow.png"), 0xFF090A0D, 0xFF3A4152, 0xFF90A4AE);
        makeCape(new File(capesDir, "Rainbow_Prism.png"), 0xFF111111, 0xFFFF3B5C, 0xFF00E676);

        makeSkin(new File(skinsDir, "Solstice_Knight.png"), 0xFFD9A077, 0xFF222836, 0xFF00A8FF, 0xFF141820);
        makeSkin(new File(skinsDir, "Crimson_Ninja.png"), 0xFFE0AC8B, 0xFF18181C, 0xFFFF3B5C, 0xFF101014);
        makeSkin(new File(skinsDir, "Cyber_Blue.png"), 0xFFD9A077, 0xFF0B2545, 0xFF00E5FF, 0xFF08182E);
        makeSkin(new File(skinsDir, "Emerald_Guardian.png"), 0xFFD9A077, 0xFF0D3B24, 0xFF00E676, 0xFF082416);
        makeSkin(new File(skinsDir, "Gold_Paladin.png"), 0xFFE0AC8B, 0xFF4A3508, 0xFFFFD600, 0xFF2B1E04);
        makeSkin(new File(skinsDir, "Shadow_Assassin.png"), 0xFFC68E6B, 0xFF121318, 0xFFAA00FF, 0xFF0A0B0E);
    }

    private static void makeCape(File out, int bg, int border, int emblem) {
        if (out.exists()) return;
        try (NativeImage img = new NativeImage(64, 32, true)) {
            for (int y = 0; y < 32; y++) {
                for (int x = 0; x < 64; x++) {
                    int col = bg;
                    if (x < 12 && y < 17) {
                        if (x == 1 || x == 10 || y == 1 || y == 15) col = border;
                        else if (x >= 4 && x <= 7 && y >= 5 && y <= 11) col = emblem;
                    }
                    img.setPixelABGR(x, y, toAbgr(col));
                }
            }
            img.writeToFile(out);
        } catch (Exception ignored) {}
    }

    private static void makeSkin(File out, int skin, int shirt, int trim, int pants) {
        if (out.exists()) return;
        try (NativeImage img = new NativeImage(64, 64, true)) {
            fillRect(img, 0, 0, 64, 64, 0x00000000);
            fillRect(img, 8, 8, 16, 16, skin);
            fillRect(img, 8, 8, 16, 10, 0xFF2B1D14);
            fillRect(img, 9, 12, 11, 13, 0xFFFFFFFF);
            fillRect(img, 10, 12, 11, 13, trim);
            fillRect(img, 13, 12, 15, 13, 0xFFFFFFFF);
            fillRect(img, 13, 12, 14, 13, trim);
            fillRect(img, 20, 20, 28, 32, shirt);
            fillRect(img, 23, 21, 25, 29, trim);
            fillRect(img, 44, 20, 48, 32, shirt);
            fillRect(img, 36, 52, 40, 64, shirt);
            fillRect(img, 4, 20, 8, 32, pants);
            fillRect(img, 20, 52, 24, 64, pants);
            img.writeToFile(out);
        } catch (Exception ignored) {}
    }

    private static void fillRect(NativeImage img, int x1, int y1, int x2, int y2, int argb) {
        int abgr = toAbgr(argb);
        for (int y = y1; y < y2; y++) for (int x = x1; x < x2; x++) img.setPixelABGR(x, y, abgr);
    }

    private static int toAbgr(int argb) {
        int a = (argb >>> 24) & 0xFF, r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }
}
