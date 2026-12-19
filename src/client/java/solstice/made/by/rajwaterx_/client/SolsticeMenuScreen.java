package solstice.made.by.rajwaterx_.client;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.io.File;
import java.io.FileInputStream;
import java.util.Optional;
import java.util.UUID;
import static solstice.made.by.rajwaterx_.client.SolsticeClientClient.*;

public class SolsticeMenuScreen extends Screen {
    public static int menuBgTheme = 8; // Default to Aurora Borealis Live Theme!
    private static final int[] BG_TOP = {0xFF0A1628, 0xFF2B1408, 0xFF07232E, 0xFF0B1F16, 0xFF281224, 0xFF2A090D, 0xFF160B28, 0xFF090B10};
    private static final int[] BG_BOT = {0xFF162C46, 0xFF5C2C14, 0xFF10495E, 0xFF184230, 0xFF522449, 0xFF52121A, 0xFF2E1752, 0xFF131824};
    private static final String[] BG_NAMES = {"Swamp Sunset", "Golden Village", "Coral Reef", "Lush Cave", "Cherry Grove", "Nether Bastion", "End Islands", "Obsidian"};

    private static Identifier crestTex = null;
    private static boolean crestChecked = false;
    private static final Identifier[] themeTextures = new Identifier[8];
    private static boolean themesChecked = false;

    private RemotePlayer dummyPlayer = null;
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

    private RemotePlayer getMenuDummyPlayer(Minecraft mc) {
        if (mc.level == null) return null;
        if (dummyPlayer == null || dummyPlayer.level() != mc.level) {
            GameProfile prof = new GameProfile(UUID.randomUUID(), mc.getUser().getName());
            dummyPlayer = new RemotePlayer((ClientLevel) mc.level, prof) {
                @Override
                public PlayerSkin getSkin() {
                    PlayerSkin base = super.getSkin();
                    Identifier s = activeSkinTexture;
                    Identifier c = activeCapeTexture;
                    ClientAsset.Texture body = s != null ? new ClientAsset.ResourceTexture(s, s) : base.body();
                    ClientAsset.Texture cape = c != null ? new ClientAsset.ResourceTexture(c, c) : base.cape();
                    ClientAsset.Texture elytra = c != null ? new ClientAsset.ResourceTexture(c, c) : base.elytra();
                    return new PlayerSkin(body, cape, elytra, PlayerModelType.WIDE, true);
                }
            };
        }
        return dummyPlayer;
    }

