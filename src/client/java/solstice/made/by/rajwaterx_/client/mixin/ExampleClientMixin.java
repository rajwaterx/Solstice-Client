package solstice.made.by.rajwaterx_.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import solstice.made.by.rajwaterx_.client.SolsticeClientClient;

@Mixin(Minecraft.class)
public abstract class ExampleClientMixin {
    @Shadow private int rightClickDelay;

    @Inject(method = "tick", at = @At("HEAD"))
    private void solstice$fastPlaceTick(CallbackInfo ci) {
        if (SolsticeClientClient.fastPlace && this.rightClickDelay > SolsticeClientClient.fastPlaceDelay) {
            Minecraft mc = (Minecraft) (Object) this;
            if (mc.player != null && SolsticeClientClient.canFastPlace(mc.player)) {
                this.rightClickDelay = SolsticeClientClient.fastPlaceDelay;
            }
        }
    }
}

@Mixin(Entity.class)
abstract class FreelookEntityMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void solstice$freelookTurn(double yRot, double xRot, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self instanceof LocalPlayer && SolsticeClientClient.isFreelookActive()) {
            SolsticeClientClient.freelookYaw += (float) (yRot * 0.15);
            SolsticeClientClient.freelookPitch = Math.max(-89.9f, Math.min(89.9f, SolsticeClientClient.freelookPitch + (float) (xRot * 0.15)));
            ci.cancel();
        }
    }
}

@Mixin(Camera.class)
abstract class FreelookCameraMixin {
    @Shadow protected abstract void setRotation(float yRot, float xRot);
    @Shadow protected abstract void move(float zoom, float dy, float dx);
    @Shadow protected abstract float getMaxZoom(float maxZoom);

    @Inject(method = "setup", at = @At("TAIL"))
    private void solstice$applyFreelookCamera(Level level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        if (entity instanceof LocalPlayer && SolsticeClientClient.isFreelookActive()) {
            this.setRotation(SolsticeClientClient.freelookYaw, SolsticeClientClient.freelookPitch);
            if (detached) this.move(-this.getMaxZoom(4.0f), 0.0f, 0.0f);
        }
    }
}

@Mixin(ClientLevel.ClientLevelData.class)
abstract class TimeChangerMixin {
    @Inject(method = "getDayTime", at = @At("RETURN"), cancellable = true)
    private void solstice$customTime(CallbackInfoReturnable<Long> cir) {
        if (SolsticeClientClient.timeChangerMode > 0) {
            long t = switch (SolsticeClientClient.timeChangerMode) {
                case 1 -> 1000L;
                case 2 -> 12500L;
                case 3 -> 18000L;
                default -> (System.currentTimeMillis() / 1000L) % 24000L;
            };
            cir.setReturnValue(t);
        }
    }
}

@Mixin(Level.class)
abstract class WeatherChangerMixin {
    @Inject(method = "getRainLevel", at = @At("RETURN"), cancellable = true)
    private void solstice$customRain(float delta, CallbackInfoReturnable<Float> cir) {
        Level self = (Level) (Object) this;
        if (self.isClientSide() && SolsticeClientClient.weatherChangerMode > 0) {
            cir.setReturnValue(SolsticeClientClient.weatherChangerMode >= 2 ? 1.0f : 0.0f);
        }
    }

    @Inject(method = "getThunderLevel", at = @At("RETURN"), cancellable = true)
    private void solstice$customThunder(float delta, CallbackInfoReturnable<Float> cir) {
        Level self = (Level) (Object) this;
        if (self.isClientSide() && SolsticeClientClient.weatherChangerMode > 0) {
            cir.setReturnValue(SolsticeClientClient.weatherChangerMode == 3 ? 1.0f : 0.0f);
        }
    }
}

@Mixin(MouseHandler.class)
abstract class ZoomScrollMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void solstice$zoomScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (SolsticeClientClient.isZooming) {
            SolsticeClientClient.zoomTargetFov = Math.max(8.0f, Math.min(60.0f, SolsticeClientClient.zoomTargetFov - (float) vertical * 4.0f));
            ci.cancel();
        }
    }
}

@Mixin(LightTexture.class)
abstract class FullbrightMixin {
    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private static void solstice$fullbright(net.minecraft.world.level.dimension.DimensionType type, int lightLevel, CallbackInfoReturnable<Float> cir) {
        if (SolsticeClientClient.fullbright && SolsticeClientClient.fullbrightMode == 0) {
            cir.setReturnValue(SolsticeClientClient.fullbrightPercent / 100.0f);
        }
    }
}

