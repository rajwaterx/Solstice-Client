package solstice.made.by.rajwaterx_.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import java.io.File;
import java.io.FileInputStream;
import java.util.Optional;
import java.util.UUID;
import static solstice.made.by.rajwaterx_.client.SolsticeClientClient.*;

public class SolsticeMenuScreen extends Screen {
    public static int menuBgTheme = 0;
    private static long curtainStartMs = 0L;
    private static int pendingTheme = -1;
    private static final int[] BG_TOP = {0xFF0A1628, 0xFF2B1408, 0xFF07232E, 0xFF0B1F16, 0xFF281224, 0xFF2A090D, 0xFF160B28, 0xFF090B10};
    private static final int[] BG_BOT = {0xFF162C46, 0xFF5C2C14, 0xFF10495E, 0xFF184230, 0xFF522449, 0xFF52121A, 0xFF2E1752, 0xFF131824};
    private static final String[] BG_NAMES = {"Swamp Sunset", "Golden Village", "Coral Reef", "Lush Cave", "Cherry Grove", "Nether Bastion", "End Islands", "Obsidian"};

    private static Identifier crestTex = null;
    private static boolean crestChecked = false;
    private static final Identifier[] themeTextures = new Identifier[8];
    private static boolean themesChecked = false;

    private float modelYaw = 195f, modelPitch = 6f;
    private boolean draggingModel = false, showAccountSwitcher = false;
    private double lastDragX, lastDragY;
    private EditBox accountNameBox = null;

    public SolsticeMenuScreen() { super(Component.literal("Solstice Client")); }

    private void loadMenuAssets() {
        Minecraft mc = Minecraft.getInstance();
        if (!crestChecked) {
            crestChecked = true;
            File f = new File(mc.gameDirectory, "solstice/logo.png");
            if (f.exists()) {
                try (FileInputStream in = new FileInputStream(f)) {
                    DynamicTexture dt = new DynamicTexture(() -> "solstice_crest", NativeImage.read(in));
                    crestTex = Identifier.fromNamespaceAndPath("solstice-client", "menu_crest");
                    mc.getTextureManager().register(crestTex, dt);
                } catch (Exception ignored) {}
            }
        }
        if (!themesChecked) {
            themesChecked = true;
            new File(mc.gameDirectory, "solstice/themes").mkdirs();
            for (int i = 0; i < 8; i++) {
                File tf = new File(mc.gameDirectory, "solstice/themes/theme" + (i + 1) + ".png");
                if (tf.exists()) {
                    final int idx = i;
                    try (FileInputStream in = new FileInputStream(tf)) {
                        DynamicTexture dt = new DynamicTexture(() -> "solstice_theme_" + idx, NativeImage.read(in));
                        themeTextures[i] = Identifier.fromNamespaceAndPath("solstice-client", "theme_" + i);
                        mc.getTextureManager().register(themeTextures[i], dt);
                    } catch (Exception ignored) {}
                }
            }
        }
    }