    @Override
    protected void init() {
        loadMenuAssets();
        Minecraft mc = Minecraft.getInstance();
        int cx = this.width / 2;
        int cy = this.height / 2 - 6;

        // Top-Left Lunar/Essential Account Switcher Pill
        String user = nameProtect ? fakeNick : mc.getUser().getName();
        this.addRenderableWidget(Button.builder(Component.literal("   " + user + "  ▾"), b -> {
            showAccountSwitcher = !showAccountSwitcher;
            if (showAccountSwitcher) {
                accountNameBox = new EditBox(this.font, 10, 32, 118, 18, Component.literal("Username"));
                accountNameBox.setMaxLength(16);
                accountNameBox.setValue(mc.getUser().getName());
                this.addRenderableWidget(accountNameBox);
            } else if (accountNameBox != null) {
                this.removeWidget(accountNameBox);
                accountNameBox = null;
            }
            playUiClick(true);
        }).bounds(10, 8, 118, 20).build());

        // Left Side: Wardrobe Button Below 3D Character
        this.addRenderableWidget(Button.builder(Component.literal("WARDROBE"), b -> {
            playUiClick(true);
            mc.setScreen(new SolsticeWardrobeScreen(this));
        }).bounds(24, this.height - 46, 86, 19).build());

        // Center Lunar Client Main Action Stack (Wide Singleplayer + Split Multiplayer/Mods + Bottom Utility Dock)
        int bw = 192;
        this.addRenderableWidget(Button.builder(Component.literal("SINGLEPLAYER"), b -> mc.setScreen(new SelectWorldScreen(this))).bounds(cx - bw / 2, cy, bw, 22).build());
        this.addRenderableWidget(Button.builder(Component.literal("MULTIPLAYER"), b -> mc.setScreen(new JoinMultiplayerScreen(this))).bounds(cx - bw / 2, cy + 25, 94, 21).build());
        this.addRenderableWidget(Button.builder(Component.literal("SOLSTICE MODS"), b -> mc.setScreen(new SolsticeLunarGui())).bounds(cx + 2, cy + 25, 94, 21).build());

        // Lunar-Style Bottom Quick-Action Pill Dock (Options, Theme, Screens, Vanilla MC)
        int dockY = cy + 50, pillW = 45, gap = 4;
        int dockStart = cx - (pillW * 4 + gap * 3) / 2;
        this.addRenderableWidget(Button.builder(Component.literal("OPTIONS"), b -> mc.setScreen(new OptionsScreen(this, mc.options))).bounds(dockStart, dockY, pillW, 19).build());
        this.addRenderableWidget(Button.builder(Component.literal("THEME"), b -> {
            menuBgTheme = (menuBgTheme + 1) % 16; SolsticeConfig.save(); playUiClick(true);
        }).bounds(dockStart + (pillW + gap), dockY, pillW, 19).build());
        this.addRenderableWidget(Button.builder(Component.literal("SHOTS"), b -> {
            File ssDir = new File(mc.gameDirectory, "screenshots"); ssDir.mkdirs(); Util.getPlatform().openFile(ssDir); playUiClick(true);
        }).bounds(dockStart + (pillW + gap) * 2, dockY, pillW, 19).build());
        this.addRenderableWidget(Button.builder(Component.literal("VANILLA"), b -> {
            customMainMenu = false; SolsticeConfig.save(); mc.setScreen(new TitleScreen());
        }).bounds(dockStart + (pillW + gap) * 3, dockY, pillW, 19).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (menuBgTheme >= 8) {
            SolsticeAnimatedThemes.render(g, menuBgTheme - 8, this.width, this.height);
        } else if (themeTextures[menuBgTheme] != null) {
            g.blit(RenderPipelines.GUI_TEXTURED, themeTextures[menuBgTheme], 0, 0, 0, 0, this.width, this.height, this.width, this.height);
            g.fill(0, 0, this.width, this.height, 0x44000000);
        } else {
            g.fillGradient(0, 0, this.width, this.height, BG_TOP[menuBgTheme], BG_BOT[menuBgTheme]);
        }

        // Subtle Lunar Top Vignette Bar
        g.fillGradient(0, 0, this.width, 36, 0x9906080C, 0x0006080C);

        int cx = this.width / 2, topY = this.height / 2 - 92;
        if (crestTex != null) {
            g.blit(RenderPipelines.GUI_TEXTURED, crestTex, cx - 56, topY - 4, 0, 0, 112, 62, 112, 62);
        } else {
            // Sleek Lunar-Style Centered Crest + Bold Tracking Title
            g.fill(cx - 20, topY, cx + 20, topY + 38, 0x44FFFFFF);
            g.fill(cx - 18, topY + 2, cx + 18, topY + 36, 0xDD0B0E14);
            g.fill(cx - 9, topY + 7, cx + 9, topY + 11, 0xFFFFFFFF);
            g.fill(cx - 9, topY + 11, cx - 5, topY + 17, 0xFFFFFFFF);
            g.fill(cx - 9, topY + 17, cx + 9, topY + 21, 0xFFFFFFFF);
            g.fill(cx + 5, topY + 21, cx + 9, topY + 27, 0xFFFFFFFF);
            g.fill(cx - 9, topY + 27, cx + 9, topY + 31, 0xFFFFFFFF);
            g.drawCenteredString(this.font, "S O L S T I C E   C L I E N T", cx, topY + 45, 0xFFFFFFFF);
        }
        String tName = menuBgTheme >= 8 ? SolsticeAnimatedThemes.ANIM_NAMES[menuBgTheme - 8] : BG_NAMES[menuBgTheme];
        g.drawCenteredString(this.font, tName + " (" + (menuBgTheme + 1) + "/16)", cx, topY + 58, 0xFFBBBBBB);

        // Standing 3D Character on Left Side (Hold & Drag to Spin 360°)
        int px = 67, py = this.height / 2 - 38;
        Minecraft mc = Minecraft.getInstance();
        var ent = mc.player != null ? mc.player : getMenuDummyPlayer(mc);
        if (ent != null) {
            float lookX = px - (float) Math.sin(Math.toRadians(modelYaw)) * 60.0f;
            float lookY = py + 30.0f - modelPitch;
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, 20, py - 10, 114, this.height - 50, 38, 0.0625f, lookX, lookY, ent);
        } else {
            drawFull3dPlayerModel(g, px, py + 8, 1.15f, modelYaw, modelPitch);
        }

        // Lunar Minimal Bottom Footer
        g.fill(0, this.height - 18, this.width, this.height, 0x9906080C);
        g.drawString(this.font, "Solstice Client 1.21.11", 8, this.height - 13, 0xFFCCCCCC, false);
        String rightTxt = "Not affiliated with Mojang AB • Made by rajwaterx";
        g.drawString(this.font, rightTxt, this.width - 8 - this.font.width(rightTxt), this.height - 13, 0xFF888E99, false);

        super.render(g, mouseX, mouseY, delta);

        // Mini-Head Icon Inside Top-Left Account Switcher Pill
        g.fill(14, 12, 26, 24, 0xFFD9A077);
        g.fill(14, 12, 26, 15, 0xFF2B1D14);
        g.fill(16, 17, 18, 19, 0xFF3A4999);
        g.fill(22, 17, 24, 19, 0xFF3A4999);

        if (showAccountSwitcher && accountNameBox != null) {
            g.fill(10, 52, 128, 70, 0xDD1E8E3E);
            g.drawCenteredString(this.font, "APPLY ACCOUNT", 69, 57, 0xFFFFFFFF);
        }

        // Top-Right Lunar Auto-Update Pill
        String upLabel = SolsticeUpdater.updateAvailable ? SolsticeUpdater.statusText : "v14.0 • Up to Date";
        int uw = this.font.width(upLabel) + 14;
        int ux = this.width - uw - 10;
        int uBg = SolsticeUpdater.updateAvailable ? (SolsticeUpdater.updateInstalled ? 0xCC1E8E3E : 0xCC1E5F9E) : 0x88141822;
        g.fill(ux, 8, ux + uw, 26, uBg);
        g.drawCenteredString(this.font, upLabel, ux + uw / 2, 13, 0xFFFFFFFF);
    }

