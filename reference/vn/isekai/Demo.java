/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 */
package vn.isekai;

import com.mojang.blaze3d.vertex.PoseStack;
import vn.isekai.ClientHud;
import vn.isekai.Lantern;
import vn.isekai.Painter;
import vn.isekai.Plan;
import vn.isekai.SmartDesk;
import vn.isekai.SmartPanel;
import vn.isekai.Studio;
import vn.isekai.Style;

final class Demo {
    static final String[] TITLE = new String[]{"M\u00c2Y \u0110\u00c0O", "M\u00e1u  18/20", "Mana  76/100", "EXP   66%", "Alt+G   S\u1eb5n     \u2022     Alt+B", "V\u01b0\u1eddn M\u1ed9c", "\u0110\u1ed5i v\u1ecb tr\u00ed  \u2022  3 gi\u00e2y", "Th\u1ee7 l\u0129nh t\u1ea7ng 25", "\u0110\u1ee1 trong 2 gi\u00e2y", "Chu\u1ed7i 3/5   \u2022   H\u1ed3i +2", "T\u1ed5 \u0111\u1ed9i   \u2022   3 ng\u01b0\u1eddi", "T\u00e2m v\u00e0ng   /   B\u1ea1n xanh", "\u0110\u00e3 nh\u1eadn  \u2022  2 c\u00e1nh \u0111\u00e0o", "Alt+V   Menu    Alt+H   G\u1ecdn", "M\u1ee5c ti\u00eau   \u2022   H\u1ed9 v\u1ec7", "Ph\u1ea3n k\u00edch   \u2022   2 gi\u00e2y", "Ch\u00ed m\u1ea1ng   +42"};
    static final String[] SECOND = new String[]{"", "", "", "", "", "G\u1eb7p M\u1ed9c  \u2022  X -29  Z 40", "R\u1eddi v\u00f9ng s\u00e1ng tr\u01b0\u1edbc khi n\u1ed5", "Pha 2/3   \u2022   Gi\u00e1p 8", "Shift   \u2022   Linh th\u00fa s\u1eb5n", "", "", "", "", "", "M\u00e1u  158/240", "\u0110\u00e1nh ngay \u0111\u1ec3 ph\u00e1 gi\u00e1p", "DPS 5 gi\u00e2y    28"};

    Demo() {
    }

    static void sample(SmartPanel smartPanel, int n, int n2) {
        int n3 = Plan.width(n);
        int n4 = Plan.H[n];
        smartPanel.box(0, 0, n3, n4, -351067336);
        smartPanel.box(0, 1, 2, n4 - 2, n2);
        Style.sigil(smartPanel, Plan.SYMBOL[n], 5, 4, n2);
        smartPanel.txt(TITLE[n], 15, 3, n3 - 18, n2);
        if (n == 0) {
            smartPanel.end("C\u1ea5p 7", 176, 3, 58, -722689);
        }
        if (!SECOND[n].isBlank()) {
            smartPanel.txt(SECOND[n], 6, 15, n3 - 9, -722689);
        }
        if (n == 1 || n == 2 || n == 3 || n == 7 || n == 14 || n == 15 || n == 16) {
            Lantern.meter(smartPanel, 5, n4 - 4, n3 - 10, n == 1 ? 90.0 : (n == 2 ? 76.0 : 66.0), 100.0, n2);
        }
        if (n == 10) {
            for (int i = 0; i < 3; ++i) {
                Lantern.meter(smartPanel, 6 + i * 57, 16, 52, 65 + i * 13, 100.0, n2);
            }
        }
        if (n == 11) {
            smartPanel.box(7, 15, 19, 19, -15720658);
            smartPanel.box(15, 22, 3, 3, -12933);
            smartPanel.box(21, 27, 3, 3, -9771836);
            smartPanel.txt("X -29     Z 40     B\u1eafc", 31, 19, 149, -6829825);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void draw(Studio studio, SmartDesk smartDesk) {
        smartDesk.zones.clear();
        int n = smartDesk.gui.m_280182_();
        int n2 = smartDesk.gui.m_280206_();
        float f = SmartPanel.scale(n, n2);
        studio.worldW = (int)((float)n / f) - 16;
        studio.worldH = (int)((float)n2 / f) - (int)Math.ceil(49.0f / f) - 11;
        studio.x = Math.round(8.0f * f);
        studio.y = Math.round(7.0f * f);
        studio.w = Math.round(f * (float)studio.worldW);
        studio.h = Math.round(f * (float)studio.worldH);
        studio.mirror = ClientHud.right;
        Plan plan = studio.edit.active();
        studio.placed = plan.solve(studio.worldW, studio.worldH, studio.mirror);
        smartDesk.box(0, 0, n, n2, -15918294);
        if (plan.snap) {
            int n3;
            for (n3 = 1; n3 < 17; ++n3) {
                smartDesk.box(n * n3 / 17, 0, 1, n2 - 37, -15323840);
            }
            for (n3 = 1; n3 < 10; ++n3) {
                smartDesk.box(0, (n2 - 37) * n3 / 10, n, 1, -15323840);
            }
        }
        PoseStack poseStack = smartDesk.gui.m_280168_();
        poseStack.m_85836_();
        try {
            poseStack.m_85841_(f, f, 1.0f);
            Painter.trial = plan;
            Painter.running = true;
            Painter.slots = studio.placed;
            SmartPanel smartPanel = new SmartPanel(smartDesk.surface, smartDesk.surface.font(), 0, 0);
            for (int i = 0; i < Plan.N; ++i) {
                Plan.Rect rect = studio.placed[i];
                if (rect == null || !studio.shown(i)) continue;
                int n4 = Math.round((float)(8 + rect.x()) * f);
                int n5 = Math.round((float)(7 + rect.y()) * f);
                int n6 = Math.round((float)(8 + rect.x() + rect.w()) * f) - n4;
                int n7 = Math.round((float)(7 + rect.y() + rect.h()) * f) - n5;
                smartDesk.zones.add(new SmartDesk.Hot(n4, n5, n6, n7, "~hudmove" + i));
                Painter.group(smartPanel, i, 0, 0);
                Demo.sample(smartPanel, i, Plan.COLORS[Plan.BASE[i]]);
                if (i != studio.selected) continue;
                smartPanel.box(0, 0, Plan.width(i), 1, -722689);
                smartPanel.box(0, Plan.H[i] - 1, Plan.width(i), 1, -722689);
            }
        }
        finally {
            Painter.end();
            Painter.trial = null;
            Painter.invalidate();
            poseStack.m_85849_();
        }
        smartDesk.box(0, n2 - 38, n, 38, -15720658);
        smartDesk.label("XEM TH\u1eec   \u2022   " + Plan.SLOT[studio.edit.slot], 9, n2 - 32, n - 161, -9771836);
        smartDesk.label("S\u1ed1 li\u1ec7u m\u1eabu \u2022 K\u00e9o b\u1ea3ng \u0111\u1ec3 di chuy\u1ec3n", 9, n2 - 18, n - 161, -4797992);
        studio.btn(smartDesk, "scene", (new String[]{"T\u1ea5t c\u1ea3", "\u0110\u1ea3o", "Boss"})[studio.scene], n - smartDesk.x - 145, n2 - smartDesk.y - 30, 52, 20, -6829825, false, "");
        studio.btn(smartDesk, "full", "V\u1ec1 ch\u1ec9nh s\u1eeda", n - smartDesk.x - 90, n2 - smartDesk.y - 30, 81, 20, -9771836, true, "");
    }
}

