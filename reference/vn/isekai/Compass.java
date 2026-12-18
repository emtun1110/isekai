/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 */
package vn.isekai;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import vn.isekai.Arena;
import vn.isekai.Aurora;
import vn.isekai.ClientHud;
import vn.isekai.Gala;
import vn.isekai.HudLink;
import vn.isekai.Layout;
import vn.isekai.Painter;
import vn.isekai.Pulse;
import vn.isekai.SmartPanel;
import vn.isekai.Titan;

final class Compass {
    static int exp;
    static int goal;
    static final Arena.Route route;
    static double trail;
    static long prev;
    static final int BLUE = -8925697;
    static final int GOLD = -11653;
    static final int MINT = -7932724;
    static final int RED = -36731;
    static final int WHITE = -461057;

    Compass() {
    }

    static String detail(HudLink.Frame frame, int n, double d, double d2) {
        exp = (int)Math.max(0.0, d);
        goal = (int)Math.max(1.0, d2);
        return Layout.off[0] ? frame.boss() : "C\u1ea5p " + n + "   \u2022   EXP";
    }

    static int hp(HudLink.Frame frame) {
        return Layout.off[0] ? frame.hp() : exp;
    }

    static int max(HudLink.Frame frame) {
        return Layout.off[0] ? frame.max() : goal;
    }

    static void reset() {
        Pulse.meter.clear();
        Pulse.until = 0L;
        Pulse.flashUntil = 0L;
        Pulse.breaks = 0;
        Layout.drawn = null;
        Pulse.warning = null;
        Pulse.damage = null;
        Pulse.combo = 0;
        prev = 0L;
        Pulse.when = 0L;
        trail = 0.0;
    }

    static void vitals(SmartPanel smartPanel, int n, int n2, int n3, int n4, int n5, int n6) {
        long l = System.nanoTime();
        if (prev == 0L || l - prev > 2000000000L) {
            trail = n2;
        }
        trail = Math.max((double)n2, trail - (double)(l - prev) / 1.0E9 * (double)Math.max(1, n3) * 0.38);
        prev = l;
        if (n3 > 0) {
            int n7 = Math.round(53.0f * (float)n2 / (float)n3);
            int n8 = Math.min(53, (int)Math.round(53.0 * trail / (double)n3));
            if (n8 > n7) {
                smartPanel.box(6 + n7, n + 33, n8 - n7, 4, -15210);
            }
        }
        if (n6 > 0 && n5 >= n6) {
            smartPanel.box(65, n + 32, 53, 1, (int)(130.0 + 80.0 * Math.sin((double)l / 2.0E8)) << 24 | 0x85EDFF);
        }
    }

    static void panel(SmartPanel smartPanel, int n, int n2, int n3) {
        Aurora.frame(smartPanel, n, n2, n3);
    }

    static void arrow(SmartPanel smartPanel, int n, int n2, double d, int n3) {
        int n4;
        double d2 = Math.sin(d);
        double d3 = -Math.cos(d);
        for (n4 = -5; n4 <= 5; ++n4) {
            smartPanel.box(n + (int)Math.round((double)n4 * d2), n2 + (int)Math.round((double)n4 * d3), 2, 2, n3);
        }
        for (n4 = 0; n4 <= 4; ++n4) {
            for (int n5 : new int[]{1, -1}) {
                smartPanel.box(n + (int)Math.round((double)(5 - n4) * d2 + (double)(n5 * n4) * d3), n2 + (int)Math.round((double)(5 - n4) * d3 - (double)(n5 * n4) * d2), 2, 2, n3);
            }
        }
    }