    public static void drawFull3dPlayerModel(GuiGraphics g, int cx, int topY, float scale, float yawDeg, float pitchDeg) {
        float rad = (float) Math.toRadians(yawDeg);
        float sin = (float) Math.sin(rad), cos = (float) Math.cos(rad);
        boolean backView = cos > 0.1f;

        int skinCol = 0xFFD9A077, skinShade = 0xFFB8805B, hairCol = 0xFF2B1D14;
        int shirtCol = activeSkinTexture != null ? 0xFF1E8E3E : 0xFF00A8A8;
        int shirtShade = activeSkinTexture != null ? 0xFF14662C : 0xFF007A7A;
        int pantsCol = 0xFF2B3A8C, pantsShade = 0xFF1E2966;

        g.pose().pushMatrix();
        g.pose().translate(cx, topY);
        g.pose().scale(scale, scale);

        int headShiftX = (int) (-sin * 3);
        int headShiftY = (int) (pitchDeg * 0.12f);

        if (!backView && activeCapeTexture != null) g.fill(-10, 18, 10, 52, 0xFF1E2436);

        int legOff = (int) (sin * 2);
        g.fill(-8 + legOff, 38, 0 + legOff, 58, pantsCol);
        g.fill(0 + legOff, 38, 8 + legOff, 58, pantsShade);

        int leftArmX = (int) (-12 * cos - 2 * sin);
        int rightArmX = (int) (8 * cos - 2 * sin);
        g.fill(leftArmX, 18, leftArmX + 4, 38, shirtShade);
        g.fill(leftArmX, 32, leftArmX + 4, 38, skinShade);
        g.fill(rightArmX, 18, rightArmX + 4, 38, shirtCol);
        g.fill(rightArmX, 32, rightArmX + 4, 38, skinCol);

        g.fill(-8, 18, 8, 38, shirtCol);
        if (sin > 0.15f) g.fill(4, 18, 8, 38, shirtShade);
        else if (sin < -0.15f) g.fill(-8, 18, -4, 38, shirtShade);

        if (backView && activeCapeTexture != null) {
            g.fill(-9, 18, 9, 52, 0xFF222838);
            g.fill(-8, 19, 8, 51, getThemeColor());
            g.fill(-3, 24, 3, 34, 0xFFFFFFFF);
        }

        g.fill(-8 + headShiftX, headShiftY, 8 + headShiftX, 16 + headShiftY, skinCol);
        g.fill(-8 + headShiftX, headShiftY, 8 + headShiftX, (backView ? 12 : 4) + headShiftY, hairCol);
        if (!backView) {
            int eyeX = headShiftX + (int) (-sin * 2);
            g.fill(-5 + eyeX, 7 + headShiftY, -2 + eyeX, 9 + headShiftY, 0xFFFFFFFF);
            g.fill(-4 + eyeX, 7 + headShiftY, -2 + eyeX, 9 + headShiftY, 0xFF3A4999);
            g.fill(2 + eyeX, 7 + headShiftY, 5 + eyeX, 9 + headShiftY, 0xFFFFFFFF);
            g.fill(2 + eyeX, 7 + headShiftY, 4 + eyeX, 9 + headShiftY, 0xFF3A4999);
            g.fill(-2 + eyeX, 11 + headShiftY, 2 + eyeX, 13 + headShiftY, skinShade);
        }
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean dbl) {
        double mx = event.x(), my = event.y();
        if (showAccountSwitcher && accountNameBox != null && mx >= 10 && mx <= 128 && my >= 52 && my <= 70) {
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
        int py = this.height / 2 - 38;
        if (mx >= 16 && mx <= 118 && my >= py - 12 && my <= this.height - 48) {
            draggingModel = true; lastDragX = mx; lastDragY = my; return true;
        }
        String upLabel = SolsticeUpdater.updateAvailable ? SolsticeUpdater.statusText : "v14.0 • Up to Date";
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
            modelYaw += (float) ((e.x() - lastDragX) * 1.4);
            modelPitch = Mth.clamp(modelPitch + (float) ((e.y() - lastDragY) * 0.8), -45f, 45f);
            lastDragX = e.x(); lastDragY = e.y(); return true;
        }
        return super.mouseDragged(e, dx, dy);
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e) { draggingModel = false; return super.mouseReleased(e); }
}
