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
        {"v26.0 (Current)", "Upgraded Auto-Updater with Zalith version-path auto-detect + Glowing Update Button."},
        {"v24.0", "Added 3D Pleated Red & Purple Curtains with crisp white inner boundaries."},
        {"v23.0", "Fixed Low Fire downward matrix offset + Dedicated Updates & Version History Menu."},
        {"v22.0", "Added 8 3D Rotating Minecraft Biome Panoramas + Curtain Transition."},
        {"v21.0", "Added Fabric Mod Menu & Resource Packs quick buttons on Main Menu."},
        {"v20.0", "Exact Lunar Right-Shift Mod Menu, Working Search/Macros, Textured 3D Skin/Cape & Replay Viewer."},
        {"v19.0", "Added Real 3D PlayerModel & Cape Renderer, All Mods Default OFF, Native Mobile Keyboard EditBoxes."},
        {"v18.0", "Added 5 End & Nether 60 FPS Live Shader Themes (End Chorus Islands, Ruined Portal, Soul Sand Valley)."},
        {"v17.0", "Fixed Camera Motion Blur, Real 3D World Projected Waypoints, Working HUD Category & Perspective Health Hearts."},
        {"v16.0", "Separated SKINS and CAPES into distinct tabs + Unlimited Dynamic Macros (+ ADD MACRO & Loop)."},
        {"v15.0", "Built Lunar + Essential Hybrid Main Menu with Account Switcher, 3D Wardrobe & Right Action Panel."},
        {"v11.0", "Added Dedicated SWORD, MACE & CPVP Categories with 20+ PvP Modules."},
        {"v1.0", "Initial Release of Solstice Client for Minecraft 1.21.11 Fabric (Made by rajwaterx)."}
    };

    public SolsticeUpdatesScreen(Screen parent) {
        super(Component.literal("Solstice Updates & Changelog"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int pw = this.width - 40, px = 20, py = 16;
        this.addRenderableWidget(Button.builder(Component.literal("Check for Updates"), b -> {
            SolsticeUpdater.checkForUpdatesAsync();
            playUiClick(true);
        }).bounds(px + 14, py + 58, 114, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Install Update"), b -> {
            if (SolsticeUpdater.updateAvailable && !SolsticeUpdater.isDownloading) {
                SolsticeUpdater.downloadAndInstallAsync();
            } else {
                SolsticeUpdater.checkForUpdatesAsync();
            }
            playUiClick(true);
        }).bounds(px + 136, py + 58, 120, 20).build());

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

        int cardX = px + 14, cardY = py + 34, cardW = pw - 28;
        g.fill(cardX, cardY, cardX + cardW, cardY + 50, 0xAA161B26);
        g.fill(cardX, cardY, cardX + 3, cardY + 50, SolsticeUpdater.updateAvailable ? 0xFF00E676 : theme);

        String statusColorTxt = SolsticeUpdater.updateInstalled ? ("§a" + SolsticeUpdater.statusText)
            : (SolsticeUpdater.updateAvailable ? ("§aNEW UPDATE READY: " + SolsticeUpdater.latestTag + " — Tap Install Update!")
            : ("§fInstalled: " + SolsticeUpdater.CURRENT_VERSION + "  •  Status: §7" + SolsticeUpdater.statusText));
        g.drawString(this.font, statusColorTxt, cardX + 10, cardY + 8, 0xFFFFFFFF, false);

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

        // Pulsing Glowing Halo Around "Install Update" Button Whenever an Update is Available!
        if (SolsticeUpdater.updateAvailable) {
            double t = (System.currentTimeMillis() % 2000L) / 1000.0;
            int pulse = (int) (130 + 115 * Math.sin(t * Math.PI));
            int bx1 = px + 136, by1 = py + 58, bx2 = bx1 + 120, by2 = by1 + 20;
            int outerCol = ((pulse / 2) << 24) | 0x00E676;
            int innerCol = (pulse << 24) | 0x00E676;
            g.fill(bx1 - 3, by1 - 3, bx2 + 3, by2 + 3, outerCol);
            g.fill(bx1 - 1, by1 - 1, bx2 + 1, by1, innerCol);
            g.fill(bx1 - 1, by2, bx2 + 1, by2 + 1, innerCol);
            g.fill(bx1 - 1, by1, bx1, by2, innerCol);
            g.fill(bx2, by1, bx2 + 1, by2, innerCol);
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        targetScrollY -= v * 28.0;
        return true;
    }
}
