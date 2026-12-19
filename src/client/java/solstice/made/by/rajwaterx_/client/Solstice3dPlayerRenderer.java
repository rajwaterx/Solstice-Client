package solstice.made.by.rajwaterx_.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.UUID;

public class Solstice3dPlayerRenderer {
    private static PlayerModel wideModel = null;
    private static PlayerCapeModel capeModel = null;

    private static void ensureModels() {
        Minecraft mc = Minecraft.getInstance();
        if (wideModel == null) {
            wideModel = new PlayerModel(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
        }
        if (capeModel == null) {
            capeModel = new PlayerCapeModel(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_CAPE));
        }
    }

    public static Identifier getCurrentSkin() {
        if (SolsticeClientClient.activeSkinTexture != null) return SolsticeClientClient.activeSkinTexture;
        Minecraft mc = Minecraft.getInstance();
        UUID id = mc.getUser().getProfileId() != null ? mc.getUser().getProfileId() : UUID.randomUUID();
        return DefaultPlayerSkin.get(id).body().texturePath();
    }

    public static void render(GuiGraphics g, int centerX, int bottomY, float scale, float yawDeg, float pitchDeg) {
        try {
            ensureModels();
            Identifier skinTex = getCurrentSkin();
            Identifier capeTex = SolsticeClientClient.activeCapeTexture;

            AvatarRenderState state = new AvatarRenderState();
            state.ageInTicks = (System.currentTimeMillis() % 100000L) / 50.0f;
            state.yRot = 0f;
            state.xRot = Mth.clamp(pitchDeg * 0.4f, -25f, 25f);
            state.walkAnimationPos = 0f;
            state.walkAnimationSpeed = 0f;

            wideModel.setupAnim(state);

            PoseStack ps = new PoseStack();
            ps.translate(centerX, bottomY - 36.0f * (scale / 30.0f), 100.0f);
            ps.scale(scale, scale, -scale);
            ps.mulPose(Axis.XP.rotationDegrees(Mth.clamp(pitchDeg * 0.35f, -20f, 20f)));
            ps.mulPose(Axis.YP.rotationDegrees(yawDeg));

            Minecraft mc = Minecraft.getInstance();
            var submitter = mc.gameRenderer.getSubmitNodeStorage();

            submitter.submitModel(
                wideModel,
                state,
                ps,
                RenderTypes.entityCutoutNoCull(skinTex),
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                0,
                null
            );

            if (capeTex != null) {
                ps.pushPose();
                ps.translate(0.0f, 0.0f, 0.125f);
                ps.mulPose(Axis.XP.rotationDegrees(8.0f));
                ps.mulPose(Axis.YP.rotationDegrees(180.0f));
                capeModel.setupAnim(state);
                submitter.submitModel(
                    capeModel,
                    state,
                    ps,
                    RenderTypes.entityCutoutNoCull(capeTex),
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    -1,
                    null,
                    0,
                    null
                );
                ps.popPose();
            }

            mc.gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
        } catch (Throwable t) {
            Identifier skinTex = getCurrentSkin();
            int s = (int) (scale * 0.45f);
            g.blit(RenderPipelines.GUI_TEXTURED, skinTex, centerX - s, bottomY - s * 4, 8, 8, s * 2, s * 2, 8, 8, 64, 64);
            g.blit(RenderPipelines.GUI_TEXTURED, skinTex, centerX - s, bottomY - s * 2, 20, 20, s * 2, s * 2, 8, 12, 64, 64);
        }
    }
}
