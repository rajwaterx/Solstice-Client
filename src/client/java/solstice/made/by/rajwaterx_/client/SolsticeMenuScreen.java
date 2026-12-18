package solstice.made.by.rajwaterx_.client;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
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
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.io.File;
import java.io.FileInputStream;
import java.util.UUID;
import static solstice.made.by.rajwaterx_.client.SolsticeClientClient.*;

public class SolsticeMenuScreen extends Screen {
    public static int menuBgTheme = 0;
    private static final int[] BG_TOP = {0xFF0A1628, 0xFF2B1408, 0xFF07232E, 0xFF0B1F16, 0xFF281224, 0xFF2A090D, 0xFF160B28, 0xFF090B10};
    private static final int[] BG_BOT = {0xFF162C46, 0xFF5C2C14, 0xFF10495E, 0xFF184230, 0xFF522449, 0xFF52121A, 0xFF2E1752, 0xFF131824};
    private static final String[] BG_NAMES = {"Swamp Sunset", "Golden Village", "Coral Reef", "Lush Cave", "Cherry Grove", "Nether Bastion", "End Islands", "Obsidian"};

    private static Identifier crestTex = null;
    private static boolean crestChecked = false;
    private static final Identifier[] themeTextures = new Identifier[8];
    private static boolean themesChecked = false;
    private RemotePlayer dummyPlayer = null;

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
            GameProfile prof = new GameProfile(mc.getUser().getProfileId() != null ? mc.getUser().getProfileId() : UUID.randomUUID(), mc.getUser().getName());
            dummyPlayer = new RemotePlayer((ClientLevel) mc.level, prof) {
                @Override
                public PlayerSkin getSkin() {
                    PlayerSkin base = super.getSkin();
                    Identifier s = activeSkinTexture;
                    Identifier c = activeCapeTexture;
                    if (s == null && c == null) return base;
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
        int cx = this.width / 2 - 20;
        int cy = this.height / 2 - 8;
        int bw = 176, bh = 21;

        this.addRenderableWidget(Button.builder(Component.literal("Singleplayer"), b ->
            Minecraft.getInstance().setScreen(new SelectWorldScreen(this))
        ).bounds(cx - bw / 2, cy, bw, bh).build());

        this.addRenderableWidget(Button.builder(Component.literal("Multiplayer"), b ->
            Minecraft.getInstance().setScreen(new JoinMultiplayerScreen(this))
        ).bounds(cx - bw / 2, cy + 24, bw, bh).build());

        this.addRenderableWidget(Button.builder(Component.literal("Solstice Mods & HUD"), b ->
            Minecraft.getInstance().setScreen(new SolsticeLunarGui())
        ).bounds(cx - bw / 2, cy + 48, bw, bh).build());

        this.addRenderableWidget(Button.builder(Component.literal("MC Options"), b ->
            Minecraft.getInstance().setScreen(new OptionsScreen(this, Minecraft.getInstance().options))
        ).bounds(cx - bw / 2, cy + 72, 86, bh).build());

        this.addRenderableWidget(Button.builder(Component.literal("Theme"), b -> {
            menuBgTheme = (menuBgTheme + 1) % 8;
            SolsticeConfig.save();
            playUiClick(true);
        }).bounds(cx + 4, cy + 72, 84, bh).build());

        int px = Math.min(this.width - 52, cx + bw / 2 + 54);
        this.addRenderableWidget(Button.builder(Component.literal("Cosmetics"), b -> {
            SolsticeLunarGui gui = new SolsticeLunarGui();
            gui.openSkinsTab();
            Minecraft.getInstance().setScreen(gui);
        }).bounds(px - 36, cy + 68, 72, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Default MC Menu"), b -> {
            customMainMenu = false;
            SolsticeConfig.save();
            Minecraft.getInstance().setScreen(new TitleScreen());
        }).bounds(8, 8, 102, 18).build());
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean dbl) {
        if (SolsticeUpdater.updateAvailable) {
            int uw = this.font.width(SolsticeUpdater.statusText) + 14;
            int ux = this.width - uw - 8;
            if (event.x() >= ux && event.x() <= ux + uw && event.y() >= 8 && event.y() <= 24) {
                if (!SolsticeUpdater.updateInstalled && !SolsticeUpdater.isDownloading) {
                    SolsticeUpdater.downloadAndInstallAsync();
                    playUiClick(true);
                }
                return true;
            }
        }
        return super.mouseClicked(event, dbl);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (themeTextures[menuBgTheme] != null) {
            g.blit(RenderPipelines.GUI_TEXTURED, themeTextures[menuBgTheme], 0, 0, 0, 0, this.width, this.height, this.width, this.height);
            g.fill(0, 0, this.width, this.height, 0x44000000);
        } else {
            g.fillGradient(0, 0, this.width, this.height, BG_TOP[menuBgTheme], BG_BOT[menuBgTheme]);
        }

        int cx = this.width / 2 - 20;
        int topY = this.height / 2 - 96;

        if (crestTex != null) {
            g.blit(RenderPipelines.GUI_TEXTURED, crestTex, cx - 56, topY - 4, 0, 0, 112, 62, 112, 62);
        } else {
            g.fill(cx - 22, topY, cx + 22, topY + 42, 0x55FFFFFF);
            g.fill(cx - 20, topY + 2, cx + 20, topY + 40, 0xFF0E121A);
            g.fill(cx - 10, topY + 8, cx + 10, topY + 12, 0xFFFFFFFF);
            g.fill(cx - 10, topY + 12, cx - 6, topY + 19, 0xFFFFFFFF);
            g.fill(cx - 10, topY + 19, cx + 10, topY + 23, 0xFFFFFFFF);
            g.fill(cx + 6, topY + 23, cx + 10, topY + 30, 0xFFFFFFFF);
            g.fill(cx - 10, topY + 30, cx + 10, topY + 34, 0xFFFFFFFF);
            g.drawCenteredString(this.font, "SOLSTICE CLIENT", cx, topY + 48, 0xFFFFFFFF);
        }
        g.drawCenteredString(this.font, "Theme: " + BG_NAMES[menuBgTheme] + "  •  1.21.11", cx, topY + 62, 0xFFDDDDDD);

        // Standing 3D Character Following Cursor!
        int bw = 176, cy = this.height / 2 - 8;
        int px = Math.min(this.width - 52, cx + bw / 2 + 54);
        g.fill(px - 36, cy - 12, px + 36, cy + 64, 0x660B0E14);
        g.fill(px - 36, cy - 12, px + 36, cy - 11, 0x55FFFFFF);

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, px - 34, cy - 10, px + 34, cy + 62, 30, 0.0625f, mouseX, mouseY, mc.player);
        } else if (getMenuDummyPlayer(mc) != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, px - 34, cy - 10, px + 34, cy + 62, 30, 0.0625f, mouseX, mouseY, getMenuDummyPlayer(mc));
        } else {
            // 3D-Style Cursor-Tracking Character Avatar When Offline/Pre-World!
            float dx = Math.max(-1.0f, Math.min(1.0f, (mouseX - px) / 80.0f));
            float dy = Math.max(-1.0f, Math.min(1.0f, (mouseY - (cy + 10)) / 80.0f));
            int hx = px + (int)(dx * 3), hy = cy + 2 + (int)(dy * 2);
            // Cape behind body if equipped
            if (activeCapeTexture != null) g.fill(px - 9, cy + 16, px + 9, cy + 44, 0xFFAA00FF);
            // Head + Hair + Eyes tracking cursor
            g.fill(hx - 8, hy, hx + 8, hy + 16, 0xFFD9A077);
            g.fill(hx - 8, hy, hx + 8, hy + 4, 0xFF3B2618);
            int ex = hx + (int)(dx * 2), ey = hy + 7 + (int)(dy * 1);
            g.fill(ex - 5, ey, ex - 2, ey + 2, 0xFFFFFFFF);
            g.fill(ex - 4, ey, ex - 2, ey + 2, 0xFF3A4999);
            g.fill(ex + 2, ey, ex + 5, ey + 2, 0xFFFFFFFF);
            g.fill(ex + 2, ey, ex + 4, ey + 2, 0xFF3A4999);
            // Torso (Teal Steve Shirt or Custom Tint)
            g.fill(px - 8, cy + 18, px + 8, cy + 38, activeSkinTexture != null ? 0xFF1E8E3E : 0xFF00A8A8);
            // Arms
            g.fill(px - 12, cy + 18, px - 8, cy + 37, 0xFFD9A077);
            g.fill(px + 8, cy + 18, px + 12, cy + 37, 0xFFD9A077);
            // Legs
            g.fill(px - 8, cy + 38, px - 1, cy + 56, 0xFF2B3A8C);
            g.fill(px + 1, cy + 38, px + 8, cy + 56, 0xFF2B3A8C);
        }

        // Bottom Bar
        g.fill(0, this.height - 20, this.width, this.height, 0xAA080A0E);
        String user = nameProtect ? fakeNick : mc.getUser().getName();
        g.drawString(this.font, "Logged in as: " + user, 8, this.height - 14, 0xFFCCCCCC, false);
        String rightTxt = "Solstice Client v8.0 • Made by rajwaterx";
        g.drawString(this.font, rightTxt, this.width - 8 - this.font.width(rightTxt), this.height - 14, 0xFF888E99, false);

        if (SolsticeUpdater.updateAvailable) {
            String uTxt = SolsticeUpdater.statusText;
            int uw = this.font.width(uTxt) + 14;
            int ux = this.width - uw - 8;
            g.fill(ux, 8, ux + uw, 24, SolsticeUpdater.updateInstalled ? 0xCC1E8E3E : 0xCC1E5F9E);
            g.drawCenteredString(this.font, uTxt, ux + uw / 2, 12, 0xFFFFFFFF);
        }
        super.render(g, mouseX, mouseY, delta);
    }
}
