package solstice.made.by.rajwaterx_.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

import java.io.File;
import java.io.FileInputStream;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SolsticeClientClient implements ClientModInitializer {
    public static boolean autoSprint = false, sprintOmni = false, sprintKeepInWater = false;
    public static boolean toggleSneak = false, sneakInMenus = false;
    public static boolean fastPlace = false;
    public static int fastPlaceMode = 0, fastPlaceDelay = 0;

    public static boolean freelook = false, freelookResetOnRelease = false;
    public static float freelookYaw = 0f, freelookPitch = 0f;
    private static boolean wasFreelookDown = false;

    public static boolean lowShield = false, lowShieldOnlyIdle = false;
    public static float lowShieldOffset = 0.25f;
    public static boolean lowFire = false;
    public static float lowFireHeight = 0.45f;

    public static boolean autoGgEnabled = false, chatMentionPing = false, autoReconnectEnabled = false;
    public static int autoGgMsgIndex = 0;
    private static long lastAutoGgMs = 0L;
    public static String macro1 = "gg", macro2 = "wp!", macro3 = "/hub", macro4 = "gl hf!";
    public static final java.util.List<String> customMacros = new java.util.ArrayList<>(java.util.List.of("gg", "wp!", "/hub", "gl hf!", "nice fight!"));
    public static ServerData lastServerData = null;

    public static boolean betterSounds = false, killSoundsEnabled = false, mendingAlert = false;
    public static int hitSoundType = 0, killSoundType = 0;
    public static float hitSoundPitch = 1.3f, hitSoundVolume = 0.8f, alertVolume = 0.8f;
    private static boolean wasArmorDamaged = false;

    public static boolean hitColorEnabled = false;
    public static int hitFlashColor = 0x55FF2244, hitFlashDuration = 6, hitFlashTicks = 0;
    public static int critParticleMultiplier = 1;
    public static boolean sweepTintEnabled = false;
    public static int sweepTintColor = 0x4400A8FF;
    public static boolean hurtCamEnabled = false;
    public static int hurtCamIntensity = 0;

    public static int timeChangerMode = 0, weatherChangerMode = 0;
    public static boolean customSkyTint = false;
    public static int skyTintColor = 0x220066FF;
    public static boolean blockHighlightOverlay = false;
    public static int blockHighlightColor = 0xFFFFFFFF;
    public static boolean blockHighlightRgb = false;

    public static boolean zoomSmooth = false;
    public static float zoomDefaultFov = 25.0f, zoomTargetFov = 25.0f, currentZoomFov = 90.0f;
    public static boolean isZooming = false;

    public static boolean fullbright = false;
    public static int fullbrightMode = 0, fullbrightPercent = 100;
    public static boolean antiBlindness = false, antiNausea = false, clearSky = false;
    public static boolean noPumpkinOverlay = false, noSpyglassOverlay = false, noPortalOverlay = false, noVignette = false;
    public static boolean showScoreboard = true, showBossBar = true, showTabList = true, showActionBar = true;
    public static int fovPreset = 0, particleMode = 0;
    public static boolean saturationBoost = false;
    public static float saturationLevel = 1.2f;

    public static boolean itemScaleEnabled = false;
    public static float mainHandScale = 0.75f, mainHandX = 0f, mainHandY = 0f, mainHandRot = 0f;
    public static float offHandScale = 0.75f, offHandX = 0f, offHandY = 0f, offHandRot = 0f;

    public static boolean particleScaleEnabled = false;
    public static float globalParticleScale = 0.80f;

    public static boolean motionBlurEnabled = false;
    public static int motionBlurType = 1, motionBlurStrength = 25;

    public static boolean customCrosshair = false;
    public static int crosshairStyle = 0, crosshairSize = 5, crosshairGap = 2, crosshairThickness = 1;
    public static int crosshairColor = 0xFFFFFFFF;
    public static boolean crosshairRgb = false, crosshairDotCenter = false;

    public static boolean chatTimestamps = true, tabOverlayEnabled = true, customMainMenu = true;
    public static boolean nameProtect = false;
    public static String fakeNick = "SolsticePlayer";

    public static boolean solsticeLogo = false, logoRgb = false, logoShowIcon = false;
    public static int logoColor = 0xFFFFFFFF, logoX = 6, logoY = 6;
    public static float logoScale = 1.0f;

    public static boolean hudFps = false, hudFpsBrackets = false;
    public static int fpsX = 6, fpsY = 22, fpsBgMode = 2, fpsColor = 0xFFFFFFFF;
    public static float fpsScale = 1.0f;

    public static boolean hudCps = false;
    public static int cpsX = 6, cpsY = 36, cpsBgMode = 2, cpsColor = 0xFFFFFFFF;
    public static float cpsScale = 1.0f;

    public static boolean hudCoords = false, hudCoordsBiome = false;
    public static int coordsX = 6, coordsY = 50, coordsBgMode = 2, coordsColor = 0xFFFFFFFF;
    public static float coordsScale = 1.0f;

    public static boolean hudServerIp = false, hudPing = false, hudTps = false;
    public static int ipX = 6, ipY = 64, ipBgMode = 2, ipColor = 0xFFFFFFFF;
    public static float ipScale = 1.0f;

    public static boolean hudDayCounter = false, hudDayBrackets = false, hudClockIst = false;
    public static int dayX = 6, dayY = 78, dayBgMode = 2, dayColor = 0xFFFFFFFF, clockX = 6, clockY = 92;
    public static float dayScale = 1.0f, clockScale = 1.0f;

    public static boolean hudPlaytime = false, hudStopwatch = false;
    public static long sessionStartMs = System.currentTimeMillis(), stopwatchStartMs = System.currentTimeMillis();
    public static int playX = 6, playY = 106;
    public static float playScale = 1.0f;

    public static boolean hudReach = false, hudCombo = false;
    public static double lastReachDist = 0.0;
    public static int comboCount = 0;
    public static int reachX = 6, reachY = 120, comboX = 6, comboY = 134;
    public static float reachScale = 1.0f, comboScale = 1.0f;

    public static boolean hudTotems = false, hudItemCounter = false, hudXpBottles = false;
    public static int totemX = 6, totemY = 148, itemCountX = -1, itemCountY = 152;
    public static float totemScale = 1.0f, itemCountScale = 1.0f;

    public static boolean hudOffhandMirror = false;
    public static int offhandX = -1, offhandY = -1;
    public static float offhandScale = 1.0f;

    public static boolean healthIndicator = false, healthShowPercent = false, healthShowBg = false;
    public static int healthX = -1, healthY = -1, healthColor = 0xFF55FF55;
    public static float healthScale = 1.0f;

    public static boolean hudSaturation = false, satShowMax = false, satShowBg = false, appleSkinPreview = false;
    public static int satX = -1, satY = -1, satColor = 0xFFFFD600;
    public static float satScale = 1.0f;

    public static boolean entityHealthHud = false, showOtherPlayerTiers = false;
    public static String otherPlayerTier = "HT3";
    public static float entityHeartScale = 1.0f, entityHeartRange = 16.0f, entityHeartHeight = 0.55f;
    public static boolean macroRepeatActive = false;
    public static int activeMacroSlot = 0;
    public static float macroIntervalSec = 2.5f;
    private static long lastMacroSendMs = 0L;
    private static float prevCamYaw = 0f, prevCamPitch = 0f, blurVelX = 0f, blurVelY = 0f;

    public static boolean compassHud = false;
    public static int compassX = -1, compassY = 4;
    public static float compassScale = 1.0f;

    public static boolean targetHudEnabled = false, targetHudBg = false;
    public static int targetX = -1, targetY = -1;
    public static float targetScale = 1.0f;

    public static boolean potionHud = false, potionBg = false, potionIconOnly = false;
    public static int potionX = 6, potionY = 166, potionColor = 0xFFFFFFFF;
    public static float potionScale = 1.0f;

    public static boolean armorHud = false, armorLowSound = false, armorVertical = false;
    public static int armorBgStyle = 1, armorDisplayMode = 0, armorX = -1, armorY = -1;
    public static float armorScale = 1.0f;

    public static boolean keystrokesHud = false, keystrokesShowCps = false;
    public static int keystrokesX = -1, keystrokesY = 6, keystrokesBgMode = 1, keystrokesTextColor = 0xFFFFFFFF;
    public static float keystrokesScale = 1.0f;

    public static boolean minimapEnabled = false, minimapShowCoords = false;
    public static int minimapX = -1, minimapY = 76, minimapSize = 84;
    public static float minimapScale = 1.0f;

    public static boolean waypointsEnabled = false, deathWaypointEnabled = false, waypointDistanceColors = false;
    public static final List<Waypoint> waypoints = new ArrayList<>();
    public static class Waypoint {
        public String name; public int x, y, z, color;
        public Waypoint(String n, int x, int y, int z, int c) { name = n; this.x = x; this.y = y; this.z = z; color = c; }
    }

    public static int guiAccentColor = 0xFFFFFFFF;
    public static boolean guiRgbMode = false, guiClickSounds = true, guiDarkBackdrop = true;
    public static int guiOpacity = 215;
    public static boolean guiAnimations = true;
    public static float guiAnimSpeed = 0.25f;

    public static Identifier activeSkinTexture = null, activeCapeTexture = null;
    public static String activeSkinName = "Default", activeCapeName = "None";

    public static int keyAutoSprint = -1, keyToggleSneak = -1, keyFullbright = -1, keyFastPlace = -1;
    public static int keyItemScale = -1, keyAntiBlind = -1, keySounds = -1, keyFreelook = -1;
    public static int keyArmorHud = -1, keyKeystrokes = -1, keyPotionHud = -1, keyMinimap = -1, keyStopwatch = -1;

    private static KeyMapping menuKey, zoomKey, freelookKey;
    private static boolean sneakToggled = false, wasSneakDown = false, wasLeftDown = false, wasRightDown = false, wasDead = false;
    private static int savedFov = 90, armorAlertCooldown = 0, lastHurtTime = 0;
    private static LivingEntity lastAttackedTarget = null;
    private static long lastTargetHitMs = 0L;
    private static final boolean[] keyWasDown = new boolean[512];
    private static final List<Long> leftClicks = new ArrayList<>(), rightClicks = new ArrayList<>();

    public static boolean isFreelookActive() { return freelook || (freelookKey != null && freelookKey.isDown()); }

    public static boolean canFastPlace(LocalPlayer player) {
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) held = player.getOffhandItem();
        if (held.isEmpty()) return false;
        boolean isBlock = held.getItem() instanceof BlockItem;
        return (fastPlaceMode == 2) || (fastPlaceMode == 0 && isBlock) || (fastPlaceMode == 1 && !isBlock);
    }

    public static int getThemeColor() {
        if (!guiRgbMode) return guiAccentColor;
        float hue = (System.currentTimeMillis() % 4000L) / 4000.0f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.75f, 1.0f);
    }

    public static void playUiClick(boolean enabled) {
        if (!guiClickSounds) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, enabled ? 1.25f : 0.85f);
    }

    public static void sendChatMacro(String msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null || msg == null || msg.isEmpty()) return;
        if (msg.startsWith("/")) mc.getConnection().sendCommand(msg.substring(1));
        else mc.getConnection().sendChat(msg);
    }

    public static void resetAllHudPositions() {
        logoX = 6; logoY = 6; fpsX = 6; fpsY = 22; cpsX = 6; cpsY = 36;
        coordsX = 6; coordsY = 50; ipX = 6; ipY = 64; dayX = 6; dayY = 78;
        clockX = 6; clockY = 92; playX = 6; playY = 106; reachX = 6; reachY = 120;
        comboX = 6; comboY = 134; totemX = 6; totemY = 148; potionX = 6; potionY = 166;
        itemCountX = -1; itemCountY = 152; compassX = -1; compassY = 4;
        targetX = -1; targetY = -1; armorX = -1; armorY = -1;
        keystrokesX = -1; keystrokesY = 6; minimapX = -1; minimapY = 76;
        offhandX = -1; offhandY = -1; healthX = -1; healthY = -1; satX = -1; satY = -1;
        SolsticeConfig.save();
    }

    @Override
    public void onInitializeClient() {
        new File(Minecraft.getInstance().gameDirectory, "solstice/skins").mkdirs();
        new File(Minecraft.getInstance().gameDirectory, "solstice/capes").mkdirs();
        SolsticeWardrobe.generateDefaults();
        SolsticeConfig.load();
        SolsticeUpdater.checkForUpdatesAsync();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.solstice-client.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.solstice-client.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyMapping.Category.MISC));
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.solstice-client.freelook", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KeyMapping.Category.MISC));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                if (customMainMenu) client.setScreen(new SolsticeMenuScreen());
                else {
                    Screens.getButtons(screen).add(Button.builder(Component.literal("Solstice Menu"), b -> {
                        customMainMenu = true; SolsticeConfig.save(); client.setScreen(new SolsticeMenuScreen());
                    }).bounds(8, 8, 92, 18).build());
                }
            } else if (autoReconnectEnabled && screen instanceof DisconnectedScreen && lastServerData != null) {
                Screens.getButtons(screen).add(Button.builder(Component.literal("Reconnect to " + lastServerData.ip), b -> {
                    ConnectScreen.startConnecting(new SolsticeMenuScreen(), client, ServerAddress.parseString(lastServerData.ip), lastServerData, false, null);
                }).bounds(scaledWidth / 2 - 100, scaledHeight - 36, 200, 20).build());
            }
        });

        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            if (!overlay) {
                String lower = message.getString().toLowerCase();
                Minecraft mc = Minecraft.getInstance();
                if (chatMentionPing && mc.player != null && lower.contains(mc.player.getName().getString().toLowerCase())) {
                    mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, alertVolume, 1.5f);
                }
                if (autoGgEnabled && (System.currentTimeMillis() - lastAutoGgMs) > 10000L) {
                    if (lower.contains("victory!") || lower.contains("game over") || lower.contains("won the game") || lower.contains("1st killer")) {
                        lastAutoGgMs = System.currentTimeMillis();
                        String[] ggs = {"gg", "GG!", "gg wp!", "Good game!"};
                        sendChatMacro(ggs[autoGgMsgIndex % ggs.length]);
                    }
                }
                if (chatTimestamps) {
                    String ts = ZonedDateTime.now(ZoneId.of("Asia/Kolkata")).format(DateTimeFormatter.ofPattern("hh:mm a"));
                    return Component.literal("§7[" + ts + "] §r").append(message);
                }
            }
            return message;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() && player == Minecraft.getInstance().player) {
                lastReachDist = Math.round(player.distanceTo(entity) * 100.0) / 100.0;
                comboCount++; boolean isCrit = player.fallDistance > 0.0f && !player.onGround() && !player.isInWater(); SwordPvpManager.onConfirmHit(Minecraft.getInstance(), isCrit);
                if (entity instanceof LivingEntity le) { lastAttackedTarget = le; lastTargetHitMs = System.currentTimeMillis(); }
                if (hitColorEnabled) hitFlashTicks = hitFlashDuration;
                if (critParticleMultiplier > 1) {
                    for (int i = 0; i < (critParticleMultiplier - 1) * 4; i++) {
                        world.addParticle(ParticleTypes.CRIT, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(), (Math.random() - 0.5) * 0.4, 0.2, (Math.random() - 0.5) * 0.4);
                    }
                }
                if (betterSounds) {
                    SoundEvent hitSnd = switch (hitSoundType) {
                        case 1 -> SoundEvents.BELL_BLOCK;
                        case 2 -> SoundEvents.AMETHYST_BLOCK_CHIME;
                        case 3 -> SoundEvents.ANVIL_LAND;
                        case 4 -> SoundEvents.NOTE_BLOCK_BASS.value();
                        default -> SoundEvents.NOTE_BLOCK_HAT.value();
                    };
                    player.playSound(hitSnd, hitSoundVolume, hitSoundPitch);
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            SolsticePanoramaThemes.ensurePanoramas();
            while (menuKey.consumeClick()) client.setScreen(new SolsticeLunarGui());
            if (client.player == null || client.options == null) return;
            SwordPvpManager.tick(client);
            MacePvpManager.tick(client);
            if (macroRepeatActive && !customMacros.isEmpty() && (System.currentTimeMillis() - lastMacroSendMs) >= (long)(macroIntervalSec * 1000L)) {
                lastMacroSendMs = System.currentTimeMillis();
                sendChatMacro(customMacros.get(activeMacroSlot % customMacros.size()));
            }
            if (client.getCurrentServer() != null) lastServerData = client.getCurrentServer();

            boolean isDeadNow = client.player.isDeadOrDying() || client.player.getHealth() <= 0.0f;
            if (deathWaypointEnabled && isDeadNow && !wasDead) {
                BlockPos dp = client.player.blockPosition();
                waypoints.add(new Waypoint("Death #" + (waypoints.size() + 1), dp.getX(), dp.getY(), dp.getZ(), 0xFFFF3B5C));
            }
            wasDead = isDeadNow;

            if (hitFlashTicks > 0) hitFlashTicks--;
            if (client.player.hurtTime > 0 && lastHurtTime == 0) comboCount = 0;
            lastHurtTime = client.player.hurtTime;

            if (killSoundsEnabled && lastAttackedTarget != null && (!lastAttackedTarget.isAlive() || lastAttackedTarget.getHealth() <= 0)) {
                SoundEvent ks = switch (killSoundType) {
                    case 1 -> SoundEvents.PLAYER_LEVELUP;
                    case 2 -> SoundEvents.FIREWORK_ROCKET_BLAST;
                    case 3 -> SoundEvents.TRIDENT_THUNDER.value();
                    case 4 -> SoundEvents.BELL_BLOCK;
                    case 5 -> SoundEvents.LIGHTNING_BOLT_THUNDER;
                    case 6 -> SoundEvents.ENDER_DRAGON_GROWL;
                    case 7 -> SoundEvents.WITHER_SPAWN;
                    case 8 -> SoundEvents.TOTEM_USE;
                    case 9 -> SoundEvents.ANVIL_DESTROY;
                    default -> SoundEvents.EXPERIENCE_ORB_PICKUP;
                };
                client.player.playSound(ks, hitSoundVolume, 1.1f);
                lastAttackedTarget = null;
            }

            if (client.screen == null) {
                long win = client.getWindow().handle();
                if (checkKeyPress(win, keyAutoSprint)) { autoSprint = !autoSprint; playUiClick(autoSprint); }
                if (checkKeyPress(win, keyToggleSneak)) { toggleSneak = !toggleSneak; playUiClick(toggleSneak); }
                if (checkKeyPress(win, keyFullbright)) { fullbright = !fullbright; playUiClick(fullbright); }
                if (checkKeyPress(win, keyFastPlace)) { fastPlace = !fastPlace; playUiClick(fastPlace); }
                if (checkKeyPress(win, keyItemScale)) { itemScaleEnabled = !itemScaleEnabled; playUiClick(itemScaleEnabled); }
                if (checkKeyPress(win, keyAntiBlind)) { antiBlindness = !antiBlindness; playUiClick(antiBlindness); }
                if (checkKeyPress(win, keySounds)) { betterSounds = !betterSounds; playUiClick(betterSounds); }
                if (checkKeyPress(win, keyFreelook)) { freelook = !freelook; playUiClick(freelook); }
                if (checkKeyPress(win, keyArmorHud)) { armorHud = !armorHud; playUiClick(armorHud); }
                if (checkKeyPress(win, keyKeystrokes)) { keystrokesHud = !keystrokesHud; playUiClick(keystrokesHud); }
                if (checkKeyPress(win, keyPotionHud)) { potionHud = !potionHud; playUiClick(potionHud); }
                if (checkKeyPress(win, keyMinimap)) { minimapEnabled = !minimapEnabled; playUiClick(minimapEnabled); }
                if (checkKeyPress(win, keyStopwatch)) { stopwatchStartMs = System.currentTimeMillis(); playUiClick(true); }
            }

            boolean flNow = isFreelookActive();
            if (flNow && !wasFreelookDown) {
                freelookYaw = client.player.getYRot();
                freelookPitch = client.player.getXRot();
                client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            } else if (!flNow && wasFreelookDown && freelookResetOnRelease) {
                client.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            }
            wasFreelookDown = flNow;

            if (autoSprint && client.player.input != null && !client.player.isShiftKeyDown() && (sprintKeepInWater || !client.player.isInWater())) {
                var mv = client.player.input.getMoveVector();
                if (mv.y > 0 || (sprintOmni && (mv.x != 0 || mv.y < 0))) client.player.setSprinting(true);
            }
            if (toggleSneak) {
                boolean down = client.options.keyShift.isDown();
                if (down && !wasSneakDown) sneakToggled = !sneakToggled;
                wasSneakDown = down;
                if (sneakToggled && (sneakInMenus || client.screen == null)) client.options.keyShift.setDown(true);
            } else sneakToggled = false;

            if (fullbright && fullbrightMode == 1) client.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
            if (antiBlindness) client.player.removeEffect(MobEffects.BLINDNESS);
            if (antiNausea) { client.player.removeEffect(MobEffects.DARKNESS); client.player.removeEffect(MobEffects.NAUSEA); }

            boolean anyDamaged = false;
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack st = client.player.getItemBySlot(s);
                if (!st.isEmpty() && st.isDamageableItem()) {
                    if (st.getDamageValue() > 0) anyDamaged = true;
                    if (armorHud && armorLowSound && (st.getMaxDamage() - st.getDamageValue()) <= 15 && armorAlertCooldown == 0) {
                        client.player.playSound(SoundEvents.NOTE_BLOCK_PLING.value(), alertVolume, 2.0f);
                        armorAlertCooldown = 100;
                    }
                }
            }
            if (armorAlertCooldown > 0) armorAlertCooldown--;
            if (mendingAlert && wasArmorDamaged && !anyDamaged) client.player.playSound(SoundEvents.PLAYER_LEVELUP, alertVolume, 1.6f);
            wasArmorDamaged = anyDamaged;

            ParticleStatus tp = particleMode == 1 ? ParticleStatus.DECREASED : (particleMode == 2 ? ParticleStatus.MINIMAL : ParticleStatus.ALL);
            if (client.options.particles().get() != tp) client.options.particles().set(tp);
            if (clearSky) client.options.cloudStatus().set(CloudStatus.OFF);

            if (zoomKey.isDown()) {
                if (!isZooming) { savedFov = client.options.fov().get(); zoomTargetFov = zoomDefaultFov; currentZoomFov = savedFov; isZooming = true; }
                currentZoomFov += (zoomTargetFov - currentZoomFov) * (zoomSmooth ? 0.35f : 1.0f);
                client.options.fov().set((int) currentZoomFov);
            } else {
                if (isZooming) { client.options.fov().set(savedFov); isZooming = false; }
                int[] fovs = {0, 70, 90, 100, 110};
                if (fovPreset > 0 && client.options.fov().get() != fovs[fovPreset]) client.options.fov().set(fovs[fovPreset]);
            }

            long now = System.currentTimeMillis(), win = client.getWindow().handle();
            boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
            if (l && !wasLeftDown) { leftClicks.add(now); if (client.screen == null) SwordPvpManager.onSwing(now); }
            if (r && !wasRightDown) rightClicks.add(now);
            wasLeftDown = l; wasRightDown = r;
        });

        HudRenderCallback.EVENT.register((g, tickCounter) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            int sw = mc.getWindow().getGuiScaledWidth(), sh = mc.getWindow().getGuiScaledHeight();
            long now = System.currentTimeMillis();
            cleanOldClicks(leftClicks, now); cleanOldClicks(rightClicks, now);

            if (entityHealthHud && mc.level != null) {
                var cam = mc.gameRenderer.getMainCamera();
                var camPos = cam.position();
                float pt = tickCounter.getGameTimeDeltaPartialTick(true);
                for (net.minecraft.world.entity.Entity e : mc.level.entitiesForRendering()) {
                    if (!(e instanceof LivingEntity le) || le == mc.player || !le.isAlive()) continue;
                    double dist = Math.sqrt(le.distanceToSqr(mc.player));
                    if (dist > entityHeartRange || dist < 0.4) continue;
                    double wx = Mth.lerp(pt, le.xo, le.getX()) - camPos.x;
                    double wy = Mth.lerp(pt, le.yo, le.getY()) + le.getBbHeight() + entityHeartHeight - camPos.y;
                    double wz = Mth.lerp(pt, le.zo, le.getZ()) - camPos.z;
                    org.joml.Vector3f v = new org.joml.Vector3f((float) wx, (float) wy, (float) wz);
                    org.joml.Quaternionf inv = new org.joml.Quaternionf(cam.rotation()).conjugate();
                    v.rotate(inv);
                    if (v.z >= -0.25f) continue;
                    double fovRad = Math.toRadians(mc.options.fov().get());
                    double f = (sh / 2.0) / Math.tan(fovRad / 2.0);
                    int sx = (int) (sw / 2.0 - (v.x / v.z) * f);
                    int sy = (int) (sh / 2.0 + (v.y / v.z) * f);
                    if (sx < -40 || sx > sw + 40 || sy < -20 || sy > sh + 20) continue;

                    float distScale = Mth.clamp((4.2f / (float) Math.max(2.2, dist)) * entityHeartScale, 0.35f, 1.15f);
                    int hpNow = (int) Math.ceil(le.getHealth() + le.getAbsorptionAmount());
                    int hpMax = (int) Math.max(1, le.getMaxHealth());
                    int heartsMax = Math.min(10, Math.max(1, (int) Math.ceil(hpMax / 2.0f)));
                    int heartsNow = Math.min(heartsMax, Math.max(0, (int) Math.ceil(hpNow / 2.0f)));
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < heartsMax; i++) sb.append(i < heartsNow ? "§c♥" : "§8♥");
                    sb.append(" §f").append(hpNow).append("/").append(hpMax);
                    if (showOtherPlayerTiers && le instanceof Player) sb.append(" §b[").append(otherPlayerTier).append("]");
                    String hLine = sb.toString();
                    int bw = mc.font.width(hLine) + 6;

                    g.pose().pushMatrix();
                    g.pose().translate(sx, sy);
                    g.pose().scale(distScale, distScale);
                    g.fill(-bw / 2, -2, bw / 2, 10, 0x88090B10);
                    g.drawCenteredString(mc.font, hLine, 0, 0, 0xFFFFFFFF);
                    g.pose().popMatrix();
                }
            }

            if (customSkyTint) g.fill(0, 0, sw, sh / 3, skyTintColor);
            if (saturationBoost) { int a = (int) ((saturationLevel - 1.0f) * 35); if (a > 0) g.fill(0, 0, sw, sh, (a << 24) | 0xFFAA44); }
            if (hitColorEnabled && hitFlashTicks > 0) g.fill(0, 0, sw, sh, hitFlashColor);
            if (sweepTintEnabled && mc.player.swinging) g.fill(sw / 2 - 40, sh / 2 - 12, sw / 2 + 40, sh / 2 + 12, sweepTintColor);
            if (lowFire && mc.player.isOnFire()) { int fh = (int) (24 * (1.0f - lowFireHeight)); g.fill(0, sh - fh, sw, sh, 0x44FF5500); }
            if (motionBlurEnabled) {
                float dyaw = Mth.wrapDegrees(mc.player.getYRot() - prevCamYaw);
                float dpitch = mc.player.getXRot() - prevCamPitch;
                prevCamYaw = mc.player.getYRot(); prevCamPitch = mc.player.getXRot();
                blurVelX = blurVelX * 0.78f + dyaw * 0.22f;
                blurVelY = blurVelY * 0.78f + dpitch * 0.22f;
                float rawSpeed = (Math.abs(blurVelX) + Math.abs(blurVelY)) / 10.0f;
                if (motionBlurType == 1 && !mc.player.isSprinting()) rawSpeed = 0.0f;
                float speed = Mth.clamp(rawSpeed, 0.0f, 1.0f);
                if (speed > 0.015f) {
                    int maxA = Mth.clamp((int) (speed * (motionBlurStrength * 2.8f + 42)), 20, 175);
                    int shiftX = (int) Mth.clamp(-blurVelX * 3.0f, -56f, 56f);
                    int shiftY = (int) Mth.clamp(-blurVelY * 2.4f, -38f, 38f);
                    for (int layer = 1; layer <= 6; layer++) {
                        int la = (maxA * (7 - layer)) / 21;
                        int lx = (shiftX * layer) / 6, ly = (shiftY * layer) / 6;
                        g.fill(Math.max(0, lx), Math.max(0, ly), Math.min(sw, sw + lx), Math.min(sh, sh + ly), (la << 24) | 0xCFD8E3);
                    }
                    int edge = Math.max(14, (int) (speed * 34));
                    g.fillGradient(0, 0, sw, edge, ((maxA / 2) << 24) | 0x090C12, 0x00090C12);
                    g.fillGradient(0, sh - edge, sw, sh, 0x00090C12, ((maxA / 2) << 24) | 0x090C12);
                }
            }

            SwordPvpManager.renderHud(g, mc, sw, sh);
            MacePvpManager.renderHud(g, mc, sw, sh);
            CpvpManager.renderHud(g, mc, sw, sh);

            if (compassHud) {
                int cx = compassX < 0 ? (sw / 2 - 55) : compassX;
                g.pose().pushMatrix(); g.pose().translate(cx, compassY); g.pose().scale(compassScale, compassScale);
                g.fill(0, 0, 110, 13, 0x660B0C0E);
                String dir = mc.player.getDirection().getName().toUpperCase();
                int yaw = ((int) Mth.wrapDegrees(mc.player.getYRot()) + 360) % 360;
                g.drawCenteredString(mc.font, "◄  " + dir + " (" + yaw + "°)  ►", 55, 3, getThemeColor());
                g.pose().popMatrix();
            }

            if (solsticeLogo) {
                int lCol = logoRgb ? (0xFF000000 | java.awt.Color.HSBtoRGB((now % 3500L) / 3500.0f, 0.8f, 1.0f)) : logoColor;
                g.pose().pushMatrix(); g.pose().translate(logoX, logoY); g.pose().scale(logoScale, logoScale);
                int tx = 0;
                if (logoShowIcon) { g.fill(0, 0, 12, 12, lCol); g.drawString(mc.font, "S", 3, 2, lCol == 0xFFFFFFFF ? 0xFF111111 : 0xFFFFFFFF, false); tx = 16; }
                String pName = nameProtect ? fakeNick : mc.player.getName().getString();
                g.drawString(mc.font, "SOLSTICE • " + pName, tx, 2, lCol, true);
                g.pose().popMatrix();
            }

            if (tabOverlayEnabled && showTabList && mc.options.keyPlayerList.isDown()) {
                int ping = 0;
                if (mc.getConnection() != null) { PlayerInfo pi = mc.getConnection().getPlayerInfo(mc.player.getUUID()); if (pi != null) ping = pi.getLatency(); }
                g.fill(sw / 2 - 125, 18, sw / 2 + 125, 32, 0xCC0D0F14);
                g.drawCenteredString(mc.font, "SOLSTICE CLIENT  |  FPS: " + mc.getFps() + "  |  PING: " + ping + "ms", sw / 2, 21, getThemeColor());
            }

            if (hudFps) drawCustomPill(g, mc, fpsX, fpsY, fpsScale, fpsBgMode, fpsColor, hudFpsBrackets ? ("[" + mc.getFps() + " FPS]") : ("FPS: " + mc.getFps()));
            if (hudCps) drawCustomPill(g, mc, cpsX, cpsY, cpsScale, cpsBgMode, cpsColor, "CPS: " + leftClicks.size() + " | " + rightClicks.size());
            if (hudCoords) {
                String cTxt = String.format("XYZ: %.0f / %.0f / %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
                if (hudCoordsBiome && mc.level != null) cTxt += " [" + mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(k -> k.identifier().getPath()).orElse("plains") + "]";
                drawCustomPill(g, mc, coordsX, coordsY, coordsScale, coordsBgMode, coordsColor, cTxt);
            }
            if (hudServerIp) {
                String ip = mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "Singleplayer";
                int ping = 0;
                if (mc.getConnection() != null) { PlayerInfo pi = mc.getConnection().getPlayerInfo(mc.player.getUUID()); if (pi != null) ping = pi.getLatency(); }
                String sTxt = hudPing ? (ip + " (" + ping + "ms)") : ip;
                if (hudTps) sTxt += " | 20.0 TPS";
                drawCustomPill(g, mc, ipX, ipY, ipScale, ipBgMode, ipColor, sTxt);
            }
            if (hudDayCounter && mc.level != null) { long d = mc.level.getDayTime() / 24000L; drawCustomPill(g, mc, dayX, dayY, dayScale, dayBgMode, dayColor, hudDayBrackets ? ("[Day " + d + "]") : ("Day: " + d)); }
            if (hudClockIst) drawCustomPill(g, mc, clockX, clockY, clockScale, 2, 0xFFFFFFFF, ZonedDateTime.now(ZoneId.of("Asia/Kolkata")).format(DateTimeFormatter.ofPattern("hh:mm a")) + " IST");
            if (hudPlaytime) { long sec = (now - sessionStartMs) / 1000L; drawCustomPill(g, mc, playX, playY, playScale, 2, 0xFFFFFFFF, String.format("Play: %02d:%02d", sec / 60, sec % 60)); }
            if (hudStopwatch) { long sec = (now - stopwatchStartMs) / 1000L; drawCustomPill(g, mc, playX, playY + 14, playScale, 2, 0xFFFFFFFF, String.format("Timer: %02d:%02d", sec / 60, sec % 60)); }
            if (hudReach) drawCustomPill(g, mc, reachX, reachY, reachScale, 2, 0xFFFFFFFF, String.format("Reach: %.2fb", lastReachDist));
            if (hudCombo) drawCustomPill(g, mc, comboX, comboY, comboScale, 2, 0xFFFFFFFF, "Combo: " + comboCount + "x");

            int totems = 0, gapples = 0, pearls = 0, arrows = 0, xpBottles = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack is = mc.player.getInventory().getItem(i);
                if (is.is(Items.TOTEM_OF_UNDYING)) totems += is.getCount();
                else if (is.is(Items.GOLDEN_APPLE) || is.is(Items.ENCHANTED_GOLDEN_APPLE)) gapples += is.getCount();
                else if (is.is(Items.ENDER_PEARL)) pearls += is.getCount();
                else if (is.is(Items.ARROW) || is.is(Items.TIPPED_ARROW) || is.is(Items.SPECTRAL_ARROW)) arrows += is.getCount();
                else if (is.is(Items.EXPERIENCE_BOTTLE)) xpBottles += is.getCount();
            }
            if (hudTotems) drawCustomPill(g, mc, totemX, totemY, totemScale, 2, 0xFFFFFFFF, hudXpBottles ? ("Totems: " + totems + " | XP: " + xpBottles) : ("Totems: " + totems));
            if (hudItemCounter) {
                int ix = itemCountX < 0 ? (sw - 96) : itemCountX;
                g.pose().pushMatrix(); g.pose().translate(ix, itemCountY); g.pose().scale(itemCountScale, itemCountScale);
                g.fill(0, 0, 90, 18, 0x660D0D0D);
                g.renderItem(new ItemStack(Items.GOLDEN_APPLE), 2, 1); g.drawString(mc.font, String.valueOf(gapples), 18, 5, 0xFFFFD600, true);
                g.renderItem(new ItemStack(Items.ENDER_PEARL), 36, 1); g.drawString(mc.font, String.valueOf(pearls), 52, 5, 0xFF55FFFF, true);
                g.renderItem(new ItemStack(Items.ARROW), 64, 1); g.drawString(mc.font, String.valueOf(arrows), 78, 5, 0xFFFFFFFF, true);
                g.pose().popMatrix();
            }

            if (hudOffhandMirror && !mc.player.getOffhandItem().isEmpty()) {
                int ox = offhandX < 0 ? (sw / 2 - 28) : offhandX, oy = offhandY < 0 ? (sh / 2 - 8) : offhandY;
                g.pose().pushMatrix(); g.pose().translate(ox, oy); g.pose().scale(offhandScale, offhandScale);
                g.renderItem(mc.player.getOffhandItem(), 0, 0); g.renderItemDecorations(mc.font, mc.player.getOffhandItem(), 0, 0);
                g.pose().popMatrix();
            }

            if (healthIndicator) {
                int hx = healthX < 0 ? (sw / 2 - 22) : healthX, hy = healthY < 0 ? (sh / 2 - 18) : healthY;
                int hp = (int) Math.ceil(mc.player.getHealth() + mc.player.getAbsorptionAmount());
                int maxHp = (int) mc.player.getMaxHealth();
                String hTxt = healthShowPercent ? ((hp * 100 / Math.max(1, maxHp)) + "% HP") : (hp + "/" + maxHp + " HP");
                drawCustomPill(g, mc, hx, hy, healthScale, healthShowBg ? 2 : 0, healthColor, hTxt);
            }

            if (hudSaturation) {
                int sx = satX < 0 ? (sw / 2 + 32) : satX, sy = satY < 0 ? (sh - 50) : satY;
                int sat = (int) mc.player.getFoodData().getSaturationLevel();
                String sTxt = satShowMax ? ("Sat: " + sat + "/20") : ("Sat: " + sat);
                if (appleSkinPreview) {
                    FoodProperties fp = mc.player.getMainHandItem().get(DataComponents.FOOD);
                    if (fp != null) sTxt += " (+" + fp.nutrition() + "🍖 +" + (int) fp.saturation() + "✨)";
                }
                drawCustomPill(g, mc, sx, sy, satScale, satShowBg ? 2 : 0, satColor, sTxt);
            }

            if (entityHealthHud && mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le) {
                int eHp = (int) Math.ceil(le.getHealth()), eMax = (int) Math.max(1, le.getMaxHealth());
                float pct = Math.min(1.0f, (float) eHp / eMax);
                String eName = le.getName().getString();
                if (showOtherPlayerTiers && le instanceof Player) eName += " [" + otherPlayerTier + "]";
                String lbl = eName + " • " + eHp + "/" + eMax + " HP";
                int bw = Math.max(84, mc.font.width(lbl) + 12), bx = sw / 2 - bw / 2, by = 18;
                g.fill(bx, by, bx + bw, by + 18, 0x880B0E14);
                g.drawCenteredString(mc.font, lbl, sw / 2, by + 2, 0xFFFFFFFF);
                g.fill(bx + 4, by + 12, bx + bw - 4, by + 15, 0xFF2A181C);
                g.fill(bx + 4, by + 12, bx + 4 + (int) ((bw - 8) * pct), by + 15, pct > 0.5f ? 0xFF1E8E3E : 0xFFFF3B5C);
            }

            if (blockHighlightOverlay && mc.hitResult instanceof BlockHitResult bhr && mc.level != null) {
                BlockState bs = mc.level.getBlockState(bhr.getBlockPos());
                if (!bs.isAir()) {
                    int bCol = blockHighlightRgb ? getThemeColor() : blockHighlightColor;
                    String bName = bs.getBlock().getName().getString();
                    int bw = mc.font.width(bName) + 10;
                    g.fill(sw / 2 - bw / 2, 38, sw / 2 + bw / 2, 50, 0x880D0F14);
                    g.drawCenteredString(mc.font, bName, sw / 2, 40, bCol);
                }
            }

            if (targetHudEnabled && lastAttackedTarget != null && lastAttackedTarget.isAlive() && (now - lastTargetHitMs) < 4000L) {
                int tx = targetX < 0 ? (sw / 2 + 12) : targetX, ty = targetY < 0 ? (sh / 2 + 12) : targetY;
                g.pose().pushMatrix(); g.pose().translate(tx, ty); g.pose().scale(targetScale, targetScale);
                int hp = (int) Math.ceil(lastAttackedTarget.getHealth()), maxHp = (int) Math.max(1, lastAttackedTarget.getMaxHealth());
                float pct = Math.min(1.0f, (float) hp / maxHp);
                String tName = lastAttackedTarget.getName().getString();
                if (showOtherPlayerTiers && lastAttackedTarget instanceof Player) tName += " [" + otherPlayerTier + "]";
                if (targetHudBg) g.fill(0, 0, 102, 24, 0x880D0F14);
                g.drawString(mc.font, tName, 4, 3, 0xFFFFFFFF, true);
                g.fill(4, 14, 98, 20, 0xFF2A181C); g.fill(4, 14, 4 + (int) (94 * pct), 20, 0xFF1E8E3E);
                g.drawCenteredString(mc.font, hp + " HP", 51, 13, 0xFFFFFFFF);
                g.pose().popMatrix();
            }

            if (potionHud) {
                g.pose().pushMatrix(); g.pose().translate(potionX, potionY); g.pose().scale(potionScale, potionScale);
                int py = 0;
                for (MobEffectInstance eff : mc.player.getActiveEffects()) {
                    int secs = eff.getDuration() / 20;
                    String timeStr = eff.isInfiniteDuration() ? "**:**" : String.format("%02d:%02d", secs / 60, secs % 60);
                    String txt = potionIconOnly ? timeStr : (eff.getEffect().value().getDisplayName().getString() + " " + timeStr);
                    int w = mc.font.width(txt) + 22;
                    if (potionBg) g.fill(0, py, w, py + 16, 0x661A222D);
                    g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(eff.getEffect()), 2, py + 1, 14, 14);
                    g.drawString(mc.font, txt, 19, py + 4, potionColor, true);
                    py += 18;
                }
                g.pose().popMatrix();
            }

            if (waypointsEnabled && !waypoints.isEmpty()) {
                var cam = mc.gameRenderer.getMainCamera();
                var camPos = cam.position();
                double fovRad = Math.toRadians(mc.options.fov().get());
                double f = (sh / 2.0) / Math.tan(fovRad / 2.0);
                for (Waypoint wp : waypoints) {
                    int dist = (int) Math.sqrt(mc.player.distanceToSqr(wp.x + 0.5, wp.y + 1.0, wp.z + 0.5));
                    int wCol = waypointDistanceColors ? (dist < 25 ? 0xFF00E676 : (dist < 100 ? 0xFFFFD600 : 0xFFFF3B5C)) : wp.color;
                    double wx = (wp.x + 0.5) - camPos.x;
                    double wy = (wp.y + 1.5) - camPos.y;
                    double wz = (wp.z + 0.5) - camPos.z;
                    org.joml.Vector3f v = new org.joml.Vector3f((float) wx, (float) wy, (float) wz);
                    v.rotate(new org.joml.Quaternionf(cam.rotation()).conjugate());
                    if (v.z >= -0.2f) continue;
                    int sx = Mth.clamp((int) (sw / 2.0 - (v.x / v.z) * f), 24, sw - 24);
                    int sy = Mth.clamp((int) (sh / 2.0 + (v.y / v.z) * f), 18, sh - 24);
                    String wt = wp.name + " [" + dist + "m]";
                    int ww = mc.font.width(wt) + 8;
                    g.fill(sx - 1, Math.max(0, sy - 24), sx + 1, sy, (wCol & 0x00FFFFFF) | 0x66000000);
                    g.fill(sx - ww / 2, sy, sx + ww / 2, sy + 12, 0xAA090C12);
                    g.fill(sx - ww / 2, sy, sx + ww / 2, sy + 1, wCol);
                    g.drawCenteredString(mc.font, wt, sx, sy + 2, wCol);
                }
            }

            if (armorHud) {
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                int ax = armorX < 0 ? (sw / 2 + 10) : armorX, ay = armorY < 0 ? (sh - 56) : armorY;
                g.pose().pushMatrix(); g.pose().translate(ax, ay); g.pose().scale(armorScale, armorScale);
                int idx = 0;
                for (EquipmentSlot slot : slots) {
                    ItemStack st = mc.player.getItemBySlot(slot);
                    if (!st.isEmpty()) {
                        int x = armorVertical ? 0 : (idx * 20), y = armorVertical ? (idx * 18) : 0;
                        if (armorBgStyle == 1) g.fill(x - 1, y - (armorVertical ? 0 : 10), x + (armorVertical ? 42 : 17), y + 17, 0x66000000);
                        else if (armorBgStyle == 2) { g.fill(x - 1, y - 10, x + 17, y - 9, getThemeColor()); g.fill(x - 1, y + 16, x + 17, y + 17, getThemeColor()); }
                        g.renderItem(st, x, y);
                        if (armorDisplayMode == 2) g.renderItemDecorations(mc.font, st, x, y);
                        if (st.isDamageableItem() && armorDisplayMode != 2) {
                            int max = st.getMaxDamage(), left = max - st.getDamageValue();
                            float pct = (float) left / max;
                            int col = pct > 0.5f ? 0xFFFFFFFF : (pct > 0.2f ? 0xFFFFFF55 : 0xFFFF5555);
                            String dTxt = armorDisplayMode == 1 ? ((int) (pct * 100) + "%") : String.valueOf(left);
                            if (armorVertical) g.drawString(mc.font, dTxt, x + 19, y + 4, col, true);
                            else g.drawCenteredString(mc.font, dTxt, x + 8, y - 9, col);
                        }
                        idx++;
                    }
                }
                g.pose().popMatrix();
            }

            if (keystrokesHud) {
                int box = 20, gap = 2;
                int kx = keystrokesX < 0 ? (sw - (box * 3 + gap * 2) - 6) : keystrokesX, ky = keystrokesY;
                g.pose().pushMatrix(); g.pose().translate(kx, ky); g.pose().scale(keystrokesScale, keystrokesScale);
                drawKeyBox(g, mc, box + gap, 0, box, box, "W", "", mc.options.keyUp.isDown());
                drawKeyBox(g, mc, 0, box + gap, box, box, "A", "", mc.options.keyLeft.isDown());
                drawKeyBox(g, mc, box + gap, box + gap, box, box, "S", "", mc.options.keyDown.isDown());
                drawKeyBox(g, mc, (box + gap) * 2, box + gap, box, box, "D", "", mc.options.keyRight.isDown());
                int my = (box + gap) * 2, mw = (box * 3 + gap) / 2;
                drawKeyBox(g, mc, 0, my, mw, box + 2, "LMB", keystrokesShowCps ? leftClicks.size() + " CPS" : "", wasLeftDown);
                drawKeyBox(g, mc, mw + gap, my, mw, box + 2, "RMB", keystrokesShowCps ? rightClicks.size() + " CPS" : "", wasRightDown);
                g.pose().popMatrix();
            }

            if (minimapEnabled && mc.level != null) {
                int s = minimapSize, r = s / 2;
                int mx = minimapX < 0 ? (sw - s - 6) : minimapX, my = minimapY;
                g.pose().pushMatrix(); g.pose().translate(mx, my); g.pose().scale(minimapScale, minimapScale);
                g.fill(-1, -1, s + 1, s + 1, 0x66FFFFFF); g.fill(0, 0, s, s, 0xAA0A0D12);
                BlockPos pPos = mc.player.blockPosition();
                int rad = 20, cell = Math.max(2, s / (rad * 2));
                for (int dx = -rad; dx < rad; dx++) {
                    for (int dz = -rad; dz < rad; dz++) {
                        BlockState st = mc.level.getBlockState(pPos.offset(dx, -1, dz));
                        if (st.isAir()) st = mc.level.getBlockState(pPos.offset(dx, -2, dz));
                        int c = 0xFF1D222B;
                        if (!st.isAir()) {
                            if (st.liquid()) c = st.is(Blocks.LAVA) ? 0xFFFF5500 : 0xFF2266EE;
                            else if (st.is(Blocks.SAND) || st.is(Blocks.RED_SAND)) c = 0xFFD9C87E;
                            else if (st.is(Blocks.STONE) || st.is(Blocks.DEEPSLATE) || st.is(Blocks.COBBLESTONE)) c = 0xFF7A7E85;
                            else if (st.is(Blocks.SNOW) || st.is(Blocks.SNOW_BLOCK)) c = 0xFFF0F4F8;
                            else c = 0xFF3E8E41;
                        }
                        int px = r + dx * cell, py = r + dz * cell;
                        if (px >= 0 && py >= 0 && px + cell <= s && py + cell <= s) g.fill(px, py, px + cell, py + cell, c);
                    }
                }
                g.fill(r - 2, r - 2, r + 2, r + 2, 0xFFFFFFFF);
                g.drawCenteredString(mc.font, "N", r, 2, 0xFFFF4444); g.drawCenteredString(mc.font, "S", r, s - 9, 0xFFCCCCCC);
                g.drawString(mc.font, "W", 2, r - 4, 0xFFCCCCCC, false); g.drawString(mc.font, "E", s - 7, r - 4, 0xFFCCCCCC, false);
                if (minimapShowCoords) {
                    String mcTxt = pPos.getX() + ", " + pPos.getY() + ", " + pPos.getZ();
                    g.fill(0, s + 1, s, s + 11, 0x880A0D12); g.drawCenteredString(mc.font, mcTxt, r, s + 2, 0xFFFFFFFF);
                }
                g.pose().popMatrix();
            }

            if (customCrosshair) {
                int cx = sw / 2, cy = sh / 2;
                int cc = crosshairRgb ? (0xFF000000 | java.awt.Color.HSBtoRGB((now % 3000L) / 3000.0f, 0.85f, 1.0f)) : crosshairColor;
                if (crosshairDotCenter) g.fill(cx, cy, cx + 1, cy + 1, cc);
                if (crosshairStyle == 1) g.fill(cx - 1, cy - 1, cx + 2, cy + 2, cc);
                else if (crosshairStyle == 2) {
                    g.fill(cx - crosshairSize, cy - crosshairSize, cx + crosshairSize, cy - crosshairSize + 1, cc);
                    g.fill(cx - crosshairSize, cy + crosshairSize, cx + crosshairSize, cy + crosshairSize + 1, cc);
                    g.fill(cx - crosshairSize, cy - crosshairSize, cx - crosshairSize + 1, cy + crosshairSize, cc);
                    g.fill(cx + crosshairSize, cy - crosshairSize, cx + crosshairSize + 1, cy + crosshairSize, cc);
                } else {
                    g.fill(cx - crosshairGap - crosshairSize, cy, cx - crosshairGap, cy + crosshairThickness, cc);
                    g.fill(cx + crosshairGap + 1, cy, cx + crosshairGap + 1 + crosshairSize, cy + crosshairThickness, cc);
                    g.fill(cx, cy - crosshairGap - crosshairSize, cx + crosshairThickness, cy - crosshairGap, cc);
                    g.fill(cx, cy + crosshairGap + 1, cx + crosshairThickness, cy + crosshairGap + 1 + crosshairSize, cc);
                }
            }
        });
    }

    private static void drawCustomPill(GuiGraphics g, Minecraft mc, int x, int y, float scale, int bgMode, int txtCol, String text) {
        g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(scale, scale);
        int w = mc.font.width(text) + 8;
        if (bgMode > 0) {
            g.fill(0, 0, w, 11, 0x660D0D0D);
            if (bgMode == 1) g.fill(0, 0, 2, 11, getThemeColor());
        }
        g.drawString(mc.font, text, 4, 2, txtCol, true);
        g.pose().popMatrix();
    }

    public static void loadCustomPng(File file, boolean isCape) {
        try (FileInputStream in = new FileInputStream(file)) {
            DynamicTexture tex = new DynamicTexture(() -> "solstice_" + file.getName(), NativeImage.read(in));
            Identifier id = Identifier.fromNamespaceAndPath("solstice-client", (isCape ? "cape_" : "skin_") + System.currentTimeMillis());
            Minecraft.getInstance().getTextureManager().register(id, tex);
            if (isCape) { activeCapeTexture = id; activeCapeName = file.getName(); }
            else { activeSkinTexture = id; activeSkinName = file.getName(); }
        } catch (Exception ignored) {}
    }

    private static void drawKeyBox(GuiGraphics g, Minecraft mc, int x, int y, int w, int h, String lbl, String sub, boolean pressed) {
        int theme = getThemeColor();
        int unpressedBg = keystrokesBgMode == 0 ? 0x00000000 : 0x660D0D0D;
        g.fill(x, y, x + w, y + h, pressed ? theme : unpressedBg);
        int fg = (pressed && theme == 0xFFFFFFFF) ? 0xFF111111 : keystrokesTextColor;
        if (sub.isEmpty()) g.drawCenteredString(mc.font, lbl, x + w / 2, y + (h - 8) / 2, fg);
        else { g.drawCenteredString(mc.font, lbl, x + w / 2, y + 2, fg); g.drawCenteredString(mc.font, sub, x + w / 2, y + 12, fg); }
    }

    private static boolean checkKeyPress(long win, int code) {
        if (code < 0 || code >= keyWasDown.length) return false;
        boolean down = GLFW.glfwGetKey(win, code) == GLFW.GLFW_PRESS, trig = down && !keyWasDown[code];
        keyWasDown[code] = down; return trig;
    }

    private static void cleanOldClicks(List<Long> list, long now) {
        Iterator<Long> it = list.iterator();
        while (it.hasNext()) if (now - it.next() > 1000) it.remove();
    }

    public static String getKeyName(int code) {
        if (code < 0) return "NONE";
        String n = GLFW.glfwGetKeyName(code, 0);
        return n != null ? n.toUpperCase() : (code == GLFW.GLFW_KEY_RIGHT_SHIFT ? "RSHIFT" : "K" + code);
    }
}