    static void draw(ClientHud.Surface surface, int n, int n2, HudLink.Frame frame, boolean bl, int n3) {
        LivingEntity livingEntity;
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer localPlayer = minecraft.f_91074_;
        if (localPlayer == null || frame == null) {
            return;
        }
        long l = System.nanoTime();
        Pulse.Note note = Pulse.warning;
        boolean bl2 = frame.max() > 0 && frame.hp() > 0;
        Entity entity = minecraft.f_91076_;
        LivingEntity livingEntity2 = entity instanceof LivingEntity && (livingEntity = (LivingEntity)entity).m_6084_() ? livingEntity : null;
        for (int i = 0; i < 3; ++i) {
            int n4;
            int n5;
            int n6;
            if (Painter.off()[i] || i == 0 && !bl2 && livingEntity2 == null || i == 1 && (!bl2 || note == null || l >= Pulse.until) || i == 2 && (Pulse.damage == null || l - Pulse.when > 5000000000L)) continue;
            int n7 = Layout.y(i, n2);
            int n8 = Layout.x(i, n, bl);
            SmartPanel smartPanel = new SmartPanel(surface, surface.font(), n8, n7);
            Painter.extra(smartPanel, i);
            if (i == 0) {
                int n9;
                if (!bl2 && livingEntity2 == null) continue;
                n6 = bl2 ? frame.hp() : (int)Math.ceil(livingEntity2.m_21223_());
                n5 = bl2 ? frame.max() : (int)Math.ceil(livingEntity2.m_21233_());
                Compass.panel(smartPanel, n7, bl2 ? 35 : 32, bl2 ? -11653 : -7932724);
                smartPanel.icon(bl2 ? 12 : 5, 6, n7 + 3, 12);
                smartPanel.txt(bl2 ? frame.boss() : livingEntity2.m_7755_().getString(), 21, n7 + 5, 93, -461057);
                smartPanel.end(Gala.health(n6, n5), 176, n7 + 5, 61, -11653);
                smartPanel.box(7, n7 + 20, 168, 6, -14338736);
                int n10 = (int)Math.round(168.0 * Math.min(1.0, (double)n6 / (double)Math.max(1, n5)));
                smartPanel.box(7, n7 + 20, n10, 6, bl2 ? -36731 : -7932724);
                smartPanel.box(7, n7 + 20, n10, 1, 0x6AFFFFFF);
                if (bl2) {
                    for (n9 = 0; n9 < 3; ++n9) {
                        smartPanel.box(7 + n9 * 57, n7 + 29, 54, 2, n9 < Pulse.breaks ? -11653 : -12430998);
                    }
                }
                n9 = bl2 ? frame.boss().indexOf(47) : -1;
                n4 = n9 > 0 && n9 + 1 < frame.boss().length() ? Character.digit(frame.boss().charAt(n9 + 1), 10) : 1;
                for (int j = 1; j < n4; ++j) {
                    smartPanel.box(7 + 168 * j / n4, n7 + 19, 2, 8, -5433);
                }
                continue;
            }
            if (i == 1) {
                boolean bl3;
                boolean bl4;
                if (!bl2 || note == null || l >= Pulse.until) continue;
                double d = localPlayer.m_20185_() - 0.5;
                double d2 = localPlayer.m_20189_() - 0.5;
                n4 = note.kind();
                double d3 = d - (double)note.x();
                double d4 = d2;
                boolean bl5 = bl4 = n4 >= 0 && Arena.danger(n4, d3, d4, note.aux() - note.x(), note.z());
                int n11 = n4 < 0 ? -11653 : (bl4 ? -36731 : -7932724);
                Compass.panel(smartPanel, n7, 34, n11);
                String string = n4 == -1 ? "PH\u1ea2N K\u00cdCH" : (n4 == -2 ? "V\u1ee0 GI\u00c1P" : Titan.MOVE[n4]);
                smartPanel.txt(string, 7, n7 + 5, 136, n11);
                smartPanel.end((Pulse.until - l + 999999999L) / 1000000000L + "s", 175, n7 + 5, 25, -461057);
                if (bl4) {
                    double d5 = route.find(n4, d3, d4, note.aux() - note.x(), note.z());
                    Compass.arrow(smartPanel, 12, n7 + 24, d5 - Math.toRadians(localPlayer.m_146908_() + 180.0f), n11);
                } else {
                    smartPanel.icon(n4 < 0 ? 5 : 12, 6, n7 + 18, 12);
                }
                boolean bl6 = bl3 = Pulse.flashUntil > l && n4 >= 0;
                smartPanel.txt(n4 == -1 ? "\u0110\u00e1nh ngay \u0111\u1ec3 ph\u00e1 gi\u00e1p" : (n4 == -2 ? "S\u00e1t th\u01b0\u01a1ng th\u01b0\u1eddng +40%" : (bl4 ? "Di chuy\u1ec3n theo m\u0169i t\u00ean" : "\u0110ang \u1edf v\u00f9ng an to\u00e0n")), 24, n7 + 20, bl3 ? 108 : 151, -461057);
                if (bl3) {
                    smartPanel.end("PK " + (Pulse.flashUntil - l + 999999999L) / 1000000000L + "s", 175, n7 + 20, 39, -11653);
                }
                smartPanel.box(4, n7 + 32, (int)(174.0 * Math.min(1.0, (double)(Pulse.until - l) / (1.0E9 * (double)note.value()))), 1, n11);
                continue;
            }
            n6 = l - Pulse.when <= 3000000000L ? 1 : 0;
            n5 = Pulse.damage.aux() == 1 ? -11653 : -8925697;
            Compass.panel(smartPanel, n7, 33, n5);
            smartPanel.icon(7, 6, n7 + 4, 12);
            smartPanel.txt((Pulse.damage.aux() == 1 ? "Ph\u1ea3n k\u00edch " : (Pulse.damage.aux() == 2 ? "Ch\u00ed m\u1ea1ng " : "\u0110\u00f2n \u0111\u00e1nh ")) + Aurora.num(Pulse.damage.value()), 22, n7 + 6, 104, n5);
            if (n6 != 0) {
                smartPanel.end("\u00d7" + Pulse.combo, 175, n7 + 6, 45, -461057);
            }
            smartPanel.txt("DPS 5s", 8, n7 + 20, 48, -8925697);
            smartPanel.txt(Gala.compact(Pulse.meter.rate(l)), 55, n7 + 20, 49, -461057);
            smartPanel.box(107, n7 + 23, 67, 3, -14075564);
            if (n6 == 0) continue;
            smartPanel.box(107, n7 + 23, (int)(67.0 * (1.0 - (double)(l - Pulse.when) / 3.0E9)), 3, -7932724);
        }
    }

    static {
        route = new Arena.Route();
    }
}

