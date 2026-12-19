package solstice.made.by.rajwaterx_.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.io.File;
import java.util.UUID;
import static solstice.made.by.rajwaterx_.client.SolsticeClientClient.*;

public class SolsticeWardrobeScreen extends Screen {
    private final Screen parent;
    private int tab = 0;
    private float previewYaw = 200f, previewPitch = 10f;
    private boolean draggingModel = false;
    private double lastX, lastY, scrollY = 0, targetScrollY = 0;
    private RemotePlayer previewEntity = null;

    public SolsticeWardrobeScreen(Screen parent) {
        super(Component.literal("Solstice Wardrobe"));
        this.parent = parent;
    }

    private RemotePlayer getPreviewEntity(Minecraft mc) {
        if (mc.level == null) return null;
        if (previewEntity == null || previewEntity.level() != mc.level) {
            GameProfile gp = new GameProfile(UUID.randomUUID(), mc.getUser().getName());
            previewEntity = new RemotePlayer((ClientLevel) mc.level, gp) {
                @Override
                public PlayerSkin getSkin() {
                    PlayerSkin base = super.getSkin();
                    Identifier s = activeSkinTexture, c = activeCapeTexture;
                    ClientAsset.Texture body = s != null ? new ClientAsset.ResourceTexture(s, s) : base.body();
                    ClientAsset.Texture cape = c != null ? new ClientAsset.ResourceTexture(c, c) : base.cape();
                    ClientAsset.Texture elytra = c != null ? new ClientAsset.ResourceTexture(c, c) : base.elytra();
                    return new PlayerSkin(body, cape, elytra, PlayerModelType.WIDE, true);
                }
            };
        }
        return previewEntity;
    }

    @Override
    protected void init() {
        int pw = this.width - 36, px = 18, py = 14;
        this.addRenderableWidget(Button.builder(Component.literal("SKINS"), b -> { tab = 0; scrollY = targetScrollY = 0; playUiClick(true); }).bounds(px + 12, py + 32, 70, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal("CAPES"), b -> { tab = 1; scrollY = targetScrollY = 0; playUiClick(true); }).bounds(px + 86, py + 32, 70, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal("Reload Packs"), b -> { Minecraft.getInstance().reloadResourcePacks(); playUiClick(true); }).bounds(px + 162, py + 32, 84, 18).build());
        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> { SolsticeConfig.save(); Minecraft.getInstance().setScreen(parent); }).bounds(px + pw - 62, py + 8, 52, 18).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, this.width, this.height, 0xEE080A10, 0xEE121722);
        int theme = getThemeColor();
        int pw = this.width - 36, ph = this.height - 28, px = 18, py = 14;
        g.fill(px, py, px + pw, py + ph, 0xCC0D111A);
        g.fill(px, py, px + pw, py + 1, theme);
        g.drawString(this.font, "SOLSTICE WARDROBE  •  Drag 3D Character to Rotate", px + 12, py + 13, 0xFFFFFFFF, true);

        int boxW = 128, boxX = px + pw - boxW - 12, boxY = py + 32, boxH = ph - 44;
        g.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0x88080B12);
        g.fill(boxX, boxY, boxX + boxW, boxY + 1, 0x44FFFFFF);
        g.drawCenteredString(this.font, "Drag to Spin 360°", boxX + boxW / 2, boxY + boxH - 12, 0xFF888E99);

        Minecraft mc = Minecraft.getInstance();
        var ent = mc.player != null ? mc.player : getPreviewEntity(mc);
        if (ent != null) {
            float lookX = boxX + boxW / 2.0f - (float) Math.sin(Math.toRadians(previewYaw)) * 60.0f;
            float lookY = boxY + boxH / 2.0f - 20.0f - previewPitch;
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, boxX + 6, boxY + 8, boxX + boxW - 6, boxY + boxH - 18, 42, 0.0625f, lookX, lookY, ent);
        } else {
            SolsticeMenuScreen.drawFull3dPlayerModel(g, boxX + boxW / 2, boxY + 26, 1.35f, previewYaw, previewPitch);
        }

        int listX = px + 12, listY = py + 56, listW = pw - boxW - 34, listH = ph - 68;
        g.enableScissor(listX, listY, listX + listW, listY + listH);
        File dir = new File(mc.gameDirectory, tab == 0 ? "solstice/skins" : "solstice/capes");
        File[] files = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
        int count = 1 + (files != null ? files.length : 0);
        double maxS = Math.max(0, count * 24 - listH);
        targetScrollY = Mth.clamp(targetScrollY, 0, maxS);
        scrollY += (targetScrollY - scrollY) * 0.35;

        int y = (int) (listY - scrollY);
        boolean isDefault = (tab == 0) ? (activeSkinTexture == null) : (activeCapeTexture == null);
        g.fill(listX, y, listX + listW, y + 20, isDefault ? 0xCC1E8E3E : 0xAA161B26);
        g.drawString(this.font, tab == 0 ? "Default Steve / Alex Skin" : "None (Unequip Cape)", listX + 8, y + 6, 0xFFFFFFFF, false);
        y += 24;

        if (files != null) {
            for (File f : files) {
                boolean eq = f.getName().equals(tab == 0 ? activeSkinName : activeCapeName);
                g.fill(listX, y, listX + listW, y + 20, eq ? 0xCC1E8E3E : 0xAA161B26);
                g.drawString(this.font, f.getName().replace(".png", "").replace("_", " "), listX + 8, y + 6, 0xFFFFFFFF, false);
                g.drawString(this.font, eq ? "EQUIPPED" : "EQUIP", listX + listW - 52, y + 6, eq ? 0xFFFFFFFF : 0xFFAAAAAA, false);
                y += 24;
            }
        }
        g.disableScissor();
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        int pw = this.width - 36, ph = this.height - 28, px = 18, py = 14;
        int boxW = 128, boxX = px + pw - boxW - 12, boxY = py + 32, boxH = ph - 44;
        if (mx >= boxX && mx <= boxX + boxW && my >= boxY && my <= boxY + boxH) {
            draggingModel = true; lastX = mx; lastY = my; return true;
        }
        int listX = px + 12, listY = py + 56, listW = pw - boxW - 34, listH = ph - 68;
        if (mx >= listX && mx <= listX + listW && my >= listY && my <= listY + listH) {
            int y = (int) (listY - scrollY);
            if (my >= y && my <= y + 20) {
                if (tab == 0) { activeSkinTexture = null; activeSkinName = "Default"; }
                else { activeCapeTexture = null; activeCapeName = "None"; }
                playUiClick(false); return true;
            }
            y += 24;
            File dir = new File(Minecraft.getInstance().gameDirectory, tab == 0 ? "solstice/skins" : "solstice/capes");
            File[] files = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
            if (files != null) {
                for (File f : files) {
                    if (my >= y && my <= y + 20) {
                        loadCustomPng(f, tab == 1);
                        if (tab == 1) previewYaw = 20f;
                        playUiClick(true); return true;
                    }
                    y += 24;
                }
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent e, double dx, double dy) {
        if (draggingModel) {
            previewYaw += (float) ((e.x() - lastX) * 1.4);
            previewPitch = Mth.clamp(previewPitch + (float) ((e.y() - lastY) * 0.8), -45f, 45f);
            lastX = e.x(); lastY = e.y(); return true;
        }
        return super.mouseDragged(e, dx, dy);
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e) { draggingModel = false; return super.mouseReleased(e); }
    @Override public boolean mouseScrolled(double mx, double my, double h, double v) { targetScrollY -= v * 24.0; return true; }
}
