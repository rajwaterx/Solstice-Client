package solstice.made.by.rajwaterx_.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import static solstice.made.by.rajwaterx_.client.PvpState.*;

public class CpvpManager {
    public static void renderHud(GuiGraphics g, Minecraft mc, int sw, int sh) {
        if (mc.player == null) return;

        // 1. CPvP Supply Counter Bar (End Crystals, Obsidian, Respawn Anchors & Glowstone)
        if (cpvpSupplyBar) {
            int crys = 0, obsi = 0, anch = 0, glow = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack st = mc.player.getInventory().getItem(i);
                if (st.is(Items.END_CRYSTAL)) crys += st.getCount();
                else if (st.is(Items.OBSIDIAN)) obsi += st.getCount();
                else if (st.is(Items.RESPAWN_ANCHOR)) anch += st.getCount();
                else if (st.is(Items.GLOWSTONE)) glow += st.getCount();
            }
            if (crys > 0 || anch > 0) {
                drawPill(g, mc, 6, sh - 26, 0xFFE1BEE7, "Crys:" + crys + " Obsi:" + obsi + " Anch:" + anch + " Glow:" + glow);
            }
        }

        // 2. Ender Pearl Cooldown Timer
        if (cpvpPearlTimer) {
            float pCd = mc.player.getCooldowns().getCooldownPercent(new ItemStack(Items.ENDER_PEARL), 0.0f);
            if (pCd > 0.0f) {
                drawPill(g, mc, sw / 2 - 34, sh / 2 - 32, 0xFF55FFFF, String.format("Pearl: %.1fs", pCd));
            }
        }

        // 3. Chorus Fruit & Consumable Cooldown Timer
        if (cpvpConsumableTimer) {
            float cCd = mc.player.getCooldowns().getCooldownPercent(new ItemStack(Items.CHORUS_FRUIT), 0.0f);
            if (cCd > 0.0f) {
                drawPill(g, mc, sw / 2 - 38, sh / 2 - 44, 0xFFCE93D8, String.format("Chorus: %.1fs", cCd));
            }
        }

        // 4. Respawn Anchor Charge Visual Helper (0/4 to 4/4)
        if (cpvpAnchorChargeHud && mc.hitResult instanceof BlockHitResult bhr && mc.level != null) {
            BlockState bs = mc.level.getBlockState(bhr.getBlockPos());
            if (bs.is(Blocks.RESPAWN_ANCHOR)) {
                int chg = bs.getValue(RespawnAnchorBlock.CHARGE);
                drawPill(g, mc, sw / 2 - 38, sh / 2 - 32, chg > 0 ? 0xFF00E676 : 0xFFFFD600, "Anchor Charge: " + chg + "/4");
            }
        }

        // 5. Crystal Blast Safe-Distance Warning (6.0m Lethal Range Check)
        if (cpvpSafeRadiusHud && mc.level != null) {
            double closest = 999.0;
            for (net.minecraft.world.entity.Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof EndCrystal) {
                    double d = Math.sqrt(e.distanceToSqr(mc.player));
                    if (d < closest) closest = d;
                }
            }
            if (closest <= 7.0) {
                boolean safe = closest > 5.5;
                drawPill(g, mc, sw / 2 - 40, sh / 2 + 36, safe ? 0xFF00E676 : 0xFFFF3B5C, String.format("Crystal: %.1fm (%s)", closest, safe ? "SAFE" : "DANGER"));
            }
        }

        // 6. Totem Pop Session Counter
        if (cpvpTotemPopCounter && sessionTotemPops > 0) {
            drawPill(g, mc, 6, sh - 68, 0xFFFFD600, "Totem Pops: " + sessionTotemPops);
        }

        // 7. Low-HP Totem Warning Edge Pulse
        if (cpvpLowHpWarning && mc.player.getHealth() <= 8.0f) {
            g.fill(0, 0, sw, 6, 0x66FF1744);
            g.fill(0, sh - 6, sw, sh, 0x66FF1744);
        }
    }

    private static void drawPill(GuiGraphics g, Minecraft mc, int x, int y, int col, String txt) {
        int w = mc.font.width(txt) + 8;
        g.fill(x, y, x + w, y + 11, 0x770B0E14);
        g.drawString(mc.font, txt, x + 4, y + 2, col, true);
    }
}
