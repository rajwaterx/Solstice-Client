package solstice.made.by.rajwaterx_.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Items;
import static solstice.made.by.rajwaterx_.client.PvpState.*;

public class SwordPvpManager {
    private static boolean wasCooldownFull = true;

    public static void tick(Minecraft mc) {
        if (mc.player == null) return;
        float prog = mc.player.getAttackStrengthScale(0.5f);
        boolean fullNow = prog >= 0.99f;

        // Sprint-Reset / W-Tap Audio & Timing Cue when weapon reaches 100% charge
        if (swordSprintResetCue && fullNow && !wasCooldownFull && mc.player.isSprinting()) {
            mc.player.playSound(SoundEvents.NOTE_BLOCK_HAT.value(), 0.35f, 1.85f);
        }
        wasCooldownFull = fullNow;
    }

    public static void onSwing(long now) {
        totalSwings++;
        lastSwingMs = now;
    }

    public static void onConfirmHit(Minecraft mc, boolean isCrit) {
        registeredHits++;
        if (isCrit) critHits++;
        lastHitConfirmMs = Math.max(0L, System.currentTimeMillis() - lastSwingMs);
        if (SolsticeClientClient.comboCount > maxCombo) {
            maxCombo = SolsticeClientClient.comboCount;
        }
    }

    public static void renderHud(GuiGraphics g, Minecraft mc, int sw, int sh) {
        if (mc.player == null) return;

        // 1. BetterHitReg HUD (0-100ms Window Bar + Registration % & Latency)
        if (swordBetterHitReg) {
            float prog = mc.player.getAttackStrengthScale(0.5f);
            int msLeft = (int) ((1.0f - prog) * 500);
            int bw = 56, bx = sw / 2 - bw / 2, by = sh / 2 + 12;
            g.fill(bx, by, bx + bw, by + 4, 0x880B0E14);
            int barCol = (msLeft <= swordHitWindowMs) ? 0xFF00E676 : 0xFFFFD600;
            g.fill(bx, by, bx + (int) (bw * prog), by + 4, barCol);
            if (prog < 0.99f) {
                g.drawCenteredString(mc.font, msLeft + "ms", sw / 2, by + 6, barCol);
            }
            if (swordHitRegStats && totalSwings > 0) {
                int acc = Math.min(100, (registeredHits * 100) / totalSwings);
                drawPill(g, mc, 6, sh - 40, 0xFF00E676, "HitReg: " + acc + "% (" + lastHitConfirmMs + "ms)");
            }
        }

        // 2. Crit Rate & Max Combo Tracker Pill
        if (swordCritTracker && registeredHits > 0) {
            int critPct = Math.min(100, (critHits * 100) / registeredHits);
            drawPill(g, mc, 6, sh - 54, 0xFFFFD600, "Crit: " + critPct + "% | MaxCombo: " + maxCombo + "x");
        }

        // 3. Shield Stun & Disable Timer
        if (swordShieldStun && (mc.player.getOffhandItem().is(Items.SHIELD) || mc.player.getMainHandItem().is(Items.SHIELD))) {
            float sCd = mc.player.getCooldowns().getCooldownPercent(mc.player.getOffhandItem().is(Items.SHIELD) ? mc.player.getOffhandItem() : mc.player.getMainHandItem(), 0.0f);
            if (sCd > 0.0f) {
                drawPill(g, mc, sw / 2 - 42, sh / 2 + 24, 0xFFFF3B5C, String.format("Shield Stun: %.1fs", sCd * 5.0f));
            }
        }

        // 4. Strafe Direction Visualizer (A / D Rhythm)
        if (swordStrafeHud) {
            boolean left = mc.options.keyLeft.isDown(), right = mc.options.keyRight.isDown();
            if (left || right) {
                String st = left && right ? "◄ A + D ►" : (left ? "◄ STRAFE L" : "STRAFE R ►");
                drawPill(g, mc, sw / 2 - 30, sh / 2 - 30, 0xFF88E5FF, st);
            }
        }

        // 5. Custom Sweep Slash Tint
        if (swordSweepColor && mc.player.swinging) {
            g.fill(sw / 2 - 42, sh / 2 - 10, sw / 2 + 42, sh / 2 + 10, swordSweepTint);
        }
    }

    private static void drawPill(GuiGraphics g, Minecraft mc, int x, int y, int col, String txt) {
        int w = mc.font.width(txt) + 8;
        g.fill(x, y, x + w, y + 11, 0x770B0E14);
        g.drawString(mc.font, txt, x + 4, y + 2, col, true);
    }
}