    @Override
    protected void init() {
        loadMenuAssets();
        Minecraft mc = Minecraft.getInstance();
        int cx = this.width / 2;
        int cy = this.height / 2 - 12;

        // Essential Layout: Account Switcher Directly Above the 3D Player on the Left!
        int leftColX = 18, leftColW = 116;
        int modelTopY = this.height / 2 - 44;
        String user = nameProtect ? fakeNick : mc.getUser().getName();
        this.addRenderableWidget(Button.builder(Component.literal("   " + user + " ▾"), b -> {
            showAccountSwitcher = !showAccountSwitcher;
            if (showAccountSwitcher) {
                accountNameBox = new EditBox(this.font, leftColX, modelTopY - 2, leftColW, 18, Component.literal("Username"));
                accountNameBox.setMaxLength(16);
                accountNameBox.setValue(mc.getUser().getName());
                this.addRenderableWidget(accountNameBox);
                this.setFocused(accountNameBox);
            } else if (accountNameBox != null) {
                this.removeWidget(accountNameBox);
                accountNameBox = null;
            }
            playUiClick(true);
        }).bounds(leftColX, modelTopY - 24, leftColW, 20).build());

        // Wardrobe Button Directly Below 3D Player
        this.addRenderableWidget(Button.builder(Component.literal("Wardrobe"), b -> {
            playUiClick(true);
            mc.setScreen(new SolsticeWardrobeScreen(this));
        }).bounds(leftColX + 12, this.height - 46, 92, 20).build());

        // Center Spacious Action Stack
        int bw = 186;
        this.addRenderableWidget(Button.builder(Component.literal("Singleplayer"), b -> mc.setScreen(new SelectWorldScreen(this))).bounds(cx - bw / 2, cy, bw, 22).build());
        this.addRenderableWidget(Button.builder(Component.literal("Multiplayer"), b -> mc.setScreen(new JoinMultiplayerScreen(this))).bounds(cx - bw / 2, cy + 26, 90, 21).build());
        this.addRenderableWidget(Button.builder(Component.literal("Solstice Mods"), b -> mc.setScreen(new SolsticeLunarGui())).bounds(cx + 6, cy + 26, 90, 21).build());
        this.addRenderableWidget(Button.builder(Component.literal("MC Options"), b -> mc.setScreen(new OptionsScreen(this, mc.options))).bounds(cx - bw / 2, cy + 51, 90, 21).build());
        this.addRenderableWidget(Button.builder(Component.literal("Theme (" + (menuBgTheme + 1) + "/29)"), b -> {
            int base = (pendingTheme >= 0) ? pendingTheme : menuBgTheme;
            pendingTheme = (base + 1) % 29;
            curtainStartMs = System.currentTimeMillis();
            b.setMessage(Component.literal("Theme (" + (pendingTheme + 1) + "/29)"));
            playUiClick(true);
        }).bounds(cx + 6, cy + 51, 90, 21).build());

        // Right Essential Action Column
        int rx = this.width - 102, rw = 90, ry = cy - 14;
        this.addRenderableWidget(Button.builder(Component.literal("Host World"), b -> mc.setScreen(new SelectWorldScreen(this))).bounds(rx, ry, rw, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Social"), b -> mc.setScreen(new JoinMultiplayerScreen(this))).bounds(rx, ry + 24, rw, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Pictures"), b -> {
            File ssDir = new File(mc.gameDirectory, "screenshots"); ssDir.mkdirs(); Util.getPlatform().openFile(ssDir); playUiClick(true);
        }).bounds(rx, ry + 48, rw, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Replays"), b -> {
            playUiClick(true);
            try {
                Class<?> modCls = Class.forName("com.replaymod.replay.ReplayModReplay");
                Object instance = modCls.getField("instance").get(null);
                Class<?> guiCls = Class.forName("com.replaymod.replay.gui.screen.GuiReplayViewer");
                Object viewer = guiCls.getConstructor(modCls).newInstance(instance);
                viewer.getClass().getMethod("display").invoke(viewer);
            } catch (Throwable t) {
                mc.setScreen(new SelectWorldScreen(this));
            }
        }).bounds(rx, ry + 72, rw, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Settings"), b -> mc.setScreen(new SolsticeLunarGui())).bounds(rx, ry + 96, rw, 20).build());

        // 3 Utility Buttons Below Settings
        this.addRenderableWidget(Button.builder(Component.literal("MC"), b -> {
            customMainMenu = false; SolsticeConfig.save(); mc.setScreen(new TitleScreen());
        }).bounds(rx, ry + 120, 28, 19).build());
        this.addRenderableWidget(Button.builder(Component.literal("RL"), b -> {
            mc.reloadResourcePacks(); playUiClick(true);
        }).bounds(rx + 31, ry + 120, 28, 19).build());
        this.addRenderableWidget(Button.builder(Component.literal("UP"), b -> {
            if (SolsticeUpdater.updateAvailable && !SolsticeUpdater.isDownloading) SolsticeUpdater.downloadAndInstallAsync();
            else SolsticeUpdater.checkForUpdatesAsync();
            playUiClick(true);
        }).bounds(rx + 62, ry + 120, 28, 19).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Update Curtain Midpoint Swap
        float curtainClose = 0.0f;
        if (curtainStartMs > 0L) {
            long elapsed = System.currentTimeMillis() - curtainStartMs;
            if (elapsed < 320L) {
                curtainClose = elapsed / 320.0f; // Closing curtains!
            } else if (elapsed < 640L) {
                if (pendingTheme >= 0) {
                    menuBgTheme = pendingTheme;
                    pendingTheme = -1;
                    SolsticeConfig.save();
                }
                curtainClose = 1.0f - ((elapsed - 320L) / 320.0f); // Opening curtains!
            } else {
                curtainStartMs = 0L;
            }
        }

        if (menuBgTheme < 8) {
            SolsticePanoramaThemes.render(g, menuBgTheme, this.width, this.height, delta);
            g.fill(0, 0, this.width, this.height, 0x22000000);
        } else if (menuBgTheme < 16) {
            int wi = menuBgTheme - 8;
            if (themeTextures[wi] != null) {
                g.blit(RenderPipelines.GUI_TEXTURED, themeTextures[wi], 0, 0, 0, 0, this.width, this.height, this.width, this.height);
                g.fill(0, 0, this.width, this.height, 0x33000000);
            } else {
                g.fillGradient(0, 0, this.width, this.height, BG_TOP[wi], BG_BOT[wi]);
            }
        } else {
            SolsticeAnimatedThemes.render(g, menuBgTheme - 16, this.width, this.height);
        }

        int cx = this.width / 2, topY = this.height / 2 - 96;
        if (crestTex != null) {
            g.blit(RenderPipelines.GUI_TEXTURED, crestTex, cx - 56, topY - 4, 0, 0, 112, 62, 112, 62);
        } else {
            g.fill(cx - 20, topY, cx + 20, topY + 38, 0x44FFFFFF);
            g.fill(cx - 18, topY + 2, cx + 18, topY + 36, 0xDD0B0E14);
            g.fill(cx - 9, topY + 7, cx + 9, topY + 11, 0xFFFFFFFF);
            g.fill(cx - 9, topY + 11, cx - 5, topY + 17, 0xFFFFFFFF);
            g.fill(cx - 9, topY + 17, cx + 9, topY + 21, 0xFFFFFFFF);
            g.fill(cx + 5, topY + 21, cx + 9, topY + 27, 0xFFFFFFFF);
            g.fill(cx - 9, topY + 27, cx + 9, topY + 31, 0xFFFFFFFF);
            g.drawCenteredString(this.font, "S O L S T I C E   C L I E N T", cx, topY + 45, 0xFFFFFFFF);
        }
        String tName = menuBgTheme < 8 ? SolsticePanoramaThemes.BIOME_NAMES[menuBgTheme] : (menuBgTheme < 16 ? BG_NAMES[menuBgTheme - 8] : SolsticeAnimatedThemes.ANIM_NAMES[menuBgTheme - 16]);
        g.drawCenteredString(this.font, tName, cx, topY + 58, 0xFFBBBBBB);

        // Real 3D Textured Player Model & Cape on the Left (Hold & Drag to Spin 360°)
        int leftColX = 18, leftColW = 116;
        int modelTopY = this.height / 2 - 44;
        Solstice3dPlayerRenderer.render(g, leftColX + leftColW / 2, this.height - 54, 34.0f, modelYaw, modelPitch);

        // Bottom Bar
        g.fill(0, this.height - 18, this.width, this.height, 0x9906080C);
        g.drawString(this.font, "Solstice Client 1.21.11 / Fabric", 8, this.height - 13, 0xFFCCCCCC, false);
        String rightTxt = "Not affiliated with Mojang AB • Made by rajwaterx";
        g.drawString(this.font, rightTxt, this.width - 8 - this.font.width(rightTxt), this.height - 13, 0xFF888E99, false);

        super.render(g, mouseX, mouseY, delta);

        // Real Skin Face Avatar Inside Account Switcher Pill Above 3D Character
        Identifier skinTex = Solstice3dPlayerRenderer.getCurrentSkin();
        g.blit(RenderPipelines.GUI_TEXTURED, skinTex, leftColX + 4, modelTopY - 20, 8, 8, 12, 12, 8, 8, 64, 64);

        if (showAccountSwitcher && accountNameBox != null) {
            g.fill(leftColX, modelTopY + 18, leftColX + leftColW, modelTopY + 36, 0xDD1E8E3E);
            g.drawCenteredString(this.font, "APPLY ACCOUNT", leftColX + leftColW / 2, modelTopY + 23, 0xFFFFFFFF);
        }

        String upLabel = SolsticeUpdater.statusText;
        int uw = this.font.width(upLabel) + 14;
        int ux = this.width - uw - 10;
        int uBg = SolsticeUpdater.updateAvailable ? (SolsticeUpdater.updateInstalled ? 0xCC1E8E3E : 0xCC1E5F9E) : 0x88141822;
        g.fill(ux, 8, ux + uw, 26, uBg);
        g.drawCenteredString(this.font, upLabel, ux + uw / 2, 13, 0xFFFFFFFF);
        // Theatrical Closing & Opening Curtain Animation on Theme Switch
        if (curtainClose > 0.001f) {
            float ease = curtainClose * curtainClose * (3.0f - 2.0f * curtainClose);
            int halfW = (int) ((this.width / 2.0f + 4) * ease);
            int accent = getThemeColor();
            g.fill(0, 0, halfW, this.height, 0xFF07090E);
            g.fill(halfW - 2, 0, halfW, this.height, accent);
            g.fill(this.width - halfW, 0, this.width, this.height, 0xFF07090E);
            g.fill(this.width - halfW, 0, this.width - halfW + 2, this.height, accent);
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean dbl) {
        double mx = event.x(), my = event.y();
        int leftColX = 18, leftColW = 116;
        int modelTopY = this.height / 2 - 44;
        if (showAccountSwitcher && accountNameBox != null && mx >= leftColX && mx <= leftColX + leftColW && my >= modelTopY + 18 && my <= modelTopY + 36) {
            String newName = accountNameBox.getValue().trim();
            if (!newName.isEmpty()) {
                Minecraft mc = Minecraft.getInstance();
                User u = new User(newName, UUID.nameUUIDFromBytes(("OfflinePlayer:" + newName).getBytes()), "0", Optional.empty(), Optional.empty());
                ((solstice.made.by.rajwaterx_.client.mixin.MinecraftUserAccessor) mc).solstice$setUser(u);
                showAccountSwitcher = false;
                this.removeWidget(accountNameBox);
                accountNameBox = null;
                this.rebuildWidgets();
                playUiClick(true);
            }
            return true;
        }
        if (mx >= leftColX && mx <= leftColX + leftColW && my >= modelTopY && my <= this.height - 48) {
            draggingModel = true; lastDragX = mx; lastDragY = my; return true;
        }
        String upLabel = SolsticeUpdater.statusText;
        int uw = this.font.width(upLabel) + 14;
        int ux = this.width - uw - 10;
        if (mx >= ux && mx <= ux + uw && my >= 8 && my <= 26) {
            if (SolsticeUpdater.updateAvailable && !SolsticeUpdater.updateInstalled && !SolsticeUpdater.isDownloading) {
                SolsticeUpdater.downloadAndInstallAsync();
            } else {
                SolsticeUpdater.checkForUpdatesAsync();
            }
            playUiClick(true);
            return true;
        }
        return super.mouseClicked(event, dbl);
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent e, double dx, double dy) {
        if (draggingModel) {
            modelYaw += (float) ((e.x() - lastDragX) * 1.5);
            modelPitch = Mth.clamp(modelPitch + (float) ((e.y() - lastDragY) * 0.9), -45f, 45f);
            lastDragX = e.x(); lastDragY = e.y(); return true;
        }
        return super.mouseDragged(e, dx, dy);
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e) { draggingModel = false; return super.mouseReleased(e); }
}
