/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraftforge.client.event.RenderGuiOverlayEvent$Pre
 */
package vn.isekai;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import vn.isekai.ClientHud;
import vn.isekai.Compass;
import vn.isekai.SmartDesk;
import vn.isekai.SmartPanel;

final class Aurora {
    Aurora() {
    }

    static void overlay(RenderGuiOverlayEvent.Pre pre) {
        String string = pre.getOverlay().id().toString();
        if ((string.equals("minecraft:player_health") || string.equals("minecraft:food_level") || string.equals("rpgleveling:player_level") || string.equals("irons_spellbooks:mana_overlay")) && ClientHud.visible(Minecraft.m_91087_())) {
            pre.setCanceled(true);
        }
    }

    static void frame(SmartPanel smartPanel, int n, int n2, int n3) {
        smartPanel.box(3, n + 3, 179, n2, 1476593170);
        smartPanel.box(3, n, 176, n2, -767141259);
        smartPanel.box(0, n + 3, 182, n2 - 6, -767141259);
        smartPanel.box(2, n + 1, 178, n2 - 2, -267709916);
        smartPanel.box(1, n + 2, 180, n2 - 4, -301329888);
        smartPanel.box(2, n + 2, 178, Math.min(n2 - 4, 15), -1725745840);
        smartPanel.box(4, n, 38, 1, n3);
        smartPanel.box(1, n + 2, 2, 9, n3);
        smartPanel.box(43, n, 4, 1, n3);
        smartPanel.box(174, n + n2 - 2, 5, 1, n3);
    }

    static void bar(SmartPanel smartPanel, int n, int n2, int n3, int n4, double d, double d2, int n5) {
        int n6;
        smartPanel.box(n, n2, n3, n4, -14338736);
        int n7 = n6 = d2 <= 0.0 ? 0 : (int)Math.round(Math.max(0.0, Math.min(1.0, d / d2)) * (double)n3);
        if (n6 > 0) {
            smartPanel.box(n, n2, n6, n4, n5);
            if (n4 >= 3) {
                smartPanel.box(n, n2, n6, 1, 0x55FFFFFF);
                smartPanel.box(n, n2 + n4 - 1, n6, 1, 1074071574);
                smartPanel.box(n + n6 - 1, n2, 1, n4, -1140850689);
            }
        }
        if (n4 >= 4 && n3 >= 42) {
            for (int i = 1; i < 5; ++i) {
                smartPanel.box(n + n3 * i / 5, n2, 1, n4, 1711739940);
            }
        }
    }

    static void food(SmartPanel smartPanel, int n, int n2) {
        smartPanel.box(n + 1, n2 + 7, 4, 2, -398893);
        smartPanel.box(n, n2 + 8, 2, 3, -398893);
        smartPanel.box(n + 2, n2 + 9, 1, 2, -3098442);
        smartPanel.box(n + 3, n2 + 3, 7, 5, -3906512);
        smartPanel.box(n + 5, n2 + 1, 5, 6, -21173);
        smartPanel.box(n + 9, n2 + 2, 2, 4, -1079757);
        smartPanel.box(n + 5, n2 + 2, 3, 1, -4179);
        smartPanel.box(n + 4, n2 + 3, 1, 2, -4179);
    }

    static String num(int n) {
        return n < 1000 ? "" + n : (n >= 10000 ? n / 1000 + "k" : n / 1000 + "." + n / 100 % 10 + "k");
    }

    static void cell(SmartPanel smartPanel, int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        Object object;
        if (n == 2) {
            Aurora.food(smartPanel, n2, n3 + 1);
        } else {
            smartPanel.icon(n, n2, n3, 12);
        }
        Object object2 = object = n5 <= 0 ? "\u2014" : Aurora.num(n4) + "/" + Aurora.num(n5);
        if (n7 > 0) {
            object = Aurora.num(n4) + "+" + Aurora.num(n7);
        }
        smartPanel.txt((String)object, n2 + 13, n3 + 2, 41, n6);
        Aurora.bar(smartPanel, n2, n3 + 13, 53, 4, n4, n5, n6);
        if (n7 > 0 && n5 > 0) {
            smartPanel.box(n2, n3 + 12, Math.min(53, Math.max(1, 53 * n7 / n5)), 1, -8577);
        }
    }

