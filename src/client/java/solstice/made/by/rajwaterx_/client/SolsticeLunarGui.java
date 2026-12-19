package solstice.made.by.rajwaterx_.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.*;
import static solstice.made.by.rajwaterx_.client.SolsticeClientClient.*;
import static solstice.made.by.rajwaterx_.client.PvpState.*;

public class SolsticeLunarGui extends Screen {
    private int topTab = 0; // 0=MODS, 1=THEME, 2=WAYPOINTS, 3=MACROS, 4=COSMETICS
    private int catFilter = 0; // 0=ALL, 1=PVP, 2=VISUALS, 3=HUD
    private String searchQuery = "";
    private EditBox searchBox = null, macroEditBox = null;
    private boolean typingSearch = false;
    private int editingMacroIdx = -1;
    private ModCard openOptionsCard = null;
    private double scrollY = 0, targetScrollY = 0, lastDragY = 0;
    private boolean draggingScroll = false;
    private String waitingForKey = null;
    private SubSetting draggingSlider = null;

    private final List<ModCard> cards = new ArrayList<>();
    private final List<SubSetting> activeSubSettings = new ArrayList<>();

    public static class SubSetting {
        String label;
        int type; // 0=Toggle, 1=Cycle, 2=Draggable Slider Bar
        BooleanSupplier bGet; Consumer<Boolean> bSet;
        Supplier<String> valText;
        Runnable onPrev, onNext;
        FloatSupplier fGet; FloatConsumer fSet;
        float min, max;

        static SubSetting toggle(String l, BooleanSupplier g, Consumer<Boolean> s) {
            SubSetting ss = new SubSetting(); ss.label = l; ss.type = 0; ss.bGet = g; ss.bSet = s; return ss;
        }
        static SubSetting cycle(String l, Supplier<String> txt, Runnable prev, Runnable next) {
            SubSetting ss = new SubSetting(); ss.label = l; ss.type = 1; ss.valText = txt; ss.onPrev = prev; ss.onNext = next; return ss;
        }
        static SubSetting slider(String l, float min, float max, FloatSupplier g, FloatConsumer s, Supplier<String> fmt) {
            SubSetting ss = new SubSetting(); ss.label = l; ss.type = 2; ss.min = min; ss.max = max; ss.fGet = g; ss.fSet = s; ss.valText = fmt; return ss;
        }
    }

    @FunctionalInterface public interface FloatSupplier { float get(); }
    @FunctionalInterface public interface FloatConsumer { void accept(float v); }

    public static class ModCard {
        String name, desc, keyId;
        int cat, iconId;
        BooleanSupplier enabled;
        Consumer<Boolean> setEnabled;
        IntSupplier keyGet; IntConsumer keySet;
        Runnable buildOptions;
        float animProgress = 0.0f, clickPop = 0.0f;

        ModCard(String n, String d, int icId, int c, BooleanSupplier en, Consumer<Boolean> sen, String kid, IntSupplier kg, IntConsumer ks, Runnable opts) {
            animProgress = en.getAsBoolean() ? 1.0f : 0.0f;
            name = n; desc = d; iconId = icId; cat = c; enabled = en; setEnabled = sen; keyId = kid; keyGet = kg; keySet = ks; buildOptions = opts;
        }
    }

    public SolsticeLunarGui() { super(Component.literal("Solstice Client")); }
    public void openSkinsTab() { this.topTab = 4; }
    @Override protected void init() { rebuildCards(); }
    @Override public void onClose() { SolsticeConfig.save(); super.onClose(); }

    private static final int[] PALETTE = {0xFFFFFFFF, 0xFF00A8FF, 0xFFFF3B5C, 0xFF00E676, 0xFFFFD600, 0xFFAA00FF};
    private static final String[] PALETTE_NAMES = {"White", "Blue", "Crimson", "Green", "Gold", "Purple"};