@Mixin(ItemInHandRenderer.class)
abstract class HandScaleMixin {
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void solstice$scaleFirstPersonItem(LivingEntity entity, ItemStack stack, ItemDisplayContext context, PoseStack poseStack, SubmitNodeCollector collector, int combinedLight, CallbackInfo ci) {
        if (!(entity instanceof LocalPlayer)) return;
        boolean isFirstPerson = context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        if (!isFirstPerson) return;

        if (SolsticeClientClient.lowShield && stack.is(Items.SHIELD)) {
            if (!SolsticeClientClient.lowShieldOnlyIdle || !entity.isUsingItem()) {
                poseStack.translate(0.0, -SolsticeClientClient.lowShieldOffset, 0.0);
            }
        }
        if (SolsticeClientClient.itemScaleEnabled) {
            boolean main = (context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
            float s = main ? SolsticeClientClient.mainHandScale : SolsticeClientClient.offHandScale;
            float ox = main ? SolsticeClientClient.mainHandX : SolsticeClientClient.offHandX;
            float oy = main ? SolsticeClientClient.mainHandY : SolsticeClientClient.offHandY;
            float rot = main ? SolsticeClientClient.mainHandRot : SolsticeClientClient.offHandRot;
            poseStack.translate(ox, oy, 0.0);
            poseStack.mulPose(Axis.ZP.rotationDegrees(rot));
            poseStack.scale(s, s, s);
        }
    }
}

@Mixin(SingleQuadParticle.class)
abstract class ParticleScaleMixin {
    @Inject(method = "getQuadSize", at = @At("RETURN"), cancellable = true)
    private void solstice$scaleParticles(float scaleFactor, CallbackInfoReturnable<Float> cir) {
        if (SolsticeClientClient.particleScaleEnabled) {
            cir.setReturnValue(cir.getReturnValue() * SolsticeClientClient.globalParticleScale);
        }
    }
}

@Mixin(GameRenderer.class)
abstract class HurtCamMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void solstice$customHurtCam(PoseStack poseStack, float partialTicks, CallbackInfo ci) {
        if (SolsticeClientClient.hurtCamEnabled && SolsticeClientClient.hurtCamIntensity == 0) {
            ci.cancel();
        }
    }
}

@Mixin(BossHealthOverlay.class)
abstract class BossBarMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void solstice$toggleBossBar(GuiGraphics graphics, CallbackInfo ci) {
        if (!SolsticeClientClient.showBossBar) ci.cancel();
    }
}

@Mixin(PlayerTabOverlay.class)
abstract class TabListMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void solstice$toggleTabList(GuiGraphics graphics, int width, Scoreboard scoreboard, Objective objective, CallbackInfo ci) {
        if (!SolsticeClientClient.showTabList) ci.cancel();
    }
}

@Mixin(Gui.class)
abstract class ScoreboardMixin {
    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void solstice$toggleScoreboard(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
        if (!SolsticeClientClient.showScoreboard) ci.cancel();
    }

    @Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void solstice$toggleActionBar(Component message, boolean animateColor, CallbackInfo ci) {
        if (!SolsticeClientClient.showActionBar) ci.cancel();
    }

    @Inject(method = "renderTextureOverlay", at = @At("HEAD"), cancellable = true)
    private void solstice$noPumpkinBlur(GuiGraphics graphics, Identifier texture, float alpha, CallbackInfo ci) {
        if (SolsticeClientClient.noPumpkinOverlay && texture.getPath().contains("pumpkinblur")) ci.cancel();
    }

    @Inject(method = "renderSpyglassOverlay", at = @At("HEAD"), cancellable = true)
    private void solstice$noSpyglass(GuiGraphics graphics, float scale, CallbackInfo ci) {
        if (SolsticeClientClient.noSpyglassOverlay) ci.cancel();
    }

    @Inject(method = "renderVignette", at = @At("HEAD"), cancellable = true)
    private void solstice$noVignette(GuiGraphics graphics, Entity entity, CallbackInfo ci) {
        if (SolsticeClientClient.noVignette) ci.cancel();
    }

    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void solstice$noPortal(GuiGraphics graphics, float alpha, CallbackInfo ci) {
        if (SolsticeClientClient.noPortalOverlay) ci.cancel();
    }
}

@Mixin(AbstractClientPlayer.class)
abstract class PlayerSkinMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void solstice$overrideSkinAndCape(CallbackInfoReturnable<PlayerSkin> cir) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !self.getUUID().equals(mc.player.getUUID())) return;
        Identifier customSkin = SolsticeClientClient.activeSkinTexture;
        Identifier customCape = SolsticeClientClient.activeCapeTexture;
        if (customSkin == null && customCape == null) return;
        PlayerSkin old = cir.getReturnValue();
        ClientAsset.Texture body = customSkin != null ? new ClientAsset.ResourceTexture(customSkin, customSkin) : old.body();
        ClientAsset.Texture cape = customCape != null ? new ClientAsset.ResourceTexture(customCape, customCape) : old.cape();
        ClientAsset.Texture elytra = customCape != null ? new ClientAsset.ResourceTexture(customCape, customCape) : old.elytra();
        cir.setReturnValue(new PlayerSkin(body, cape, elytra, old.model(), old.secure()));
    }
}