    static void vitals(SmartPanel smartPanel, int n, int n2, int n3, int n4, int n5, int n6) {
        int n7 = Minecraft.m_91087_().f_91074_.m_36324_().m_38702_();
        int n8 = Minecraft.m_91087_().f_91074_.m_21230_();
        Aurora.bar(smartPanel, 6, n + 38, 82, 2, n8, 20.0, -4925698);
        Aurora.bar(smartPanel, 94, n + 38, 83, 2, n4, Math.max(1, n3), -76438);
        smartPanel.box(61, n + 23, 1, 14, -13482912);
        smartPanel.box(120, n + 23, 1, 14, -13482912);
        Aurora.cell(smartPanel, 0, 6, n + 20, n2, n3, (double)n2 <= (double)n3 * 0.3 ? -48548 : -32621, n4);
        Aurora.cell(smartPanel, 1, 65, n + 20, n5, n6, -9974529, 0);
        Compass.vitals(smartPanel, n, n2, n3, n4, n5, n6);
        Aurora.cell(smartPanel, 2, 124, n + 20, n7, 20, n7 <= 6 ? -40372 : -16543, 0);
    }

    static Map<String, String> labels(Map<String, String> map) {
        int n;
        HashMap<String, String> hashMap = new HashMap<String, String>(map);
        hashMap.put("maydao", "\u0110\u1ea2O M\u00c2Y \u0110\u00c0O");
        hashMap.put("chomay", "CH\u1ee2 \u0110\u00c8N HOA");
        hashMap.put("tramay", "TR\u00c0 HOA");
        hashMap.put("farm", "THU MUA N\u00d4NG S\u1ea2N");
        hashMap.put("master", "TINH L\u1ef0C");
        hashMap.put("polish", "R\u00c8N SAO +10");
        hashMap.put("renbang", "PH\u00cd R\u00c8N SAO");
        String[] stringArray = new String[]{"V\u1eacT T\u01af", "TH\u00c1M HI\u1ec2M", "CAO C\u1ea4P", "CH\u1ee2 M\u00c2Y \u0110\u00c0O", "H\u00c0NH TRANG", "B\u1ea2O V\u1eacT"};
        for (n = 0; n < 6; ++n) {
            hashMap.put("tab" + n, stringArray[n]);
        }
        for (n = 0; n < 36; ++n) {
            hashMap.put("buy" + n, "X\u00c1C NH\u1eacN MUA");
            hashMap.put("ok_buy" + n, "H\u00d3A \u0110\u01a0N");
        }
        for (n = 0; n < 8; ++n) {
            hashMap.put("sell" + n, "X\u00c1C NH\u1eacN B\u00c1N");
            hashMap.put("ok_sell" + n, "PHI\u1ebeU THU MUA");
        }
        hashMap.put("weekly", "TH\u1eec TH\u00c1CH TU\u1ea6N");
        hashMap.put("fair", "CH\u1ee2 NG\u01af\u1edcI CH\u01a0I");
        hashMap.put("vault", "T\u1ee6 C\u00c1 NH\u00c2N");
        hashMap.put("atelier", "X\u01af\u1edeNG TINH TH\u1ea0CH");
        hashMap.put("ledger", "NH\u1eacT K\u00dd");
        hashMap.put("grove", "V\u01af\u1edcN M\u00c2Y");
        hashMap.put("hero", "T\u00c0I N\u0102NG");
        hashMap.put("flipall", "CH\u1ee2 \u0110EN");
        hashMap.put("night", "CH\u1ee2 \u0110EN");
        hashMap.put("odds", "T\u1ef6 L\u1ec6 CH\u1ee2 \u0110EN");
        for (n = 0; n < 6; ++n) {
            hashMap.put("flip" + n, "CH\u1ee2 \u0110EN");
            hashMap.put("deal" + n, "XEM TRANG B\u1eca");
            hashMap.put("take" + n, "CH\u1ee2 \u0110EN");
        }
        hashMap.put("ok_master", "TINH L\u1ef0C");
        hashMap.put("ok_polish", "R\u00c8N SAO");
        return Map.copyOf(hashMap);
    }

    static void port(SmartDesk smartDesk, boolean bl) {
        if (!bl) {
            smartDesk.button("maydao", "M\u00e2y \u0110\u00e0o", smartDesk.x + smartDesk.w - 95, smartDesk.y + 22, 85, 18, -17964, 28, false);
        }
    }
}

