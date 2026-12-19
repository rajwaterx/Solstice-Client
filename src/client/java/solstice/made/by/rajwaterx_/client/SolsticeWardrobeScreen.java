package solstice.made.by.rajwaterx_.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.io.File;
import static solstice.made.by.rajwaterx_.client.SolsticeClientClient.*;

public class SolsticeWardrobeScreen extends Screen {
    private final Screen parent;
    private int tab = 0; // 0 = SKINS, 1 = CAPES
    private float previewYaw = 200f, previewPitch = 8f;
    private boolean draggingModel = false;
    private double lastX, lastY, scrollY = 0, targetScrollY = 0;

    public SolsticeWardrobeScreen(Screen parent) {
        super(Component.literal("Solstice Wardrobe"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int pw = this.width - 40, px = 20, py = 16;
        this.addRenderableWidget(Button.builder(Component.literal("SKINS"), b -> { tab = 0; scrollY = targetScrollY = 0; playUiClick(true); }).bounds(px + 14, py + 34, 72, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("CAPES"), b -> { tab = 1; scrollY = targetScrollY = 0; playUiClick(true); }).bounds(px + 92, py + 34, 72, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Reload Packs"), b -> { Minecraft.getInstance().reloadResourcePacks(); playUiClick(true); }).bounds(px + 170, py + 34, 88, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> { SolsticeConfig.save(); Minecraft.getInstance().setScreen(parent); }).bounds(px + pw - 68, py + 10, 56, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, this.width, this.height, 0xEE080A10, 0xEE121722);
        int theme = getThemeColor();
        int pw = this.width - 40, ph = this.height - 32, px = 20, py = 16;
        g.fill(px, py, px + pw, py + ph, 0xDD0D111A);
        g.fill(px, py, px + pw, py + 1, theme);
        g.drawString(this.font, "SOLSTICE WARDROBE  •  Hold & Drag 3D Character", px + 14, py + 15, 0xFFFFFFFF, true);

        int boxW = 140, boxX = px + pw - boxW - 14, boxY = py + 34, boxH = ph - 48;
        g.fill(boxX, boxY, boxX + boxW, boxY + boxH, 0x9907090F);
        g.fill(boxX, boxY, boxX + boxW, boxY + 1, 0x44FFFFFF);
        g.drawCenteredString(this.font, "Drag to Spin 360°", boxX + boxW / 2, boxY + boxH - 14, 0xFF888E99);

        Solstice3dPlayerRenderer.render(g, boxX + boxW / 2, boxY + boxH - 28, 38.0f, previewYaw, previewPitch);

        int listX = px + 14, listY = py + 60, listW = pw - boxW - 42, listH = ph - 74;
        g.enableScissor(listX, listY, listX + listW, listY + listH);
        File dir = new File(Minecraft.getInstance().gameDirectory, tab == 0 ? "solstice/skins" : "solstice/capes");
        File[] files = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
        int count = 1 + (files != null ? files.length : 0);
        double maxS = Math.max(0, count * 28 - listH);
        targetScrollY = Mth.clamp(targetScrollY, 0, maxS);
        scrollY += (targetScrollY - scrollY) * 0.35;

        int y = (int) (listY - scrollY);
        boolean isDefault = (tab == 0) ? (activeSkinTexture == null) : (activeCapeTexture == null);
        g.fill(listX, y, listX + listW, y + 24, isDefault ? 0xCC1E8E3E : 0xAA161B26);
        g.drawString(this.font, tab == 0 ? "Default Steve / Alex Skin" : "None (Unequip Cape)", listX + 10, y + 8, 0xFFFFFFFF, false);
        y += 28;

        if (files != null) {
            for (File f : files) {
                boolean eq = f.getName().equals(tab == 0 ? activeSkinName : activeCapeName);
                g.fill(listX, y, listX + listW, y + 24, eq ? 0xCC1E8E3E : 0xAA161B26);
                g.drawString(this.font, f.getName().replace(".png", "").replace("_", " "), listX + 10, y + 8, 0xFFFFFFFF, false);
                g.drawString(this.font, eq ? "EQUIPPED" : "EQUIP", listX + listW - 56, y + 8, eq ? 0xFFFFFFFF : 0xFFAAAAAA, false);
                y += 28;
            }
        }
        g.disableScissor();
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent e, boolean dbl) {
        double mx = e.x(), my = e.y();
        int pw = this.width - 40, ph = this.height - 32, px = 20, py = 16;
        int boxW = 140, boxX = px + pw - boxW - 14, boxY = py + 34, boxH = ph - 48;
        if (mx >= boxX && mx <= boxX + boxW && my >= boxY && my <= boxY + boxH) {
            draggingModel = true; lastX = mx; lastY = my; return true;
        }
        int listX = px + 14, listY = py + 60, listW = pw - boxW - 42, listH = ph - 74;
        if (mx >= listX && mx <= listX + listW && my >= listY && my <= listY + listH) {
            int y = (int) (listY - scrollY);
            if (my >= y && my <= y + 24) {
                if (tab == 0) { activeSkinTexture = null; activeSkinName = "Default"; }
                else { activeCapeTexture = null; activeCapeName = "None"; }
                playUiClick(false); return true;
            }
            y += 28;
            File dir = new File(Minecraft.getInstance().gameDirectory, tab == 0 ? "solstice/skins" : "solstice/capes");
            File[] files = dir.listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
            if (files != null) {
                for (File f : files) {
                    if (my >= y && my <= y + 24) {
                        loadCustomPng(f, tab == 1);
                        if (tab == 1) previewYaw = 20f;
                        playUiClick(true); return true;
                    }
                    y += 28;
                }
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent e, double dx, double dy) {
        if (draggingModel) {
            previewYaw += (float) ((e.x() - lastX) * 1.5);
            previewPitch = Mth.clamp(previewPitch + (float) ((e.y() - lastY) * 0.9), -45f, 45f);
            lastX = e.x(); lastY = e.y(); return true;
        }
        return super.mouseDragged(e, dx, dy);
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent e) { draggingModel = false; return super.mouseReleased(e); }
    @Override public boolean mouseScrolled(double mx, double my, double h, double v) { targetScrollY -= v * 28.0; return true; }
}