    private static String colorName(int c) {
        for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == c) return PALETTE_NAMES[i];
        return "White";
    }
    private static int nextColor(int c) {
        for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == c) return PALETTE[(i + 1) % PALETTE.length];
        return PALETTE[0];
    }

    private void rebuildCards() {
        cards.clear();
        // ==================== 1 = PVP & MECHANICS (Every feature separate!) ====================
        // SWORD PVP CATEGORY (cat = 1)
        cards.add(new ModCard("BetterHitReg HUD", "0-100ms hit window, latency & reg %", 1, 1, () -> swordBetterHitReg, v -> swordBetterHitReg = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show HitReg % & Latency", () -> swordHitRegStats, v -> swordHitRegStats = v));
            activeSubSettings.add(SubSetting.slider("Optimal Window (ms)", 0f, 100f, () -> (float) swordHitWindowMs, v -> swordHitWindowMs = Math.round(v), () -> swordHitWindowMs + "ms"));
        }));
        cards.add(new ModCard("Better Swings", "Custom 1.7 swing feel & animation speed", 1, 1, () -> swordBetterSwings, v -> swordBetterSwings = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Swing Speed", 0.4f, 2.0f, () -> swordSwingSpeed, v -> swordSwingSpeed = v, () -> String.format("%.2fx", swordSwingSpeed)));
        }));
        cards.add(new ModCard("Crit & MaxCombo HUD", "Live crit rate % & best combo streak", 7, 1, () -> swordCritTracker, v -> swordCritTracker = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Crit & MaxCombo", () -> swordCritTracker, v -> swordCritTracker = v));
        }));
        cards.add(new ModCard("Sprint-Reset Cue", "Audio click when 100% W-tap ready", 6, 1, () -> swordSprintResetCue, v -> swordSprintResetCue = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Play 100% Charge Tick", () -> swordSprintResetCue, v -> swordSprintResetCue = v));
        }));
        cards.add(new ModCard("Shield Stun Timer", "Live 5.0s countdown on axe disable", 8, 1, () -> swordShieldStun, v -> swordShieldStun = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Stun Countdown", () -> swordShieldStun, v -> swordShieldStun = v));
        }));
        cards.add(new ModCard("Strafe Rhythm HUD", "Visual A/D strafe indicator on screen", 4, 1, () -> swordStrafeHud, v -> swordStrafeHud = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show A/D Strafe Arrows", () -> swordStrafeHud, v -> swordStrafeHud = v));
        }));
        cards.add(new ModCard("Sweep Slash Tint", "Custom color tint on sword sweep hits", 7, 1, () -> swordSweepColor, v -> swordSweepColor = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.cycle("Sweep Color", () -> colorName(swordSweepTint), () -> swordSweepTint = PALETTE[0], () -> swordSweepTint = nextColor(swordSweepTint)));
        }));

        // MACE PVP CATEGORY (cat = 2)
        cards.add(new ModCard("Mace Smash HUD", "Live fall distance & smash damage meter", 3, 2, () -> maceSmashHud, v -> maceSmashHud = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Crit Alert Height", 1.5f, 10.0f, () -> maceAlertHeight, v -> maceAlertHeight = v, () -> String.format("%.1fm", maceAlertHeight)));
            activeSubSettings.add(SubSetting.toggle("Crit Height Chime", () -> maceCritChime, v -> maceCritChime = v));
        }));
        cards.add(new ModCard("Wind Charge HUD", "Live Wind Charge stack & cooldown bar", 4, 2, () -> maceWindChargeHud, v -> maceWindChargeHud = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Wind Charge HUD", () -> maceWindChargeHud, v -> maceWindChargeHud = v));
        }));
        cards.add(new ModCard("Mace Fall Speed", "Vertical drop velocity in m/s", 11, 2, () -> maceVelocityPill, v -> maceVelocityPill = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Fall Velocity (m/s)", () -> maceVelocityPill, v -> maceVelocityPill = v));
        }));
        cards.add(new ModCard("Mace Airtime Pill", "Tracks airborne hangtime in seconds", 10, 2, () -> maceAirtimeCounter, v -> maceAirtimeCounter = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Airtime Counter", () -> maceAirtimeCounter, v -> maceAirtimeCounter = v));
        }));
        cards.add(new ModCard("Breach Armor View", "Shows target armor points when holding Mace", 8, 2, () -> maceBreachEstimator, v -> maceBreachEstimator = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Target Armor Bar", () -> maceBreachEstimator, v -> maceBreachEstimator = v));
        }));
        cards.add(new ModCard("Smash Landing Flash", "Green crosshair pulse on smash landing", 15, 2, () -> maceLandingFlash, v -> maceLandingFlash = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Enable Landing Flash", () -> maceLandingFlash, v -> maceLandingFlash = v));
        }));

        // CRYSTAL & ANCHOR PVP CATEGORY (cat = 3)
        cards.add(new ModCard("CPvP Supply Counter", "Crystals, Obsidian, Anchors & Glowstone", 3, 3, () -> cpvpSupplyBar, v -> cpvpSupplyBar = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Supply Bar", () -> cpvpSupplyBar, v -> cpvpSupplyBar = v));
        }));
        cards.add(new ModCard("Pearl Cooldown HUD", "Live Ender Pearl recovery countdown", 11, 3, () -> cpvpPearlTimer, v -> cpvpPearlTimer = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Pearl Timer", () -> cpvpPearlTimer, v -> cpvpPearlTimer = v));
        }));
        cards.add(new ModCard("Anchor Charge HUD", "Shows targeted Respawn Anchor 0/4-4/4", 10, 3, () -> cpvpAnchorChargeHud, v -> cpvpAnchorChargeHud = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Anchor Charge", () -> cpvpAnchorChargeHud, v -> cpvpAnchorChargeHud = v));
        }));
        cards.add(new ModCard("Crystal Safe Range", "Warns when inside lethal 5.5m blast radius", 13, 3, () -> cpvpSafeRadiusHud, v -> cpvpSafeRadiusHud = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Safe/Danger Meter", () -> cpvpSafeRadiusHud, v -> cpvpSafeRadiusHud = v));
        }));
        cards.add(new ModCard("Chorus Timer HUD", "Cooldown tracker for Chorus Fruit", 18, 3, () -> cpvpConsumableTimer, v -> cpvpConsumableTimer = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Chorus Timer", () -> cpvpConsumableTimer, v -> cpvpConsumableTimer = v));
        }));
        cards.add(new ModCard("Low-HP Totem Flash", "Red edge alert below 4 hearts (8 HP)", 7, 3, () -> cpvpLowHpWarning, v -> cpvpLowHpWarning = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Enable Low-HP Warning", () -> cpvpLowHpWarning, v -> cpvpLowHpWarning = v));
        }));

        cards.add(new ModCard("Auto Sprint", "Automatically sprint while moving", 1, 1, () -> autoSprint, v -> autoSprint = v, "sprint", () -> keyAutoSprint, k -> keyAutoSprint = k, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Omni-Sprint (All Directions)", () -> sprintOmni, v -> sprintOmni = v));
            activeSubSettings.add(SubSetting.toggle("Sprint in Water", () -> sprintKeepInWater, v -> sprintKeepInWater = v));
        }));
        cards.add(new ModCard("Toggle Sneak", "Tap sneak once to lock crouch", 2, 1, () -> toggleSneak, v -> toggleSneak = v, "sneak", () -> keyToggleSneak, k -> keyToggleSneak = k, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Keep Sneak Active", () -> toggleSneak, v -> toggleSneak = v));
            activeSubSettings.add(SubSetting.toggle("Sneak Inside Menus", () -> sneakInMenus, v -> sneakInMenus = v));
        }));
        cards.add(new ModCard("FastPlace", "Remove block & item click delay", 3, 1, () -> fastPlace, v -> fastPlace = v, "fp", () -> keyFastPlace, k -> keyFastPlace = k, () -> {
            activeSubSettings.clear();
            String[] m = {"Blocks Only", "Items Only", "Both"};
            activeSubSettings.add(SubSetting.cycle("Target Mode", () -> m[fastPlaceMode], () -> fastPlaceMode = (fastPlaceMode + 2) % 3, () -> fastPlaceMode = (fastPlaceMode + 1) % 3));
            activeSubSettings.add(SubSetting.slider("Click Delay", 0f, 3f, () -> fastPlaceDelay, v -> fastPlaceDelay = Math.round(v), () -> fastPlaceDelay + " ticks"));
        }));
        cards.add(new ModCard("Smooth Freelook", "Player-locked 360 camera rotation", 4, 1, () -> freelook, v -> freelook = v, "fl", () -> keyFreelook, k -> keyFreelook = k, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Lock 360 Camera", () -> freelook, v -> freelook = v));
            activeSubSettings.add(SubSetting.toggle("Reset View on Release", () -> freelookResetOnRelease, v -> freelookResetOnRelease = v));
        }));
        cards.add(new ModCard("Hit Sounds", "Custom melee hit audio & pitch", 6, 1, () -> betterSounds, v -> betterSounds = v, "snd", () -> keySounds, k -> keySounds = k, () -> {
            activeSubSettings.clear();
            String[] hs = {"Hat", "Bell", "Amethyst", "Anvil", "Bass"};
            activeSubSettings.add(SubSetting.cycle("Hit Sound", () -> hs[hitSoundType], () -> hitSoundType = (hitSoundType + 4) % 5, () -> hitSoundType = (hitSoundType + 1) % 5));
            activeSubSettings.add(SubSetting.slider("Hit Pitch", 0.5f, 2.0f, () -> hitSoundPitch, v -> hitSoundPitch = v, () -> String.format("%.2fx", hitSoundPitch)));
            activeSubSettings.add(SubSetting.slider("Hit Volume", 0.1f, 1.5f, () -> hitSoundVolume, v -> hitSoundVolume = v, () -> (int)(hitSoundVolume * 100) + "%"));
        }));
        cards.add(new ModCard("Kill Sounds", "10 kill effects on opponent elimination", 6, 1, () -> killSoundsEnabled, v -> killSoundsEnabled = v, null, null, null, () -> {
            activeSubSettings.clear();
            String[] ks = {"XP Orb", "Level Up", "Firework", "Trident", "Bell", "Thunder", "Dragon", "Wither", "Totem", "Anvil"};
            activeSubSettings.add(SubSetting.cycle("Kill Sound", () -> ks[killSoundType], () -> killSoundType = (killSoundType + 9) % 10, () -> killSoundType = (killSoundType + 1) % 10));
            activeSubSettings.add(SubSetting.slider("Kill Volume", 0.1f, 1.5f, () -> hitSoundVolume, v -> hitSoundVolume = v, () -> (int)(hitSoundVolume * 100) + "%"));
        }));
        cards.add(new ModCard("Hit Color Flash", "Screen tint flash when landing hits", 7, 1, () -> hitColorEnabled, v -> hitColorEnabled = v, null, null, null, () -> {
            activeSubSettings.clear();
            int[] cols = {0x55FF2244, 0x5500A8FF, 0x5500FF88, 0x55FFD600, 0x55FFFFFF};
            String[] names = {"Crimson Red", "Electric Blue", "Neon Green", "Gold", "White"};
            activeSubSettings.add(SubSetting.cycle("Flash Color", () -> {
                for (int i = 0; i < cols.length; i++) if (cols[i] == hitFlashColor) return names[i];
                return "Crimson Red";
            }, () -> hitFlashColor = cols[0], () -> {
                int idx = 0; for (int i = 0; i < cols.length; i++) if (cols[i] == hitFlashColor) idx = (i + 1) % cols.length;
                hitFlashColor = cols[idx];
            }));
            activeSubSettings.add(SubSetting.slider("Flash Duration", 2f, 14f, () -> hitFlashDuration, v -> hitFlashDuration = Math.round(v), () -> hitFlashDuration + " ticks"));
        }));
        cards.add(new ModCard("Sweep Attack Tint", "Custom color tint on sword sweeps", 7, 1, () -> sweepTintEnabled, v -> sweepTintEnabled = v, null, null, null, () -> {
            activeSubSettings.clear();
            int[] cols = {0x4400A8FF, 0x44FF2244, 0x4400FF88, 0x44FFD600, 0x44FFFFFF};
            String[] names = {"Blue", "Red", "Green", "Gold", "White"};
            activeSubSettings.add(SubSetting.cycle("Sweep Color", () -> {
                for (int i = 0; i < cols.length; i++) if (cols[i] == sweepTintColor) return names[i];
                return "Blue";
            }, () -> sweepTintColor = cols[0], () -> {
                int idx = 0; for (int i = 0; i < cols.length; i++) if (cols[i] == sweepTintColor) idx = (i + 1) % cols.length;
                sweepTintColor = cols[idx];
            }));
        }));
        cards.add(new ModCard("Auto-GG", "Automatically say GG at match end", 5, 1, () -> autoGgEnabled, v -> autoGgEnabled = v, null, null, null, () -> {
            activeSubSettings.clear();
            String[] ggs = {"gg", "GG!", "gg wp!", "Good game!"};
            activeSubSettings.add(SubSetting.cycle("Auto-GG Message", () -> ggs[autoGgMsgIndex], () -> autoGgMsgIndex = (autoGgMsgIndex + 3) % 4, () -> autoGgMsgIndex = (autoGgMsgIndex + 1) % 4));
        }));
        cards.add(new ModCard("Mending Alert", "Chime when armor hits 100% repaired", 8, 1, () -> mendingAlert, v -> mendingAlert = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Alert Volume", 0.1f, 1.5f, () -> alertVolume, v -> alertVolume = v, () -> (int)(alertVolume * 100) + "%"));
        }));

        // ==================== 2 = VISUALS (Every feature separate!) ====================
        cards.add(new ModCard("Low Shield", "Lower held shield in 1st-person PvP", 8, 4, () -> lowShield, v -> lowShield = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Lower Offset", 0.05f, 0.65f, () -> lowShieldOffset, v -> lowShieldOffset = v, () -> String.format("-%.2f", lowShieldOffset)));
            activeSubSettings.add(SubSetting.toggle("Only Lower When Not Blocking", () -> lowShieldOnlyIdle, v -> lowShieldOnlyIdle = v));
        }));
        cards.add(new ModCard("Low Fire", "Reduce screen fire overlay height", 10, 4, () -> lowFire, v -> lowFire = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Fire Reduction %", 0.10f, 0.85f, () -> lowFireHeight, v -> lowFireHeight = v, () -> (int)(lowFireHeight * 100) + "%"));
        }));
        cards.add(new ModCard("Hand & Item Scale", "Resize & position 1st-person items", 9, 4, () -> itemScaleEnabled, v -> itemScaleEnabled = v, "scale", () -> keyItemScale, k -> keyItemScale = k, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Mainhand Scale", 0.20f, 2.00f, () -> mainHandScale, v -> mainHandScale = v, () -> String.format("%.2fx", mainHandScale)));
            activeSubSettings.add(SubSetting.slider("Mainhand X Offset", -0.50f, 0.50f, () -> mainHandX, v -> mainHandX = v, () -> String.format("%.2f", mainHandX)));
            activeSubSettings.add(SubSetting.slider("Mainhand Y Offset", -0.50f, 0.50f, () -> mainHandY, v -> mainHandY = v, () -> String.format("%.2f", mainHandY)));
            activeSubSettings.add(SubSetting.slider("Mainhand Rotation", -180f, 180f, () -> mainHandRot, v -> mainHandRot = v, () -> (int) mainHandRot + "°"));
            activeSubSettings.add(SubSetting.slider("Offhand Scale", 0.20f, 2.00f, () -> offHandScale, v -> offHandScale = v, () -> String.format("%.2fx", offHandScale)));
        }));
        cards.add(new ModCard("CleanView", "Remove Pumpkin, Spyglass & Portal blur", 14, 4, () -> noSpyglassOverlay, v -> { noSpyglassOverlay = v; noPumpkinOverlay = v; noPortalOverlay = v; noVignette = v; }, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("No Pumpkin Blur", () -> noPumpkinOverlay, v -> noPumpkinOverlay = v));
            activeSubSettings.add(SubSetting.toggle("No Spyglass Border", () -> noSpyglassOverlay, v -> noSpyglassOverlay = v));
            activeSubSettings.add(SubSetting.toggle("No Portal Wobble", () -> noPortalOverlay, v -> noPortalOverlay = v));
            activeSubSettings.add(SubSetting.toggle("No Corner Vignette", () -> noVignette, v -> noVignette = v));
            activeSubSettings.add(SubSetting.toggle("Anti-Blind & Nausea", () -> antiBlindness, v -> { antiBlindness = v; antiNausea = v; }));
        }));
        cards.add(new ModCard("Fullbright", "Gamma % or Night Vision lighting", 10, 4, () -> fullbright, v -> fullbright = v, "fb", () -> keyFullbright, k -> keyFullbright = k, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.cycle("Mode", () -> fullbrightMode == 0 ? "Gamma %" : "Night Vision", () -> fullbrightMode = 1 - fullbrightMode, () -> fullbrightMode = 1 - fullbrightMode));
            activeSubSettings.add(SubSetting.slider("Brightness %", 25f, 100f, () -> fullbrightPercent, v -> fullbrightPercent = Math.round(v), () -> fullbrightPercent + "%"));
        }));
        cards.add(new ModCard("Saturation Boost", "Boost world color vibrance", 14, 4, () -> saturationBoost, v -> saturationBoost = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Vibrance Level", 1.0f, 2.4f, () -> saturationLevel, v -> saturationLevel = v, () -> String.format("%.2fx", saturationLevel)));
        }));
        cards.add(new ModCard("HurtCam", "Disable or reduce damage screen shake", 13, 4, () -> hurtCamEnabled, v -> hurtCamEnabled = v, null, null, null, () -> {
            activeSubSettings.clear();
            String[] hc = {"No Shake (0%)", "Low Shake", "Normal"};
            activeSubSettings.add(SubSetting.cycle("Shake Strength", () -> hc[hurtCamIntensity], () -> hurtCamIntensity = (hurtCamIntensity + 2) % 3, () -> hurtCamIntensity = (hurtCamIntensity + 1) % 3));
        }));
        cards.add(new ModCard("Motion Blur", "Linear, Smooth & Radial sprint blur", 13, 4, () -> motionBlurEnabled, v -> motionBlurEnabled = v, null, null, null, () -> {
            activeSubSettings.clear();
            String[] mb = {"Linear", "Smooth", "Radial"};
            activeSubSettings.add(SubSetting.cycle("Blur Style", () -> mb[motionBlurType], () -> motionBlurType = (motionBlurType + 2) % 3, () -> motionBlurType = (motionBlurType + 1) % 3));
            activeSubSettings.add(SubSetting.slider("Blur Intensity", 10f, 60f, () -> motionBlurStrength, v -> motionBlurStrength = Math.round(v), () -> motionBlurStrength + "%"));
        }));
        cards.add(new ModCard("Time Changer", "Override client sky time of day", 10, 4, () -> timeChangerMode > 0, v -> timeChangerMode = v ? 1 : 0, null, null, null, () -> {
            activeSubSettings.clear();
            String[] tm = {"Vanilla", "Always Day", "Sunset", "Midnight", "Real IST"};
            activeSubSettings.add(SubSetting.cycle("Sky Time", () -> tm[timeChangerMode], () -> timeChangerMode = (timeChangerMode + 4) % 5, () -> timeChangerMode = (timeChangerMode + 1) % 5));
        }));
        cards.add(new ModCard("Weather Changer", "Force Clear, Rain or Thunder sky", 10, 4, () -> weatherChangerMode > 0, v -> weatherChangerMode = v ? 1 : 0, null, null, null, () -> {
            activeSubSettings.clear();
            String[] wm = {"Vanilla", "Always Clear", "Always Rain", "Always Thunder"};
            activeSubSettings.add(SubSetting.cycle("Weather", () -> wm[weatherChangerMode], () -> weatherChangerMode = (weatherChangerMode + 3) % 4, () -> weatherChangerMode = (weatherChangerMode + 1) % 4));
        }));
        cards.add(new ModCard("Sky Tint & Clouds", "Custom horizon tint & cloud toggle", 10, 4, () -> customSkyTint, v -> customSkyTint = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Hide Vanilla Clouds", () -> clearSky, v -> clearSky = v));
        }));
        cards.add(new ModCard("Crit Multiplier", "Spawn 1x to 5x extra crit particles", 12, 4, () -> critParticleMultiplier > 1, v -> critParticleMultiplier = v ? 3 : 1, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Crit Multiplier", 1f, 5f, () -> critParticleMultiplier, v -> critParticleMultiplier = Math.round(v), () -> critParticleMultiplier + "x"));
        }));
        cards.add(new ModCard("Particle Control", "Resize particles & vanilla density", 12, 4, () -> particleScaleEnabled, v -> particleScaleEnabled = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Particle Scale", 0.1f, 2.0f, () -> globalParticleScale, v -> globalParticleScale = v, () -> String.format("%.2fx", globalParticleScale)));
            String[] parts = {"All", "Decreased", "Minimal"};
            activeSubSettings.add(SubSetting.cycle("Density", () -> parts[particleMode], () -> particleMode = (particleMode + 2) % 3, () -> particleMode = (particleMode + 1) % 3));
        }));
        cards.add(new ModCard("Block Highlight", "Show targeted block name & border", 3, 4, () -> blockHighlightOverlay, v -> blockHighlightOverlay = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.cycle("Box Color", () -> blockHighlightRgb ? "RGB" : colorName(blockHighlightColor), () -> blockHighlightColor = PALETTE[0], () -> { blockHighlightRgb = false; blockHighlightColor = nextColor(blockHighlightColor); }));
            activeSubSettings.add(SubSetting.toggle("RGB Rainbow", () -> blockHighlightRgb, v -> blockHighlightRgb = v));
        }));
        cards.add(new ModCard("Scroll Zoom (C)", "Smooth cinematic zoom + mouse wheel", 11, 4, () -> zoomSmooth, v -> zoomSmooth = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Smooth Zoom Curve", () -> zoomSmooth, v -> zoomSmooth = v));
            activeSubSettings.add(SubSetting.slider("Default Zoom FOV", 10f, 50f, () -> zoomDefaultFov, v -> zoomDefaultFov = v, () -> (int) zoomDefaultFov + " FOV"));
            String[] fovs = {"Vanilla", "70", "90", "100", "110"};
            activeSubSettings.add(SubSetting.cycle("Base FOV", () -> fovs[fovPreset], () -> fovPreset = (fovPreset + 4) % 5, () -> fovPreset = (fovPreset + 1) % 5));
        }));
        cards.add(new ModCard("Custom Crosshair", "Cross, Dot, Circle & RGB crosshair", 15, 4, () -> customCrosshair, v -> customCrosshair = v, null, null, null, () -> {
            activeSubSettings.clear();
            String[] cs = {"Cross", "Dot", "Square/Circle"};
            activeSubSettings.add(SubSetting.cycle("Shape", () -> cs[crosshairStyle], () -> crosshairStyle = (crosshairStyle + 2) % 3, () -> crosshairStyle = (crosshairStyle + 1) % 3));
            activeSubSettings.add(SubSetting.slider("Arm Length", 2f, 14f, () -> crosshairSize, v -> crosshairSize = Math.round(v), () -> crosshairSize + "px"));
            activeSubSettings.add(SubSetting.slider("Center Gap", 0f, 10f, () -> crosshairGap, v -> crosshairGap = Math.round(v), () -> crosshairGap + "px"));
            activeSubSettings.add(SubSetting.toggle("Center Dot", () -> crosshairDotCenter, v -> crosshairDotCenter = v));
            activeSubSettings.add(SubSetting.toggle("RGB Crosshair", () -> crosshairRgb, v -> crosshairRgb = v));
        }));
        // ==================== 3 = STANDALONE HUD & UI MODULES ====================
        cards.add(new ModCard("Health Indicator", "Customizable 20/20 HP pill", 7, 5, () -> healthIndicator, v -> healthIndicator = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show as Percentage %", () -> healthShowPercent, v -> healthShowPercent = v));
            activeSubSettings.add(SubSetting.toggle("Show Pill Background", () -> healthShowBg, v -> healthShowBg = v));
            activeSubSettings.add(SubSetting.cycle("Text Color", () -> colorName(healthColor), () -> healthColor = 0xFF55FF55, () -> healthColor = nextColor(healthColor)));
            activeSubSettings.add(SubSetting.slider("Health Scale", 0.5f, 2.0f, () -> healthScale, v -> healthScale = v, () -> String.format("%.2fx", healthScale)));
        }));
        cards.add(new ModCard("Entity Health Bar", "HP bar for Mobs, Animals & Players", 7, 5, () -> entityHealthHud, v -> entityHealthHud = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Other Players' Tiers", () -> showOtherPlayerTiers, v -> showOtherPlayerTiers = v));
            String[] tiers = {"LT5", "HT5", "LT4", "HT4", "LT3", "HT3", "LT2", "HT2", "LT1", "HT1"};
            activeSubSettings.add(SubSetting.cycle("Opponent Tier Tag", () -> otherPlayerTier, () -> otherPlayerTier = "HT3", () -> {
                int idx = 0; for (int i = 0; i < tiers.length; i++) if (tiers[i].equals(otherPlayerTier)) idx = (i + 1) % tiers.length;
                otherPlayerTier = tiers[idx];
            }));
        }));
        cards.add(new ModCard("Saturation HUD", "Customizable Sat 5/20 pill", 14, 5, () -> hudSaturation, v -> hudSaturation = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show /20 Max Value", () -> satShowMax, v -> satShowMax = v));
            activeSubSettings.add(SubSetting.toggle("Show Pill Background", () -> satShowBg, v -> satShowBg = v));
            activeSubSettings.add(SubSetting.cycle("Text Color", () -> colorName(satColor), () -> satColor = 0xFFFFD600, () -> satColor = nextColor(satColor)));
            activeSubSettings.add(SubSetting.slider("Saturation Scale", 0.5f, 2.0f, () -> satScale, v -> satScale = v, () -> String.format("%.2fx", satScale)));
        }));
        cards.add(new ModCard("AppleSkin Preview", "Show +Hunger & +Sat on held food", 3, 5, () -> appleSkinPreview, v -> appleSkinPreview = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Enable Food Preview", () -> appleSkinPreview, v -> appleSkinPreview = v));
        }));
        cards.add(new ModCard("Solstice Logo", "Top-left brand watermark & [S] icon", 16, 5, () -> solsticeLogo, v -> solsticeLogo = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.cycle("Logo Color", () -> logoRgb ? "RGB" : colorName(logoColor), () -> logoColor = PALETTE[0], () -> { logoRgb = false; logoColor = nextColor(logoColor); }));
            activeSubSettings.add(SubSetting.toggle("Smooth RGB Rainbow", () -> logoRgb, v -> logoRgb = v));
            activeSubSettings.add(SubSetting.toggle("Show [S] Box Icon", () -> logoShowIcon, v -> logoShowIcon = v));
            activeSubSettings.add(SubSetting.slider("Logo Scale", 0.5f, 2.0f, () -> logoScale, v -> logoScale = v, () -> String.format("%.2fx", logoScale)));
        }));
        cards.add(new ModCard("FPS Display", "Independent FPS counter & scale bar", 19, 5, () -> hudFps, v -> hudFps = v, null, null, null, () -> {
            activeSubSettings.clear();
            String[] bgs = {"Transparent", "Dark + Bar", "Clean Dark"};
            activeSubSettings.add(SubSetting.cycle("Background", () -> bgs[fpsBgMode], () -> fpsBgMode = (fpsBgMode + 2) % 3, () -> fpsBgMode = (fpsBgMode + 1) % 3));
            activeSubSettings.add(SubSetting.cycle("Text Color", () -> colorName(fpsColor), () -> fpsColor = PALETTE[0], () -> fpsColor = nextColor(fpsColor)));
            activeSubSettings.add(SubSetting.toggle("Brackets [100 FPS]", () -> hudFpsBrackets, v -> hudFpsBrackets = v));
            activeSubSettings.add(SubSetting.slider("FPS Scale", 0.5f, 2.0f, () -> fpsScale, v -> fpsScale = v, () -> String.format("%.2fx", fpsScale)));
        }));
        cards.add(new ModCard("CPS Counter", "Independent LMB/RMB CPS display", 19, 5, () -> hudCps, v -> hudCps = v, null, null, null, () -> {
            activeSubSettings.clear();
            String[] bgs = {"Transparent", "Dark + Bar", "Clean Dark"};
            activeSubSettings.add(SubSetting.cycle("Background", () -> bgs[cpsBgMode], () -> cpsBgMode = (cpsBgMode + 2) % 3, () -> cpsBgMode = (cpsBgMode + 1) % 3));
            activeSubSettings.add(SubSetting.cycle("Text Color", () -> colorName(cpsColor), () -> cpsColor = PALETTE[0], () -> cpsColor = nextColor(cpsColor)));
            activeSubSettings.add(SubSetting.slider("CPS Scale", 0.5f, 2.0f, () -> cpsScale, v -> cpsScale = v, () -> String.format("%.2fx", cpsScale)));
        }));
        cards.add(new ModCard("Coordinates & Biome", "XYZ location & live Biome display", 4, 5, () -> hudCoords, v -> hudCoords = v, null, null, null, () -> {
            activeSubSettings.clear();
            String[] bgs = {"Transparent", "Dark + Bar", "Clean Dark"};
            activeSubSettings.add(SubSetting.toggle("Show Biome Name", () -> hudCoordsBiome, v -> hudCoordsBiome = v));
            activeSubSettings.add(SubSetting.cycle("Background", () -> bgs[coordsBgMode], () -> coordsBgMode = (coordsBgMode + 2) % 3, () -> coordsBgMode = (coordsBgMode + 1) % 3));
            activeSubSettings.add(SubSetting.cycle("Text Color", () -> colorName(coordsColor), () -> coordsColor = PALETTE[0], () -> coordsColor = nextColor(coordsColor)));
            activeSubSettings.add(SubSetting.slider("Coords Scale", 0.5f, 2.0f, () -> coordsScale, v -> coordsScale = v, () -> String.format("%.2fx", coordsScale)));
        }));
        cards.add(new ModCard("Compass Bar", "Top direction & yaw degree compass", 4, 5, () -> compassHud, v -> compassHud = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Compass Scale", 0.5f, 2.0f, () -> compassScale, v -> compassScale = v, () -> String.format("%.2fx", compassScale)));
        }));
        cards.add(new ModCard("Server IP, Ping & TPS", "Draggable Server IP, Ping & 20 TPS", 19, 5, () -> hudServerIp, v -> hudServerIp = v, null, null, null, () -> {
            activeSubSettings.clear();
            String[] bgs = {"Transparent", "Dark + Bar", "Clean Dark"};
            activeSubSettings.add(SubSetting.toggle("Show Ping (ms)", () -> hudPing, v -> hudPing = v));
            activeSubSettings.add(SubSetting.toggle("Show Server TPS", () -> hudTps, v -> hudTps = v));
            activeSubSettings.add(SubSetting.cycle("Background", () -> bgs[ipBgMode], () -> ipBgMode = (ipBgMode + 2) % 3, () -> ipBgMode = (ipBgMode + 1) % 3));
            activeSubSettings.add(SubSetting.cycle("Text Color", () -> colorName(ipColor), () -> ipColor = PALETTE[0], () -> ipColor = nextColor(ipColor)));
            activeSubSettings.add(SubSetting.slider("IP HUD Scale", 0.5f, 2.0f, () -> ipScale, v -> ipScale = v, () -> String.format("%.2fx", ipScale)));
        }));
        cards.add(new ModCard("Uku Armor HUD", "Vertical/Horizontal, %, bars & sound", 8, 5, () -> armorHud, v -> armorHud = v, "armor", () -> keyArmorHud, k -> keyArmorHud = k, () -> {
            activeSubSettings.clear();
            String[] bgs = {"Transparent", "Dark Box", "Outlined"};
            String[] dm = {"Numbers", "Percent %", "Vanilla Bar"};
            activeSubSettings.add(SubSetting.toggle("Vertical Stack Layout", () -> armorVertical, v -> armorVertical = v));
            activeSubSettings.add(SubSetting.cycle("Background", () -> bgs[armorBgStyle], () -> armorBgStyle = (armorBgStyle + 2) % 3, () -> armorBgStyle = (armorBgStyle + 1) % 3));
            activeSubSettings.add(SubSetting.cycle("Durability Type", () -> dm[armorDisplayMode], () -> armorDisplayMode = (armorDisplayMode + 2) % 3, () -> armorDisplayMode = (armorDisplayMode + 1) % 3));
            activeSubSettings.add(SubSetting.toggle("Low Durability Sound", () -> armorLowSound, v -> armorLowSound = v));
            activeSubSettings.add(SubSetting.slider("Armor HUD Scale", 0.5f, 2.0f, () -> armorScale, v -> armorScale = v, () -> String.format("%.2fx", armorScale)));
        }));
        cards.add(new ModCard("Keystrokes", "WASD + LMB/RMB overlay & scale bar", 20, 5, () -> keystrokesHud, v -> keystrokesHud = v, "ks", () -> keyKeystrokes, k -> keyKeystrokes = k, () -> {
            activeSubSettings.clear();
            String[] bgs = {"Transparent", "Dark Box"};
            activeSubSettings.add(SubSetting.cycle("Box Background", () -> bgs[keystrokesBgMode], () -> keystrokesBgMode = 1 - keystrokesBgMode, () -> keystrokesBgMode = 1 - keystrokesBgMode));
            activeSubSettings.add(SubSetting.cycle("Key Text Color", () -> colorName(keystrokesTextColor), () -> keystrokesTextColor = PALETTE[0], () -> keystrokesTextColor = nextColor(keystrokesTextColor)));
            activeSubSettings.add(SubSetting.toggle("Show CPS on Buttons", () -> keystrokesShowCps, v -> keystrokesShowCps = v));
            activeSubSettings.add(SubSetting.slider("Keystrokes Scale", 0.5f, 2.0f, () -> keystrokesScale, v -> keystrokesScale = v, () -> String.format("%.2fx", keystrokesScale)));
        }));
        cards.add(new ModCard("Potion Timers", "Real potion icons + 01:00 timer", 18, 5, () -> potionHud, v -> potionHud = v, "pot", () -> keyPotionHud, k -> keyPotionHud = k, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Icon + Timer Only (Lunar)", () -> potionIconOnly, v -> potionIconOnly = v));
            activeSubSettings.add(SubSetting.toggle("Show Background", () -> potionBg, v -> potionBg = v));
            activeSubSettings.add(SubSetting.cycle("Timer Text Color", () -> colorName(potionColor), () -> potionColor = PALETTE[0], () -> potionColor = nextColor(potionColor)));
            activeSubSettings.add(SubSetting.slider("Potion HUD Scale", 0.5f, 2.0f, () -> potionScale, v -> potionScale = v, () -> String.format("%.2fx", potionScale)));
        }));
        cards.add(new ModCard("Xaero Minimap", "High-res terrain, water & N/S/E/W map", 17, 5, () -> minimapEnabled, v -> minimapEnabled = v, "map", () -> keyMinimap, k -> keyMinimap = k, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Map Size (px)", 64f, 128f, () -> minimapSize, v -> minimapSize = Math.round(v), () -> minimapSize + "px"));
            activeSubSettings.add(SubSetting.slider("Minimap Scale", 0.5f, 2.0f, () -> minimapScale, v -> minimapScale = v, () -> String.format("%.2fx", minimapScale)));
            activeSubSettings.add(SubSetting.toggle("Show Coords Under Map", () -> minimapShowCoords, v -> minimapShowCoords = v));
        }));
        cards.add(new ModCard("Target HUD", "Opponent HP bar & name on hit", 7, 5, () -> targetHudEnabled, v -> targetHudEnabled = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Background", () -> targetHudBg, v -> targetHudBg = v));
            activeSubSettings.add(SubSetting.slider("Target HUD Scale", 0.5f, 2.0f, () -> targetScale, v -> targetScale = v, () -> String.format("%.2fx", targetScale)));
        }));
        cards.add(new ModCard("Reach Display", "Exact hit reach distance HUD", 7, 5, () -> hudReach, v -> hudReach = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Reach HUD Scale", 0.5f, 2.0f, () -> reachScale, v -> reachScale = v, () -> String.format("%.2fx", reachScale)));
        }));
        cards.add(new ModCard("Combo Counter", "Live consecutive hit combo HUD", 7, 5, () -> hudCombo, v -> hudCombo = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Combo HUD Scale", 0.5f, 2.0f, () -> comboScale, v -> comboScale = v, () -> String.format("%.2fx", comboScale)));
        }));
        cards.add(new ModCard("Totems & XP HUD", "Totem of Undying & XP bottle count", 3, 5, () -> hudTotems, v -> hudTotems = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show XP Bottles", () -> hudXpBottles, v -> hudXpBottles = v));
            activeSubSettings.add(SubSetting.slider("Totem HUD Scale", 0.5f, 2.0f, () -> totemScale, v -> totemScale = v, () -> String.format("%.2fx", totemScale)));
        }));
        cards.add(new ModCard("Item Icon Bar", "GApple, Pearl & Arrow visual counter", 3, 5, () -> hudItemCounter, v -> hudItemCounter = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Item Bar Scale", 0.5f, 2.0f, () -> itemCountScale, v -> itemCountScale = v, () -> String.format("%.2fx", itemCountScale)));
        }));
        cards.add(new ModCard("Offhand Mirror", "Show offhand item next to crosshair", 9, 5, () -> hudOffhandMirror, v -> hudOffhandMirror = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.slider("Offhand Scale", 0.5f, 2.0f, () -> offhandScale, v -> offhandScale = v, () -> String.format("%.2fx", offhandScale)));
        }));
        cards.add(new ModCard("Day & IST Clock", "World Day counter & Punjab/India time", 10, 5, () -> hudClockIst, v -> hudClockIst = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("World Day Counter", () -> hudDayCounter, v -> hudDayCounter = v));
            activeSubSettings.add(SubSetting.slider("Clock Scale", 0.5f, 2.0f, () -> clockScale, v -> clockScale = v, () -> String.format("%.2fx", clockScale)));
        }));
        cards.add(new ModCard("Playtime & Timer", "Session playtime & resettable timer", 10, 5, () -> hudPlaytime, v -> { hudPlaytime = v; hudStopwatch = v; }, "sw", () -> keyStopwatch, k -> keyStopwatch = k, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Show Stopwatch Timer", () -> hudStopwatch, v -> hudStopwatch = v));
            activeSubSettings.add(SubSetting.slider("Timer Scale", 0.5f, 2.0f, () -> playScale, v -> playScale = v, () -> String.format("%.2fx", playScale)));
        }));
        cards.add(new ModCard("UI & Menu Toggles", "Scoreboard, Tab, BossBar, ActionBar & Menu", 5, 5, () -> customMainMenu, v -> customMainMenu = v, null, null, null, () -> {
            activeSubSettings.clear();
            activeSubSettings.add(SubSetting.toggle("Custom Solstice Main Menu", () -> customMainMenu, v -> customMainMenu = v));
            activeSubSettings.add(SubSetting.toggle("Show Right Scoreboard", () -> showScoreboard, v -> showScoreboard = v));
            activeSubSettings.add(SubSetting.toggle("Show Tab Player List", () -> showTabList, v -> showTabList = v));
            activeSubSettings.add(SubSetting.toggle("Show Top BossBar", () -> showBossBar, v -> showBossBar = v));
            activeSubSettings.add(SubSetting.toggle("Show Hotbar Action Bar", () -> showActionBar, v -> showActionBar = v));
            activeSubSettings.add(SubSetting.toggle("Nick Hider (Name Protect)", () -> nameProtect, v -> nameProtect = v));
        }));
    }
    private List<ModCard> filteredCards() {
        List<ModCard> out = new ArrayList<>();
        String q = searchQuery.toLowerCase().trim();
        for (ModCard c : cards) {
            if (catFilter != 0 && c.cat != catFilter) continue;
            if (!q.isEmpty() && !c.name.toLowerCase().contains(q) && !c.desc.toLowerCase().contains(q)) continue;
            out.add(c);
        }
        return out;
    }

    private void drawVectorIcon(GuiGraphics g, int id, int cx, int cy, int col) {
        g.fill(cx - 8, cy - 1, cx + 8, cy + 13, 0x33FFFFFF);
        switch (id % 6) {
            case 0 -> g.fill(cx - 4, cy + 2, cx + 4, cy + 10, col);
            case 1 -> { g.fill(cx - 5, cy + 5, cx + 5, cy + 7, col); g.fill(cx - 1, cy + 1, cx + 1, cy + 11, col); }
            case 2 -> { g.fill(cx - 5, cy + 2, cx + 5, cy + 4, col); g.fill(cx - 3, cy + 5, cx + 3, cy + 7, col); g.fill(cx - 1, cy + 8, cx + 1, cy + 10, col); }
            case 3 -> { g.fill(cx - 4, cy + 2, cx - 2, cy + 10, col); g.fill(cx + 2, cy + 2, cx + 4, cy + 10, col); g.fill(cx - 4, cy + 5, cx + 4, cy + 7, col); }
            case 4 -> { g.fill(cx - 5, cy + 1, cx + 5, cy + 2, col); g.fill(cx - 5, cy + 10, cx + 5, cy + 11, col); g.fill(cx - 5, cy + 1, cx - 4, cy + 11, col); g.fill(cx + 4, cy + 1, cx + 5, cy + 11, col); }
            default -> { g.fill(cx - 2, cy + 1, cx + 2, cy + 11, col); g.fill(cx - 5, cy + 4, cx + 5, cy + 8, col); }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (guiDarkBackdrop) g.fill(0, 0, this.width, this.height, 0x77000000);
        int theme = getThemeColor();
        int pw = this.width - 56, ph = this.height - 32, px = 28, py = 16;
        int glassBg = (guiOpacity << 24) | 0x0B0E14;

        g.fill(px, py, px + pw, py + ph, glassBg);
        g.fill(px, py, px + pw, py + 1, theme);
        g.fill(px, py + ph - 1, px + pw, py + ph, 0x44FFFFFF);
        g.fill(px, py, px + 1, py + ph, 0x44FFFFFF);
        g.fill(px + pw - 1, py, px + pw, py + ph, 0x44FFFFFF);

        g.fill(px + 1, py + 1, px + pw - 1, py + 26, 0xCC11151E);
        g.fill(px + 8, py + 6, px + 22, py + 20, theme);
        g.drawCenteredString(this.font, "S", px + 15, py + 9, theme == 0xFFFFFFFF ? 0xFF0B0C0E : 0xFFFFFFFF);
        g.drawString(this.font, "SOLSTICE", px + 26, py + 9, 0xFFFFFFFF, true);

        String[] topTabs = {"MODS", "SETTINGS", "WAYPOINTS", "MACROS", "SKINS", "CAPES"};
        int txStart = px + 78, tabW = Math.max(46, (pw - 118) / 6);
        for (int i = 0; i < topTabs.length; i++) {
            int tx = txStart + i * (tabW + 2);
            boolean sel = (topTab == i);
            g.fill(tx, py + 5, tx + tabW, py + 21, sel ? 0xCC222836 : 0x66161A22);
            if (sel) g.fill(tx, py + 20, tx + tabW, py + 21, theme);
            g.drawCenteredString(this.font, topTabs[i], tx + tabW / 2, py + 9, sel ? 0xFFFFFFFF : 0xFFAAAAAA);
        }
        g.fill(px + pw - 22, py + 5, px + pw - 6, py + 21, 0xAA3A181E);
        g.drawCenteredString(this.font, "X", px + pw - 14, py + 9, 0xFFFFFFFF);

        int sideW = 86;
        g.fill(px + 1, py + 27, px + sideW, py + ph - 1, 0x990E121A);
        g.drawString(this.font, "PROFILES", px + 8, py + 34, 0xFF778090, false);
        String[] profs = {"Default", "UHC", "Crystal PvP", "BedWars"};
        for (int i = 0; i < profs.length; i++) {
            int py2 = py + 47 + i * 20;
            boolean pSel = SolsticeConfig.activeProfile.equals(profs[i]);
            g.fill(px + 6, py2, px + sideW - 6, py2 + 17, pSel ? 0xCC1E5F9E : 0x44161A22);
            if (pSel) g.fill(px + 6, py2, px + 8, py2 + 17, theme);
            g.drawString(this.font, profs[i], px + 11, py2 + 5, pSel ? 0xFFFFFFFF : 0xFFAAAAAA, false);
        }

        int hudBtnY = py + ph - 26;
        g.fill(px + 6, hudBtnY, px + sideW - 6, hudBtnY + 20, 0xDD1E5F9E);
        g.drawCenteredString(this.font, "EDIT HUD LAYOUT", px + sideW / 2, hudBtnY + 6, 0xFFFFFFFF);

        int areaX = px + sideW + 10, areaY = py + 32, areaW = pw - sideW - 20, areaH = ph - 58;

        if (topTab == 0) {
            String[] cats = {"ALL", "SWORD", "MACE", "CPVP", "VISUALS", "HUD"};
            int[] pillCols = {0xCC1E88E5, 0xCC00ACC1, 0xCC8E24AA, 0xCCE53935, 0xCC43A047, 0xCCFB8C00};
            int cGap = 4, cwPill = (areaW - cGap * 5) / 6;
            for (int i = 0; i < 6; i++) {
                int cxp = areaX + i * (cwPill + cGap);
                boolean cSel = (catFilter == i);
                g.fill(cxp, areaY, cxp + cwPill, areaY + 16, cSel ? pillCols[i] : 0x99161B24);
                g.drawCenteredString(this.font, cats[i], cxp + cwPill / 2, areaY + 4, cSel ? 0xFFFFFFFF : 0xFFB0B8C4);
            }
            int sTop = areaY + 19;
            g.fill(areaX, sTop, areaX + areaW - 54, sTop + 16, typingSearch ? 0xDD1D2432 : 0xAA141923);
            g.fill(areaX, sTop + 15, areaX + areaW - 54, sTop + 16, typingSearch ? theme : 0x44FFFFFF);
            String sLbl = searchQuery.isEmpty() ? (typingSearch ? "Type module name..." : "Search (" + cards.size() + " modules)...") : ("Search: " + searchQuery + (typingSearch ? "_" : ""));
            g.drawString(this.font, sLbl, areaX + 6, sTop + 4, searchQuery.isEmpty() ? 0xFF888E99 : 0xFFFFFFFF, false);
            g.fill(areaX + areaW - 50, sTop, areaX + areaW, sTop + 16, 0xAA2A181C);
            g.drawCenteredString(this.font, "CLEAR", areaX + areaW - 25, sTop + 4, 0xFFFFFFFF);

            int gridY = areaY + 39, gridH = areaH - 39;
            g.enableScissor(areaX, gridY, areaX + areaW, gridY + gridH);
            List<ModCard> list = filteredCards();
            int cols = 3, gap = 13, cw = (areaW - gap * (cols - 1)) / cols, ch = 76;
            int rows = (int) Math.ceil(list.size() / (double) cols);
            double maxScroll = Math.max(0, rows * (ch + gap) - gridH);
            targetScrollY = Mth.clamp(targetScrollY, 0, maxScroll);
            scrollY += (targetScrollY - scrollY) * 0.35;

            for (int i = 0; i < list.size(); i++) {
                ModCard c = list.get(i);
                int col = i % cols, row = i / cols;
                int cx = areaX + col * (cw + gap);
                int cy = (int) (gridY + row * (ch + gap) - scrollY);
                if (cy + ch < gridY || cy > gridY + gridH) continue;

                boolean on = c.enabled.getAsBoolean();
                float spd = guiAnimations ? guiAnimSpeed : 1.0f;
                c.animProgress += ((on ? 1.0f : 0.0f) - c.animProgress) * spd;
                c.clickPop += (0.0f - c.clickPop) * spd;
                int pop = (int) (c.clickPop * 2.0f);
                int rx = cx - pop, ry = cy - pop, rw = cw + pop * 2, rh = ch + pop * 2;

                g.fill(rx, ry, rx + rw, ry + rh, 0xAA141923);
                g.fill(rx, ry, rx + rw, ry + 1, on ? theme : 0x33FFFFFF);
                drawVectorIcon(g, c.iconId, rx + rw / 2, ry + 4, on ? 0xFF39D353 : 0xFF888E99);
                g.drawCenteredString(this.font, c.name, rx + rw / 2, ry + 18, 0xFFFFFFFF);

                int optW = c.keyId != null ? (rw - 40) : (rw - 12);
                g.fill(rx + 6, ry + 31, rx + 6 + optW, ry + 46, 0xAA222836);
                g.drawCenteredString(this.font, "OPTIONS ⚙", rx + 6 + optW / 2, ry + 35, 0xFFE0E0E0);
                if (c.keyId != null) {
                    String kl = c.keyId.equals(waitingForKey) ? "..." : getKeyName(c.keyGet.getAsInt());
                    g.fill(rx + rw - 32, ry + 31, rx + rw - 6, ry + 46, 0xAA1A202C);
                    g.drawCenteredString(this.font, kl, rx + rw - 19, ry + 35, 0xFFFFFFFF);
                }

                g.fill(rx + 6, ry + 50, rx + rw - 6, ry + 66, 0xCC9E2A2B);
                int fillW = (int) ((rw - 12) * c.animProgress);
                if (fillW > 0) g.fill(rx + 6, ry + 50, rx + 6 + fillW, ry + 66, 0xCC1E8E3E);
                g.drawCenteredString(this.font, on ? "ENABLED" : "DISABLED", rx + rw / 2, ry + 54, 0xFFFFFFFF);
            }
            g.disableScissor();
        } else if (topTab == 1) {
            scrollY = targetScrollY = 0;
            g.drawString(this.font, "Theme, Transparency & Click Animations", areaX + 4, areaY + 4, 0xFFFFFFFF, true);
            for (int i = 0; i < PALETTE.length; i++) {
                int bx = areaX + 4 + (i % 3) * 108, by = areaY + 22 + (i / 3) * 26;
                g.fill(bx, by, bx + 102, by + 21, 0xAA181C24);
                g.fill(bx + 4, by + 4, bx + 16, by + 17, PALETTE[i]);
                g.drawString(this.font, PALETTE_NAMES[i], bx + 20, by + 7, 0xFFFFFFFF, false);
            }
            g.fill(areaX + 4, areaY + 78, areaX + 160, areaY + 99, guiRgbMode ? 0xCC1E8E3E : 0xAA181C24);
            g.drawCenteredString(this.font, "RGB Theme: " + (guiRgbMode ? "ON" : "OFF"), areaX + 82, areaY + 85, 0xFFFFFFFF);
            g.fill(areaX + 168, areaY + 78, areaX + 324, areaY + 99, guiClickSounds ? 0xCC1E8E3E : 0xAA181C24);
            g.drawCenteredString(this.font, "Click Sounds: " + (guiClickSounds ? "ON" : "OFF"), areaX + 246, areaY + 85, 0xFFFFFFFF);
            g.fill(areaX + 4, areaY + 106, areaX + 160, areaY + 127, 0xAA181C24);
            g.drawCenteredString(this.font, "Glass Opacity: " + guiOpacity, areaX + 82, areaY + 113, 0xFFFFFFFF);
            g.fill(areaX + 168, areaY + 106, areaX + 324, areaY + 127, guiDarkBackdrop ? 0xCC1E8E3E : 0xAA181C24);
            g.drawCenteredString(this.font, "World Dim: " + (guiDarkBackdrop ? "ON" : "OFF"), areaX + 246, areaY + 113, 0xFFFFFFFF);
        } else if (topTab == 2) {
            g.fill(areaX + 4, areaY + 4, areaX + 175, areaY + 25, 0xCC1E8E3E);
            g.drawCenteredString(this.font, "+ ADD CURRENT POS WAYPOINT", areaX + 89, areaY + 11, 0xFFFFFFFF);
            g.fill(areaX + 183, areaY + 4, areaX + 324, areaY + 25, 0xCC9E2A2B);
            g.drawCenteredString(this.font, "CLEAR ALL", areaX + 253, areaY + 11, 0xFFFFFFFF);
            g.fill(areaX + 4, areaY + 30, areaX + 160, areaY + 48, deathWaypointEnabled ? 0xCC1E8E3E : 0xAA181C24);
            g.drawCenteredString(this.font, "Death Auto-WP: " + (deathWaypointEnabled ? "ON" : "OFF"), areaX + 82, areaY + 35, 0xFFFFFFFF);
            g.fill(areaX + 168, areaY + 30, areaX + 324, areaY + 48, waypointDistanceColors ? 0xCC1E8E3E : 0xAA181C24);
            g.drawCenteredString(this.font, "Distance Colors: " + (waypointDistanceColors ? "ON" : "OFF"), areaX + 246, areaY + 35, 0xFFFFFFFF);
            int wy = areaY + 54;
            for (Waypoint wp : waypoints) {
                g.fill(areaX + 4, wy, areaX + areaW - 4, wy + 20, 0xAA181C24);
                g.drawString(this.font, wp.name + " (" + wp.x + ", " + wp.y + ", " + wp.z + ")", areaX + 10, wy + 6, wp.color, true);
                wy += 24;
            }
        } else if (topTab == 3) {
            g.fill(areaX + 4, areaY + 2, areaX + 104, areaY + 19, 0xCC1E8E3E);
            g.drawCenteredString(this.font, "+ ADD MACRO", areaX + 54, areaY + 7, 0xFFFFFFFF);
            g.fill(areaX + 108, areaY + 2, areaX + 224, areaY + 19, macroRepeatActive ? 0xCC9E2A2B : 0xAA181C24);
            g.drawCenteredString(this.font, macroRepeatActive ? ("STOP LOOP (#" + (activeMacroSlot + 1) + ")") : ("Loop: #" + (activeMacroSlot + 1)), areaX + 166, areaY + 7, 0xFFFFFFFF);
            g.fill(areaX + 228, areaY + 2, areaX + areaW - 4, areaY + 19, 0xAA181C24);
            g.drawCenteredString(this.font, "Every " + String.format("%.1fs", macroIntervalSec), areaX + (228 + areaW - 4) / 2, areaY + 7, 0xFFFFFFFF);

            g.enableScissor(areaX, areaY + 23, areaX + areaW, areaY + areaH);
            double maxS = Math.max(0, customMacros.size() * 23 - (areaH - 23));
            targetScrollY = Mth.clamp(targetScrollY, 0, maxS);
            scrollY += (targetScrollY - scrollY) * 0.35;
            for (int i = 0; i < customMacros.size(); i++) {
                int my = (int) (areaY + 24 + i * 23 - scrollY);
                boolean ed = (editingMacroIdx == i);
                g.fill(areaX + 4, my, areaX + areaW - 86, my + 19, ed ? 0xDD1D2432 : 0xAA181C24);
                if (ed) g.fill(areaX + 4, my + 18, areaX + areaW - 86, my + 19, theme);
                g.drawString(this.font, "#" + (i + 1) + ": " + customMacros.get(i) + (ed ? "_" : ""), areaX + 8, my + 6, 0xFFFFFFFF, false);
                g.fill(areaX + areaW - 82, my, areaX + areaW - 30, my + 19, 0xCC1E8E3E);
                g.drawCenteredString(this.font, "SEND", areaX + areaW - 56, my + 6, 0xFFFFFFFF);
                g.fill(areaX + areaW - 26, my, areaX + areaW - 4, my + 19, 0xCC9E2A2B);
                g.drawCenteredString(this.font, "X", areaX + areaW - 15, my + 6, 0xFFFFFFFF);
            }
            g.disableScissor();
        } else if (topTab == 4) {
            g.drawString(this.font, "SKINS WARDROBE  •  Equipped: " + activeSkinName, areaX + 4, areaY + 4, 0xFFFFFFFF, true);
            g.enableScissor(areaX, areaY + 18, areaX + areaW, areaY + areaH);
            File[] skins = new File(Minecraft.getInstance().gameDirectory, "solstice/skins").listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
            int y = (int) (areaY + 20 - scrollY);
            g.fill(areaX + 4, y, areaX + areaW - 4, y + 20, activeSkinTexture == null ? 0xCC1E8E3E : 0xAA181C24);
            g.drawString(this.font, "Default Steve / Alex Skin", areaX + 10, y + 6, 0xFFFFFFFF, false);
            y += 24;
            if (skins != null) for (File sk : skins) {
                boolean eq = sk.getName().equals(activeSkinName);
                g.fill(areaX + 4, y, areaX + areaW - 4, y + 20, eq ? 0xCC1E8E3E : 0xAA181C24);
                g.drawString(this.font, sk.getName().replace(".png", "").replace("_", " "), areaX + 10, y + 6, 0xFFFFFFFF, false);
                g.drawString(this.font, eq ? "EQUIPPED" : "EQUIP", areaX + areaW - 56, y + 6, 0xFFCCCCCC, false);
                y += 24;
            }
            g.disableScissor();
        } else {
            g.drawString(this.font, "CAPES WARDROBE  •  Equipped: " + activeCapeName, areaX + 4, areaY + 4, 0xFFFFFFFF, true);
            g.enableScissor(areaX, areaY + 18, areaX + areaW, areaY + areaH);
            File[] capes = new File(Minecraft.getInstance().gameDirectory, "solstice/capes").listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
            int y = (int) (areaY + 20 - scrollY);
            g.fill(areaX + 4, y, areaX + areaW - 4, y + 20, activeCapeTexture == null ? 0xCC1E8E3E : 0xAA181C24);
            g.drawString(this.font, "No Cape (Unequip)", areaX + 10, y + 6, 0xFFFFFFFF, false);
            y += 24;
            if (capes != null) for (File cpFile : capes) {
                boolean eq = cpFile.getName().equals(activeCapeName);
                g.fill(areaX + 4, y, areaX + areaW - 4, y + 20, eq ? 0xCC1E8E3E : 0xAA181C24);
                g.drawString(this.font, cpFile.getName().replace(".png", "").replace("_", " "), areaX + 10, y + 6, 0xFFFFFFFF, false);
                g.drawString(this.font, eq ? "EQUIPPED" : "EQUIP", areaX + areaW - 56, y + 6, 0xFFCCCCCC, false);
                y += 24;
            }
            g.disableScissor();
        }

        g.drawCenteredString(this.font, "Animations: " + (guiAnimations ? "ON" : "OFF") + " (" + String.format("%.2f", guiAnimSpeed) + ")  •  Tap to toggle / Right-Click smoothness", px + pw / 2, py + ph - 22, 0xFFCCCCCC);
        g.drawCenteredString(this.font, "Solstice Client v8.0  •  Profile: " + SolsticeConfig.activeProfile + "  •  Made by rajwaterx", px + pw / 2, py + ph - 11, 0xFFAAAAAA);

        // Big Translucent OPTIONS Modal with Real Draggable Slider Bars!
        if (openOptionsCard != null) {
            g.fill(px, py, px + pw, py + ph, 0xBB000000);
            int mw = Math.min(350, pw - 20), mh = 44 + activeSubSettings.size() * 28;
            int mx = (this.width - mw) / 2, my = (this.height - mh) / 2;
            g.fill(mx, my, mx + mw, my + mh, 0xE6141820);
            g.fill(mx, my, mx + mw, my + 2, theme);
            g.drawString(this.font, openOptionsCard.name + "  —  " + openOptionsCard.desc, mx + 10, my + 9, 0xFFFFFFFF, true);
            g.fill(mx + mw - 22, my + 5, mx + mw - 6, my + 21, 0xCC9E2A2B);
            g.drawCenteredString(this.font, "X", mx + mw - 14, my + 9, 0xFFFFFFFF);

            int sy = my + 28;
            for (SubSetting ss : activeSubSettings) {
                g.fill(mx + 10, sy, mx + mw - 10, sy + 23, 0xAA1E232E);
                g.drawString(this.font, ss.label, mx + 16, sy + 8, 0xFFFFFFFF, false);
                if (ss.type == 0) {
                    boolean val = ss.bGet.getAsBoolean();
                    g.fill(mx + mw - 52, sy + 3, mx + mw - 14, sy + 20, val ? 0xCC1E8E3E : 0xCC9E2A2B);
                    g.drawCenteredString(this.font, val ? "ON" : "OFF", mx + mw - 33, sy + 8, 0xFFFFFFFF);
                } else if (ss.type == 1) {
                    String vt = ss.valText.get();
                    int vw = this.font.width(vt) + 16;
                    g.fill(mx + mw - 14 - vw, sy + 3, mx + mw - 14, sy + 20, 0xCC2B3240);
                    g.drawCenteredString(this.font, vt, mx + mw - 14 - vw / 2, sy + 8, 0xFFFFFFFF);
                } else {
                    int barW = 104, barX = mx + mw - 14 - barW, barY = sy + 5, barH = 13;
                    float pct = Mth.clamp((ss.fGet.get() - ss.min) / (ss.max - ss.min), 0.0f, 1.0f);
                    g.fill(barX, barY, barX + barW, barY + barH, 0xFF12161F);
                    g.fill(barX, barY, barX + (int) (barW * pct), barY + barH, theme);
                    g.drawCenteredString(this.font, ss.valText.get(), barX + barW / 2, barY + 3, theme == 0xFFFFFFFF && pct > 0.5f ? 0xFF111111 : 0xFFFFFFFF);
                }
                sy += 28;
            }
        }
        super.render(g, mouseX, mouseY, delta);
    }
    private void updateSliderAt(SubSetting ss, double mx, int ox, int mw) {
        int barW = 104, barX = ox + mw - 14 - barW;
        float pct = Mth.clamp((float) ((mx - barX) / barW), 0.0f, 1.0f);
        ss.fSet.accept(ss.min + pct * (ss.max - ss.min));
    }

    @Override public boolean mouseScrolled(double mx, double my, double h, double v) { if (openOptionsCard == null) targetScrollY -= v * 28.0; return true; }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean dbl) {
        if (super.mouseClicked(event, dbl)) return true;
        double mx = event.x(), my = event.y();
        int btn = event.button();
        int pw = this.width - 56, ph = this.height - 32, px = 28, py = 16;

        if (openOptionsCard != null) {
            int mw = Math.min(350, pw - 20), mh = 44 + activeSubSettings.size() * 28;
            int ox = (this.width - mw) / 2, oy = (this.height - mh) / 2;
            if (mx >= ox + mw - 24 && mx <= ox + mw - 4 && my >= oy + 4 && my <= oy + 22) { openOptionsCard = null; draggingSlider = null; SolsticeConfig.save(); playUiClick(false); return true; }
            int sy = oy + 28;
            for (SubSetting ss : activeSubSettings) {
                if (mx >= ox + 10 && mx <= ox + mw - 10 && my >= sy && my <= sy + 23) {
                    if (ss.type == 0) { boolean nv = !ss.bGet.getAsBoolean(); ss.bSet.accept(nv); playUiClick(nv); }
                    else if (ss.type == 1) { if (btn == 1) ss.onPrev.run(); else ss.onNext.run(); playUiClick(true); }
                    else { draggingSlider = ss; updateSliderAt(ss, mx, ox, mw); playUiClick(true); }
                    SolsticeConfig.save(); return true;
                }
                sy += 28;
            }
            if (mx < ox || mx > ox + mw || my < oy || my > oy + mh) { openOptionsCard = null; draggingSlider = null; SolsticeConfig.save(); }
            return true;
        }

        if (my >= py + ph - 25 && my <= py + ph - 13) {
            if (btn == 1) guiAnimSpeed = guiAnimSpeed >= 0.55f ? 0.10f : guiAnimSpeed + 0.10f;
            else guiAnimations = !guiAnimations;
            SolsticeConfig.save(); playUiClick(guiAnimations); return true;
        }

        if (mx >= px + pw - 22 && mx <= px + pw - 6 && my >= py + 5 && my <= py + 21) { this.onClose(); return true; }
        int tabW = Math.max(46, (pw - 118) / 6);
        for (int i = 0; i < 6; i++) {
            int tx = px + 78 + i * (tabW + 2);
            if (mx >= tx && mx <= tx + tabW && my >= py + 5 && my <= py + 21) { topTab = i; typingSearch = false; editingMacroIdx = -1; scrollY = targetScrollY = 0; this.init(); playUiClick(true); return true; }
        }

        int sideW = 86;
        String[] profs = {"Default", "UHC", "Crystal PvP", "BedWars"};
        for (int i = 0; i < profs.length; i++) {
            int py2 = py + 47 + i * 20;
            if (mx >= px + 6 && mx <= px + sideW - 6 && my >= py2 && my <= py2 + 17) {
                SolsticeConfig.switchProfile(profs[i]); rebuildCards(); playUiClick(true); return true;
            }
        }

        int hudBtnY = py + ph - 26;
        if (mx >= px + 6 && mx <= px + sideW - 6 && my >= hudBtnY && my <= hudBtnY + 20) {
            playUiClick(true); Minecraft.getInstance().setScreen(new HudLayoutEditor(this)); return true;
        }

        int areaX = px + sideW + 10, areaY = py + 32, areaW = pw - sideW - 20, areaH = ph - 58;
        if (mx >= areaX && mx <= areaX + areaW && my >= areaY && my <= areaY + areaH) {
            draggingScroll = true; lastDragY = my;
            if (topTab == 0) {
                if (my >= areaY && my <= areaY + 16) {
                    int cGap = 4, cwPill = (areaW - cGap * 5) / 6;
                    for (int i = 0; i < 6; i++) {
                        int cxp = areaX + i * (cwPill + cGap);
                        if (mx >= cxp && mx <= cxp + cwPill) { catFilter = i; scrollY = targetScrollY = 0; playUiClick(true); return true; }
                    }
                }
                if (my >= areaY + 19 && my <= areaY + 35) {
                    if (mx >= areaX + areaW - 50) { searchQuery = ""; if (searchBox != null) searchBox.setValue(""); }
                    else typingSearch = !typingSearch;
                    playUiClick(true); return true;
                }
                typingSearch = false;
                int gridY = areaY + 39;
                List<ModCard> list = filteredCards();
                int cols = 3, gap = 13, cw = (areaW - gap * (cols - 1)) / cols, ch = 76;
                for (int i = 0; i < list.size(); i++) {
                    ModCard c = list.get(i);
                    int cx = areaX + (i % cols) * (cw + gap);
                    int cy = (int) (gridY + (i / cols) * (ch + gap) - scrollY);
                    if (mx >= cx && mx <= cx + cw && my >= cy && my <= cy + ch) {
                        if (btn == 1 || (my >= cy + 31 && my <= cy + 46 && (c.keyId == null || mx <= cx + cw - 34))) {
                            openOptionsCard = c; c.buildOptions.run(); playUiClick(true); return true;
                        }
                        if (c.keyId != null && my >= cy + 31 && my <= cy + 46 && mx >= cx + cw - 32) {
                            waitingForKey = c.keyId; playUiClick(true); return true;
                        }
                        if (my >= cy + 50 && my <= cy + 66) {
                            boolean nv = !c.enabled.getAsBoolean(); c.setEnabled.accept(nv); c.clickPop = 1.0f; SolsticeConfig.save(); playUiClick(nv); return true;
                        }
                    }
                }
            } else if (topTab == 1) {
                for (int i = 0; i < PALETTE.length; i++) {
                    int bx = areaX + 4 + (i % 3) * 108, by = areaY + 22 + (i / 3) * 26;
                    if (mx >= bx && mx <= bx + 102 && my >= by && my <= by + 21) { guiAccentColor = PALETTE[i]; logoColor = PALETTE[i]; guiRgbMode = false; logoRgb = false; SolsticeConfig.save(); playUiClick(true); return true; }
                }
                if (my >= areaY + 78 && my <= areaY + 99) {
                    if (mx <= areaX + 160) { guiRgbMode = !guiRgbMode; logoRgb = guiRgbMode; playUiClick(guiRgbMode); }
                    else { guiClickSounds = !guiClickSounds; playUiClick(guiClickSounds); }
                    SolsticeConfig.save(); return true;
                }
                if (my >= areaY + 106 && my <= areaY + 127) {
                    if (mx <= areaX + 160) { guiOpacity = guiOpacity >= 245 ? 140 : guiOpacity + 25; playUiClick(true); }
                    else { guiDarkBackdrop = !guiDarkBackdrop; playUiClick(guiDarkBackdrop); }
                    SolsticeConfig.save(); return true;
                }
            } else if (topTab == 2) {
                if (my >= areaY + 4 && my <= areaY + 25) {
                    if (mx <= areaX + 175 && Minecraft.getInstance().player != null) {
                        var p = Minecraft.getInstance().player.blockPosition();
                        waypoints.add(new Waypoint("WP #" + (waypoints.size() + 1), p.getX(), p.getY(), p.getZ(), getThemeColor()));
                        playUiClick(true);
                    } else if (mx >= areaX + 183) { waypoints.clear(); playUiClick(false); }
                    return true;
                }
                if (my >= areaY + 30 && my <= areaY + 48) {
                    if (mx <= areaX + 160) { deathWaypointEnabled = !deathWaypointEnabled; playUiClick(deathWaypointEnabled); }
                    else { waypointDistanceColors = !waypointDistanceColors; playUiClick(waypointDistanceColors); }
                    SolsticeConfig.save(); return true;
                }
            } else if (topTab == 3) {
                if (my >= areaY + 2 && my <= areaY + 19) {
                    if (mx <= areaX + 104) { customMacros.add("Macro #" + (customMacros.size() + 1)); editingMacroIdx = customMacros.size() - 1; this.init(); playUiClick(true); }
                    else if (mx <= areaX + 224) { macroRepeatActive = !macroRepeatActive; playUiClick(macroRepeatActive); }
                    else { macroIntervalSec = macroIntervalSec >= 10.0f ? 1.5f : macroIntervalSec + 0.5f; playUiClick(true); }
                    return true;
                }
                for (int i = 0; i < customMacros.size(); i++) {
                    int my2 = (int) (areaY + 24 + i * 23 - scrollY);
                    if (my >= my2 && my <= my2 + 19) {
                        if (mx >= areaX + areaW - 26 && customMacros.size() > 1) { customMacros.remove(i); editingMacroIdx = -1; playUiClick(false); return true; }
                        if (mx >= areaX + areaW - 82) { activeMacroSlot = i; sendChatMacro(customMacros.get(i)); playUiClick(true); this.onClose(); return true; }
                        editingMacroIdx = i; activeMacroSlot = i; this.init(); playUiClick(true); return true;
                    }
                }
                editingMacroIdx = -1;
            } else if (topTab == 4) {
                File[] skins = new File(Minecraft.getInstance().gameDirectory, "solstice/skins").listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
                int y = (int) (areaY + 20 - scrollY);
                if (my >= y && my <= y + 20) { activeSkinTexture = null; activeSkinName = "Default"; playUiClick(false); return true; }
                y += 24;
                if (skins != null) for (File sk : skins) {
                    if (my >= y && my <= y + 20) { loadCustomPng(sk, false); playUiClick(true); return true; }
                    y += 24;
                }
            } else {
                File[] capes = new File(Minecraft.getInstance().gameDirectory, "solstice/capes").listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
                int y = (int) (areaY + 20 - scrollY);
                if (my >= y && my <= y + 20) { activeCapeTexture = null; activeCapeName = "None"; playUiClick(false); return true; }
                y += 24;
                if (capes != null) for (File cpFile : capes) {
                    if (my >= y && my <= y + 20) { loadCustomPng(cpFile, true); playUiClick(true); return true; }
                    y += 24;
                }
            }
        }

        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (draggingSlider != null && openOptionsCard != null) {
            int pw = this.width - 24, mw = Math.min(350, pw - 20), ox = (this.width - mw) / 2;
            updateSliderAt(draggingSlider, e.x(), ox, mw);
            return true;
        }
        if (draggingScroll && openOptionsCard == null) { targetScrollY -= (e.y() - lastDragY); lastDragY = e.y(); return true; }
        return super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (draggingSlider != null) { draggingSlider = null; SolsticeConfig.save(); }
        draggingScroll = false; return super.mouseReleased(e);
    }

    private String appendChar(String base, KeyEvent e) {
        if (e.key() == GLFW.GLFW_KEY_BACKSPACE) return base.isEmpty() ? "" : base.substring(0, base.length() - 1);
        if (e.key() == GLFW.GLFW_KEY_SPACE) return base + " ";
        if (e.key() == GLFW.GLFW_KEY_SLASH) return base + "/";
        if (e.key() == GLFW.GLFW_KEY_PERIOD) return base + ".";
        if ((e.key() == GLFW.GLFW_KEY_1 && e.hasShiftDown())) return base + "!";
        String kn = GLFW.glfwGetKeyName(e.key(), 0);
        if (kn != null && kn.length() == 1) return base + (e.hasShiftDown() ? kn.toUpperCase() : kn);
        return base;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (waitingForKey != null) {
            int code = (e.key() == GLFW.GLFW_KEY_ESCAPE) ? -1 : e.key();
            for (ModCard c : cards) if (waitingForKey.equals(c.keyId) && c.keySet != null) { c.keySet.accept(code); break; }
            waitingForKey = null; SolsticeConfig.save(); return true;
        }
        if (typingSearch) {
            if (e.key() == GLFW.GLFW_KEY_ESCAPE || e.key() == GLFW.GLFW_KEY_ENTER) { typingSearch = false; return true; }
            searchQuery = appendChar(searchQuery, e); return true;
        }
        if (editingMacroIdx >= 0 && editingMacroIdx < customMacros.size()) {
            if (e.key() == GLFW.GLFW_KEY_ESCAPE || e.key() == GLFW.GLFW_KEY_ENTER) { editingMacroIdx = -1; SolsticeConfig.save(); return true; }
            customMacros.set(editingMacroIdx, appendChar(customMacros.get(editingMacroIdx), e));
            return true;
        }
        return super.keyPressed(e);
    }

    @Override public boolean isPauseScreen() { return false; }

    // 21-Item Individual HUD Drag Editor with 1-Tap RESET ALL Button
    public static class HudLayoutEditor extends Screen {
        private final Screen parent;
        private int dragId = -1, offX, offY;
        public HudLayoutEditor(Screen parent) { super(Component.literal("HUD Layout Editor")); this.parent = parent; }

        @Override
        public void render(GuiGraphics g, int mx, int my, float delta) {
            g.fill(0, 0, this.width, this.height, 0x66000000);
            int sw = this.width, sh = this.height, theme = getThemeColor();
            int ax = armorX < 0 ? (sw / 2 + 10) : armorX, ay = armorY < 0 ? (sh - 56) : armorY;
            int kx = keystrokesX < 0 ? (sw - 70) : keystrokesX, ky = keystrokesY;
            int mapX = minimapX < 0 ? (sw - minimapSize - 6) : minimapX, mapY = minimapY;
            int ix = itemCountX < 0 ? (sw - 96) : itemCountX;
            int tx = targetX < 0 ? (sw / 2 + 12) : targetX, ty = targetY < 0 ? (sh / 2 + 12) : targetY;
            int cx = compassX < 0 ? (sw / 2 - 55) : compassX;
            int ox = offhandX < 0 ? (sw / 2 - 28) : offhandX, oy = offhandY < 0 ? (sh / 2 - 8) : offhandY;
            int hx = healthX < 0 ? (sw / 2 - 22) : healthX, hy = healthY < 0 ? (sh / 2 - 18) : healthY;
            int sx = satX < 0 ? (sw / 2 + 32) : satX, sy = satY < 0 ? (sh - 50) : satY;

            drawBox(g, logoX, logoY, 85, 13, "LOGO", theme);
            drawBox(g, cx, compassY, 110, 13, "COMPASS", theme);
            drawBox(g, fpsX, fpsY, 55, 11, "FPS", theme);
            drawBox(g, cpsX, cpsY, 65, 11, "CPS", theme);
            drawBox(g, coordsX, coordsY, 85, 11, "XYZ", theme);
            drawBox(g, ipX, ipY, 85, 11, "SERVER IP", theme);
            drawBox(g, dayX, dayY, 55, 11, "DAY", theme);
            drawBox(g, clockX, clockY, 68, 11, "IST CLOCK", theme);
            drawBox(g, playX, playY, 68, 11, "PLAYTIME", theme);
            drawBox(g, reachX, reachY, 68, 11, "REACH", theme);
            drawBox(g, comboX, comboY, 68, 11, "COMBO", theme);
            drawBox(g, totemX, totemY, 68, 11, "TOTEMS", theme);
            drawBox(g, potionX, potionY, 80, 28, "POTIONS", theme);
            drawBox(g, kx, ky, 64, 66, "KEYSTROKES", theme);
            drawBox(g, mapX, mapY, minimapSize, minimapSize, "MINIMAP", theme);
            drawBox(g, ix, itemCountY, 90, 18, "ITEMS", theme);
            drawBox(g, tx, ty, 102, 24, "TARGET HUD", theme);
            drawBox(g, ax, ay - 10, 80, 28, "ARMOR HUD", theme);
            drawBox(g, ox, oy, 18, 18, "OFF", theme);
            drawBox(g, hx, hy, 54, 11, "20/20 HP", theme);
            drawBox(g, sx, sy, 58, 11, "SAT 5/20", theme);

            g.fill(sw / 2 - 95, sh / 2 - 10, sw / 2 - 5, sh / 2 + 10, 0xCC1E8E3E);
            g.drawCenteredString(this.font, "SAVE & DONE", sw / 2 - 50, sh / 2 - 4, 0xFFFFFFFF);
            g.fill(sw / 2 + 5, sh / 2 - 10, sw / 2 + 95, sh / 2 + 10, 0xCC9E2A2B);
            g.drawCenteredString(this.font, "RESET ALL", sw / 2 + 50, sh / 2 - 4, 0xFFFFFFFF);
            g.drawCenteredString(this.font, "Drag any of the 21 HUD widgets", sw / 2, sh / 2 - 22, 0xFFFFFFFF);
            super.render(g, mx, my, delta);
        }

        private void drawBox(GuiGraphics g, int x, int y, int w, int h, String name, int col) {
            g.fill(x, y, x + w, y + h, 0x7715181E);
            g.fill(x, y, x + w, y + 1, col); g.fill(x, y + h - 1, x + w, y + h, col);
            g.drawCenteredString(this.font, name, x + w / 2, y + h / 2 - 4, 0xFFFFFFFF);
        }

        private boolean hit(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx <= x + w && my >= y && my <= y + h; }

        @Override
        public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
            int mx = (int) e.x(), my = (int) e.y(), sw = this.width, sh = this.height;
            if (hit(mx, my, sw / 2 - 95, sh / 2 - 10, 90, 20)) { SolsticeConfig.save(); Minecraft.getInstance().setScreen(parent); return true; }
            if (hit(mx, my, sw / 2 + 5, sh / 2 - 10, 90, 20)) { resetAllHudPositions(); playUiClick(false); return true; }
            int ax = armorX < 0 ? (sw / 2 + 10) : armorX, ay = armorY < 0 ? (sh - 56) : armorY;
            int kx = keystrokesX < 0 ? (sw - 70) : keystrokesX, ky = keystrokesY;
            int mapX = minimapX < 0 ? (sw - minimapSize - 6) : minimapX, mapY = minimapY;
            int ix = itemCountX < 0 ? (sw - 96) : itemCountX;
            int tx = targetX < 0 ? (sw / 2 + 12) : targetX, ty = targetY < 0 ? (sh / 2 + 12) : targetY;
            int cx = compassX < 0 ? (sw / 2 - 55) : compassX;
            int ox = offhandX < 0 ? (sw / 2 - 28) : offhandX, oy = offhandY < 0 ? (sh / 2 - 8) : offhandY;
            int hx = healthX < 0 ? (sw / 2 - 22) : healthX, hy = healthY < 0 ? (sh / 2 - 18) : healthY;
            int sx = satX < 0 ? (sw / 2 + 32) : satX, sy = satY < 0 ? (sh - 50) : satY;

            if (hit(mx, my, logoX, logoY, 85, 13)) { dragId = 0; offX = mx - logoX; offY = my - logoY; }
            else if (hit(mx, my, fpsX, fpsY, 55, 11)) { dragId = 1; offX = mx - fpsX; offY = my - fpsY; }
            else if (hit(mx, my, cpsX, cpsY, 65, 11)) { dragId = 2; offX = mx - cpsX; offY = my - cpsY; }
            else if (hit(mx, my, coordsX, coordsY, 85, 11)) { dragId = 3; offX = mx - coordsX; offY = my - coordsY; }
            else if (hit(mx, my, dayX, dayY, 55, 11)) { dragId = 4; offX = mx - dayX; offY = my - dayY; }
            else if (hit(mx, my, clockX, clockY, 68, 11)) { dragId = 5; offX = mx - clockX; offY = my - clockY; }
            else if (hit(mx, my, playX, playY, 68, 11)) { dragId = 6; offX = mx - playX; offY = my - playY; }
            else if (hit(mx, my, reachX, reachY, 68, 11)) { dragId = 7; offX = mx - reachX; offY = my - reachY; }
            else if (hit(mx, my, comboX, comboY, 68, 11)) { dragId = 8; offX = mx - comboX; offY = my - comboY; }
            else if (hit(mx, my, totemX, totemY, 68, 11)) { dragId = 9; offX = mx - totemX; offY = my - totemY; }
            else if (hit(mx, my, potionX, potionY, 80, 28)) { dragId = 10; offX = mx - potionX; offY = my - potionY; }
            else if (hit(mx, my, kx, ky, 64, 66)) { dragId = 11; offX = mx - kx; offY = my - ky; }
            else if (hit(mx, my, mapX, mapY, minimapSize, minimapSize)) { dragId = 12; offX = mx - mapX; offY = my - mapY; }
            else if (hit(mx, my, ix, itemCountY, 90, 18)) { dragId = 13; offX = mx - ix; offY = my - itemCountY; }
            else if (hit(mx, my, tx, ty, 102, 24)) { dragId = 14; offX = mx - tx; offY = my - ty; }
            else if (hit(mx, my, ax, ay - 10, 80, 28)) { dragId = 15; offX = mx - ax; offY = my - ay; }
            else if (hit(mx, my, ipX, ipY, 85, 11)) { dragId = 16; offX = mx - ipX; offY = my - ipY; }
            else if (hit(mx, my, cx, compassY, 110, 13)) { dragId = 17; offX = mx - cx; offY = my - compassY; }
            else if (hit(mx, my, ox, oy, 18, 18)) { dragId = 18; offX = mx - ox; offY = my - oy; }
            else if (hit(mx, my, hx, hy, 54, 11)) { dragId = 19; offX = mx - hx; offY = my - hy; }
            else if (hit(mx, my, sx, sy, 58, 11)) { dragId = 20; offX = mx - sx; offY = my - sy; }
            return true;
        }

        @Override
        public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
            int mx = (int) e.x(), my = (int) e.y();
            switch (dragId) {
                case 0 -> { logoX = mx - offX; logoY = my - offY; }
                case 1 -> { fpsX = mx - offX; fpsY = my - offY; }
                case 2 -> { cpsX = mx - offX; cpsY = my - offY; }
                case 3 -> { coordsX = mx - offX; coordsY = my - offY; }
                case 4 -> { dayX = mx - offX; dayY = my - offY; }
                case 5 -> { clockX = mx - offX; clockY = my - offY; }
                case 6 -> { playX = mx - offX; playY = my - offY; }
                case 7 -> { reachX = mx - offX; reachY = my - offY; }
                case 8 -> { comboX = mx - offX; comboY = my - offY; }
                case 9 -> { totemX = mx - offX; totemY = my - offY; }
                case 10 -> { potionX = mx - offX; potionY = my - offY; }
                case 11 -> { keystrokesX = mx - offX; keystrokesY = my - offY; }
                case 12 -> { minimapX = mx - offX; minimapY = my - offY; }
                case 13 -> { itemCountX = mx - offX; itemCountY = my - offY; }
                case 14 -> { targetX = mx - offX; targetY = my - offY; }
                case 15 -> { armorX = mx - offX; armorY = my - offY; }
                case 16 -> { ipX = mx - offX; ipY = my - offY; }
                case 17 -> { compassX = mx - offX; compassY = my - offY; }
                case 18 -> { offhandX = mx - offX; offhandY = my - offY; }
                case 19 -> { healthX = mx - offX; healthY = my - offY; }
                case 20 -> { satX = mx - offX; satY = my - offY; }
            }
            return true;
        }

        @Override public boolean mouseReleased(MouseButtonEvent e) { dragId = -1; return true; }
    }
}
