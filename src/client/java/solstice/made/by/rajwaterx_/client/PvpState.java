package solstice.made.by.rajwaterx_.client;

public class PvpState {
    // SWORD PVP MODULES (8 Modules)
    public static boolean swordBetterHitReg = false, swordHitRegStats = false;
    public static int swordHitWindowMs = 50;
    public static boolean swordBetterSwings = false;
    public static float swordSwingSpeed = 1.0f;
    public static boolean swordShieldStun = false;
    public static boolean swordCritTracker = false;
    public static boolean swordSprintResetCue = false;
    public static boolean swordStrafeHud = false;
    public static boolean swordSweepColor = false;
    public static int swordSweepTint = 0x4400A8FF;
    public static boolean swordHitboxLine = false;

    // Live Sword Metrics
    public static int totalSwings = 0, registeredHits = 0, critHits = 0, maxCombo = 0;
    public static long lastSwingMs = 0L, lastHitConfirmMs = 0L, shieldStunEndMs = 0L;

    // MACE PVP MODULES (8 Modules)
    public static boolean maceSmashHud = false, maceCritChime = false;
    public static float maceAlertHeight = 2.0f;
    public static boolean maceWindChargeHud = false;
    public static boolean maceVelocityPill = false;
    public static boolean maceAirtimeCounter = false;
    public static boolean maceBreachEstimator = false;
    public static boolean maceLandingFlash = false;
    public static boolean maceElytraSwapCue = false;

    // Live Mace Metrics
    public static double peakFallY = -9999.0;
    public static boolean maceThresholdPlayed = false;
    public static long airStartMs = 0L;

    // CRYSTAL & ANCHOR PVP MODULES (8 Modules)
    public static boolean cpvpSupplyBar = false;
    public static boolean cpvpPearlTimer = false;
    public static boolean cpvpAnchorChargeHud = false;
    public static boolean cpvpTotemPopCounter = false;
    public static boolean cpvpSafeRadiusHud = false;
    public static boolean cpvpLowHpWarning = false;
    public static boolean cpvpConsumableTimer = false;
    public static boolean cpvpCleanExplosions = false;

    // Live CPvP Metrics
    public static int sessionTotemPops = 0;
}
