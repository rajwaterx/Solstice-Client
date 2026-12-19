package solstice.made.by.rajwaterx_.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import static solstice.made.by.rajwaterx_.client.SolsticeClientClient.*;

public class SolsticeUpdatesScreen extends Screen {
    private final Screen parent;
    private double scrollY = 0, targetScrollY = 0;

    private static final String[][] CHANGELOG = {
        {"v23.0 (Current)", "Fixed Low Fire downward matrix offset + Dedicated Updates & Full Version Changelog Menu."},
        {"v22.0", "Added 8 3D Rotating Minecraft Biome Panoramas + Smooth Closing & Opening Curtain Transition."},
        {"v21.0", "Added Fabric Mod Menu & Resource Packs Folder quick buttons on Main Menu."},
        {"v20.0", "Exact Lunar Client Right-Shift Mod Menu, Working Search/Macros, Textured 3D Skin/Cape & Replay Viewer."},
        {"v19.0", "Added Real 3D PlayerModel & Cape Renderer, All Mods Default OFF, Native Mobile Keyboard EditBoxes."},
        {"v18.0", "Added 5 End & Nether 60 FPS Live Shader Themes (End Chorus Islands, Ruined Portal, Soul Sand Valley)."},
        {"v17.0", "Fixed Camera Motion Blur, Real 3D World Projected Waypoints, Working HUD Category & Perspective Health Hearts."},
        {"v16.0", "Separated SKINS and CAPES into distinct tabs + Unlimited Dynamic Macros (+ ADD MACRO & Loop)."},
        {"v15.0", "Built Lunar + Essential Hybrid Main Menu with Account Switcher, 3D Wardrobe & Right Action Panel."},
        {"v13.0", "Added 8 Smooth 60 FPS Animated Live Themes (Aurora, End Void, Cherry Blossom, Deep Dark, Synthwave)."},
        {"v11.0", "Added Dedicated SWORD, MACE & CPVP Categories with 20+ PvP Modules (BetterHitReg, Mace Smash, Anchor HUD)."},
        {"v10.0", "Added No Pumpkin Blur Mixin & Multi-Layer Velocity Motion Blur."},
        {"v9.0", "Added GitHub Cloud Auto-Build & In-Game Auto-Updater + 14 Built-in Skins & Capes Wardrobe."},
        {"v8.0", "Added Custom Main Menu, Draggable Slider Bars, Low Shield, Custom Health/Saturation & IST Clock."},
        {"v5.0", "Added Waypoints, Chat Macros, Custom Sky Tint, World Time Changer, Freelook & Hit/Kill Sounds."},
        {"v1.0", "Initial Release of Solstice Client for Minecraft 1.21.11 Fabric (Made by rajwaterx)."}
    };

    public SolsticeUpdatesScreen(Screen parent) {
        super(Component.literal("Solstice Updates & Changelog"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int pw = this.width - 40, px = 20, py = 16;
        this.addRenderableWidget(Button.builder(Component.literal("Check Now"), b -> {
            SolsticeUpdater.checkForUpdatesAsync();
            playUiClick(true);
        }).bounds(px + 14, py + 58, 96, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Install Latest Update"), b -> {
            if (SolsticeUpdater.updateAvailable && !SolsticeUpdater.isDownloading) {
                SolsticeUpdater.downloadAndInstallAsync();
            } else {
                SolsticeUpdater.checkForUpdatesAsync();
            }
            playUiClick(true);
        }).bounds(px + 116, py + 58, 134, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> {
            Minecraft.getInstance().setScreen(parent);
        }).bounds(px + pw - 68, py + 10, 56, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, this.width, this.height, 0xEE080A10, 0xEE121722);
        int theme = getThemeColor();
        int pw = this.width - 40, ph = this.height - 32, px = 20, py = 16;
        g.fill(px, py, px + pw, py + ph, 0xDD0D111A);
        g.fill(px, py, px + pw, py + 1, theme);
        g.drawString(this.font, "SOLSTICE CLIENT  •  UPDATES & VERSION HISTORY", px + 14, py + 15, 0xFFFFFFFF, true);

        // Live Update Status Card
        int cardX = px + 14, cardY = py + 34, cardW = pw - 28;
        g.fill(cardX, cardY, cardX + cardW, cardY + 50, 0xAA161B26);
        g.fill(cardX, cardY, cardX + 3, cardY + 50, SolsticeUpdater.updateAvailable ? 0xFF00E676 : theme);

        String statusColorTxt = SolsticeUpdater.updateInstalled ? ("§a" + SolsticeUpdater.statusText)
            : (SolsticeUpdater.updateAvailable ? ("§aNew Update Available: " + SolsticeUpdater.latestTag + " (" + SolsticeUpdater.statusText + ")")
            : ("§fInstalled: " + SolsticeUpdater.CURRENT_VERSION + "  •  Status: §7" + SolsticeUpdater.statusText));
        g.drawString(this.font, statusColorTxt, cardX + 10, cardY + 8, 0xFFFFFFFF, false);

        // Scrollable Past Updates Changelog
        int listX = px + 14, listY = py + 92, listW = pw - 28, listH = ph - 104;
        g.drawString(this.font, "ALL PAST UPDATES & CHANGELOG (" + CHANGELOG.length + " Releases):", listX, listY - 10, 0xFF888E99, false);
        g.enableScissor(listX, listY, listX + listW, listY + listH);

        double maxS = Math.max(0, CHANGELOG.length * 34 - listH);
        targetScrollY = Mth.clamp(targetScrollY, 0, maxS);
        scrollY += (targetScrollY - scrollY) * 0.35;

        int y = (int) (listY - scrollY);
        for (int i = 0; i < CHANGELOG.length; i++) {
            g.fill(listX, y, listX + listW, y + 30, i == 0 ? 0xCC1B2434 : 0x88141822);
            if (i == 0) g.fill(listX, y, listX + 2, y + 30, theme);
            g.drawString(this.font, CHANGELOG[i][0], listX + 8, y + 4, i == 0 ? 0xFF00E676 : 0xFFFFFFFF, true);
            g.drawString(this.font, CHANGELOG[i][1], listX + 8, y + 16, 0xFFBBBBBB, false);
            y += 34;
        }
        g.disableScissor();
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        targetScrollY -= v * 28.0;
        return true;
    }
}
