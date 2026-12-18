package solstice.made.by.rajwaterx_.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import static solstice.made.by.rajwaterx_.client.PvpState.*;

public class MacePvpManager {
    private static int landingFlashTicks = 0;

    public static void tick(Minecraft mc) {
        if (mc.player == null) return;
        if (landingFlashTicks > 0) landingFlashTicks--;

        if (mc.player.onGround()) {
            double fallen = peakFallY - mc.player.getY();
            if (maceLandingFlash && fallen >= maceAlertHeight && mc.player.getMainHandItem().is(Items.MACE)) {
                landingFlashTicks = 6;
            }
            peakFallY = mc.player.getY();
            maceThresholdPlayed = false;
            airStartMs = 0L;
        } else {
            if (airStartMs == 0L) airStartMs = System.currentTimeMillis();
            if (mc.player.getY() > peakFallY) peakFallY = mc.player.getY();
            double fallDist = Math.max(0.0, peakFallY - mc.player.getY());
            if (maceCritChime && fallDist >= maceAlertHeight && !maceThresholdPlayed && mc.player.getMainHandItem().is(Items.MACE)) {
                mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, SolsticeClientClient.alertVolume, 1.85f);
                maceThresholdPlayed = true;
            }
        }
    }

    public static void renderHud(GuiGraphics g, Minecraft mc, int sw, int sh) {
        if (mc.player == null) return;
        double fallDist = mc.player.onGround() ? 0.0 : Math.max(0.0, peakFallY - mc.player.getY());
        boolean holdingMace = mc.player.getMainHandItem().is(Items.MACE);

        // 1. Mace Smash Height & Damage Calculator HUD
        if (maceSmashHud && (holdingMace || fallDist > 1.5)) {
            double estDmg = fallDist <= 1.5 ? 6.0 : (6.0 + Math.min(3.0, fallDist - 1.5) * 4.0 + Math.max(0.0, Math.min(5.0, fallDist - 4.5)) * 2.0 + Math.max(0.0, fallDist - 9.5));
            String mTxt = String.format("Mace: %.1fm | %.1f DMG", fallDist, estDmg);
            int col = fallDist >= maceAlertHeight ? 0xFF00E676 : 0xFFFFFFFF;
            drawPill(g, mc, sw / 2 - 48, sh / 2 + 24, col, mTxt);
        }

        // 2. Wind Charge Stack & Cooldown HUD
        if (maceWindChargeHud) {
            int wc = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack st = mc.player.getInventory().getItem(i);
                if (st.is(Items.WIND_CHARGE)) wc += st.getCount();
            }
            if (wc > 0 || holdingMace) {
                float wCd = mc.player.getCooldowns().getCooldownPercent(new ItemStack(Items.WIND_CHARGE), 0.0f);
                String wTxt = wCd > 0.0f ? String.format("Wind: %d (%.1fs)", wc, wCd * 0.5f) : ("Wind Charges: " + wc);
                drawPill(g, mc, sw / 2 + 12, sh - 64, 0xFF88E5FF, wTxt);
            }
        }

        // 3. Vertical Fall Velocity Pill (m/s)
        if (maceVelocityPill && !mc.player.onGround() && holdingMace) {
            double vy = Math.abs(mc.player.getDeltaMovement().y) * 20.0;
            drawPill(g, mc, sw / 2 - 96, sh / 2 + 24, 0xFFFFD600, String.format("Speed: %.1f m/s", vy));
        }

        // 4. Airtime Counter
        if (maceAirtimeCounter && !mc.player.onGround() && airStartMs > 0L && holdingMace) {
            double airSec = (System.currentTimeMillis() - airStartMs) / 1000.0;
            drawPill(g, mc, sw / 2 + 54, sh / 2 + 24, 0xFFE1BEE7, String.format("Air: %.1fs", airSec));
        }

        // 5. Breach / Target Armor Toughness View
        if (maceBreachEstimator && holdingMace && mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le) {
            int arm = le.getArmorValue();
            drawPill(g, mc, sw / 2 - 36, sh / 2 - 44, 0xFFFF8A65, "Target Armor: " + arm + "/20");
        }

        // 6. Smash Landing Visual Ring
        if (landingFlashTicks > 0) {
            g.fill(sw / 2 - 35, sh / 2 + 18, sw / 2 + 35, sh / 2 + 20, 0xAA00E676);
        }
    }

    private static void drawPill(GuiGraphics g, Minecraft mc, int x, int y, int col, String txt) {
        int w = mc.font.width(txt) + 8;
        g.fill(x, y, x + w, y + 11, 0x770B0E14);
        g.drawString(mc.font, txt, x + 4, y + 2, col, true);
    }
}
