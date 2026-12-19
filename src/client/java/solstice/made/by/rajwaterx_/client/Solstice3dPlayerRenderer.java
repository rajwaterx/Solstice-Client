package solstice.made.by.rajwaterx_.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.UUID;

public class Solstice3dPlayerRenderer {
    public static Identifier getCurrentSkin() {
        if (SolsticeClientClient.activeSkinTexture != null) return SolsticeClientClient.activeSkinTexture;
        Minecraft mc = Minecraft.getInstance();
        UUID id = mc.getUser().getProfileId() != null ? mc.getUser().getProfileId() : UUID.randomUUID();
        return DefaultPlayerSkin.get(id).body().texturePath();
    }

    public static void render(GuiGraphics g, int centerX, int bottomY, float scale, float yawDeg, float pitchDeg) {
        Identifier skin = getCurrentSkin();
        Identifier cape = SolsticeClientClient.activeCapeTexture;

        float normYaw = ((yawDeg % 360f) + 360f) % 360f;
        // 180 deg = facing front toward viewer, 0/360 deg = facing back showing cape!
        double rad = Math.toRadians(normYaw - 180.0);
        float sin = (float) Math.sin(rad);
        float cos = (float) Math.cos(rad);
        boolean facingBack = cos < 0.0f;

        float s = scale / 28.0f;
        g.pose().pushMatrix();
        g.pose().translate(centerX, bottomY - 72.0f * s);
        g.pose().scale(s, s);

        int headX = (int) (sin * 4.0f);
        int headY = (int) Mth.clamp(pitchDeg * 0.14f, -5.0f, 5.0f);
        int torsoW = Math.max(8, (int) (16.0f * Math.abs(cos) + 8.0f * Math.abs(sin)));
        int tx1 = -torsoW / 2;

        // 1. Render Cape Behind Player when Facing Front
        if (!facingBack && cape != null) {
            g.blit(RenderPipelines.GUI_TEXTURED, cape, -11, 20, 1, 1, 22, 34, 10, 16, 64, 32);
        }

        // 2. Render Real Textured Legs (Front or Back UVs)
        int legU = facingBack ? 12 : 4;
        int legW = Math.max(4, torsoW / 2);
        g.blit(RenderPipelines.GUI_TEXTURED, skin, tx1, 44, legU, 20, legW, 24, 4, 12, 64, 64);
        g.blit(RenderPipelines.GUI_TEXTURED, skin, tx1 + legW, 44, legU, 20, legW, 24, 4, 12, 64, 64);

        // 3. Render Real Textured Torso (Front or Back UVs + Jacket Overlay)
        int bodyU = facingBack ? 32 : 20;
        g.blit(RenderPipelines.GUI_TEXTURED, skin, tx1, 20, bodyU, 20, torsoW, 24, 8, 12, 64, 64);
        g.blit(RenderPipelines.GUI_TEXTURED, skin, tx1, 20, bodyU, 36, torsoW, 24, 8, 12, 64, 64);

        // 4. Render Real Textured Arms
        int armU = facingBack ? 52 : 44;
        int armW = Math.max(4, (int) (6.0f * Math.abs(cos) + 5.0f * Math.abs(sin)));
        g.blit(RenderPipelines.GUI_TEXTURED, skin, tx1 - armW, 20, armU, 20, armW, 24, 4, 12, 64, 64);
        g.blit(RenderPipelines.GUI_TEXTURED, skin, tx1 + torsoW, 20, armU, 20, armW, 24, 4, 12, 64, 64);

        // 5. Render Real Textured 3D Head + Hat Layer (Front, Side, or Back UVs!)
        int headU = 8;
        if (normYaw >= 45 && normYaw < 135) headU = 16;      // Left Side
        else if (normYaw >= 225 && normYaw < 315) headU = 0;  // Right Side
        else if (facingBack) headU = 24;                      // Back of Head

        g.blit(RenderPipelines.GUI_TEXTURED, skin, -10 + headX, headY, headU, 8, 20, 20, 8, 8, 64, 64);
        // Hat / Hair Outer Layer
        g.blit(RenderPipelines.GUI_TEXTURED, skin, -11 + headX, headY - 1, headU + 32, 8, 22, 22, 8, 8, 64, 64);

        // 6. Render Real 64x32 Cape Texture in Front when Rotated to Back View!
        if (facingBack && cape != null) {
            int cw = Math.max(10, (int) (20.0f * Math.abs(cos)));
            g.blit(RenderPipelines.GUI_TEXTURED, cape, -cw / 2, 20, 1, 1, cw, 34, 10, 16, 64, 32);
        }

        g.pose().popMatrix();
    }
}
