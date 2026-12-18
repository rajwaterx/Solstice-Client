package solstice.made.by.rajwaterx_.client;

public class PvpState {
    // SWORD PVP MODULES (8 Modules)
    public static boolean swordBetterHitReg = true, swordHitRegStats = true;
    public static int swordHitWindowMs = 50;
    public static boolean swordBetterSwings = true;
    public static float swordSwingSpeed = 1.0f;
    public static boolean swordShieldStun = true;
    public static boolean swordCritTracker = true;
    public static boolean swordSprintResetCue = true;
    public static boolean swordStrafeHud = false;
    public static boolean swordSweepColor = false;
    public static int swordSweepTint = 0x4400A8FF;
    public static boolean swordHitboxLine = false;

    // Live Sword Metrics
    public static int totalSwings = 0, registeredHits = 0, critHits = 0, maxCombo = 0;
    public static long lastSwingMs = 0L, lastHitConfirmMs = 0L, shieldStunEndMs = 0L;

    // MACE PVP MODULES (8 Modules)
    public static boolean maceSmashHud = true, maceCritChime = true;
    public static float maceAlertHeight = 2.0f;
    public static boolean maceWindChargeHud = true;
    public static boolean maceVelocityPill = true;
    public static boolean maceAirtimeCounter = true;
    public static boolean maceBreachEstimator = true;
    public static boolean maceLandingFlash = true;
    public static boolean maceElytraSwapCue = false;

    // Live Mace Metrics
    public static double peakFallY = -9999.0;
    public static boolean maceThresholdPlayed = false;
    public static long airStartMs = 0L;

    // CRYSTAL & ANCHOR PVP MODULES (8 Modules)
    public static boolean cpvpSupplyBar = true;
    public static boolean cpvpPearlTimer = true;
    public static boolean cpvpAnchorChargeHud = true;
    public static boolean cpvpTotemPopCounter = true;
    public static boolean cpvpSafeRadiusHud = true;
    public static boolean cpvpLowHpWarning = true;
    public static boolean cpvpConsumableTimer = true;
    public static boolean cpvpCleanExplosions = true;

    // Live CPvP Metrics
    public static int sessionTotemPops = 0;
}
